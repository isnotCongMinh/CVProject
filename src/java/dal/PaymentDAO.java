package dal;

import enums.AiPackageFeature;
import enums.AiPackageStatus;
import enums.Role;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.AiPackage;
import model.Payment;

public class PaymentDAO extends DBContext {

    public enum PaymentCompletionResult {
        COMPLETED,
        ALREADY_COMPLETED,
        INVALID_STATE
    }

    // Payment failure never changes the currently active package.
    public boolean updatePaymentFailed(String paymentId) {

        String sql = """
            UPDATE tb_payments
            SET status = 'FAILED'
            WHERE payment_id = ?
              AND status = 'PENDING'
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, paymentId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // 4. GET PAYMENT BY ID
    // =========================================================
    public Payment getPaymentById(String paymentId) {

        String sql = """
            SELECT *
            FROM tb_payments
            WHERE payment_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, paymentId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Payment p = new Payment();

                p.setPaymentId(rs.getString("payment_id"));
                p.setUserId(rs.getString("user_id"));
                p.setPackageId(rs.getString("package_id"));
                p.setAmount(rs.getFloat("amount"));
                p.setPaymentMethod(rs.getString("payment_method"));
                p.setTransactionCode(rs.getString("transaction_code"));
                p.setStatus(rs.getString("status"));

                if (rs.getTimestamp("created_at") != null) {
                    p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }

                if (rs.getTimestamp("paid_at") != null) {
                    p.setPaidAt(rs.getTimestamp("paid_at").toLocalDateTime());
                }

                return p;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // 5. CHECK DUPLICATE (OPTIONAL - chống double payment)
    // =========================================================
    public boolean isPaymentExists(String paymentId) {

        String sql = """
            SELECT 1
            FROM tb_payments
            WHERE payment_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, paymentId);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Returns the newest non-expired ACTIVE package that belongs to the user.
     * Candidate packages use candidate_id, while recruiter packages use user_id
     * as recruiter_id in the existing schema.
     */
    public AiPackage getActivePackageForUser(String userId, Role role)
            throws SQLException {
        if (userId == null || role == null
                || (role != Role.CANDIDATE && role != Role.RECRUITER)) {
            return null;
        }

        String sql;

        if (role == Role.CANDIDATE) {
            sql = """
                SELECT TOP 1
                    p.package_id,
                    p.name,
                    p.price,
                    p.duration_months,
                    p.features,
                    p.status,
                    p.description,
                    p.package_group
                FROM tb_candidate_package cp
                JOIN tb_candidates c ON cp.candidate_id = c.candidate_id
                JOIN tb_ai_packages p ON cp.package_id = p.package_id
                WHERE c.user_id = ?
                  AND cp.status = 'ACTIVE'
                  AND cp.expired_at > GETDATE()
                ORDER BY cp.buy_at DESC, cp.candidate_package_id DESC
            """;
        } else {
            sql = """
                SELECT TOP 1
                    p.package_id,
                    p.name,
                    p.price,
                    p.duration_months,
                    p.features,
                    p.status,
                    p.description,
                    p.package_group
                FROM tb_recruiter_package rp
                JOIN tb_ai_packages p ON rp.package_id = p.package_id
                WHERE rp.recruiter_id = ?
                  AND rp.status = 'ACTIVE'
                  AND rp.expired_at > GETDATE()
                ORDER BY rp.buy_at DESC, rp.recruiter_package_id DESC
            """;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AiPackage activePackage = new AiPackage();
                    activePackage.setPackageId(rs.getString("package_id"));
                    activePackage.setName(rs.getString("name"));
                    activePackage.setPrice(rs.getFloat("price"));
                    activePackage.setDurationMonths(rs.getInt("duration_months"));
                    activePackage.setFeatures(AiPackageFeature.valueOf(
                            rs.getString("features").toUpperCase()));
                    activePackage.setStatus(AiPackageStatus.valueOf(
                            rs.getString("status").toUpperCase()));
                    activePackage.setDescription(rs.getString("description"));
                    activePackage.setPackageGroup(rs.getString("package_group"));
                    return activePackage;
                }
            }
        }

        return null;
    }

    /**
     * Reuses an existing pending payment or creates one atomically. Locking the
     * user row serializes rapid double clicks without blocking payments that
     * belong to other users.
     */
    public Payment getOrCreatePendingPayment(Payment newPayment)
            throws SQLException {
        boolean originalAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);
            lockUserRow(newPayment.getUserId());

            String selectSql = """
                SELECT TOP 1 *
                FROM tb_payments WITH (UPDLOCK)
                WHERE user_id = ?
                  AND package_id = ?
                  AND status = 'PENDING'
                ORDER BY created_at DESC
            """;

            try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
                ps.setString(1, newPayment.getUserId());
                ps.setString(2, newPayment.getPackageId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Payment existingPayment = mapPayment(rs);
                        connection.commit();
                        return existingPayment;
                    }
                }
            }

            String insertSql = """
                INSERT INTO tb_payments
                (
                    payment_id,
                    user_id,
                    package_id,
                    amount,
                    payment_method,
                    status,
                    created_at
                )
                VALUES (?, ?, ?, ?, ?, 'PENDING', GETDATE())
            """;

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                ps.setString(1, newPayment.getPaymentId());
                ps.setString(2, newPayment.getUserId());
                ps.setString(3, newPayment.getPackageId());
                ps.setFloat(4, newPayment.getAmount());
                ps.setString(5, newPayment.getPaymentMethod());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Could not create pending payment");
                }
            }

            connection.commit();
            return newPayment;

        } catch (SQLException e) {
            rollbackQuietly();
            throw e;
        } finally {
            restoreAutoCommit(originalAutoCommit);
        }
    }

    /**
     * Completes a successful VNPay payment and switches the user's package in a
     * single database transaction. The user row is locked so concurrent
     * callbacks for different payments of the same user cannot leave two
     * packages ACTIVE.
     */
    public PaymentCompletionResult completeSuccessfulPayment(
            String paymentId, String transactionCode) throws SQLException {
        boolean originalAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);

            String userId = findPaymentUserId(paymentId);
            if (userId == null) {
                connection.rollback();
                return PaymentCompletionResult.INVALID_STATE;
            }

            lockUserRow(userId);

            String paymentSql = """
                SELECT
                    pay.user_id,
                    pay.package_id,
                    pay.amount,
                    pay.status,
                    u.role,
                    p.name,
                    ISNULL(p.duration_months, 1) AS duration_months,
                    p.features,
                    GETDATE() AS activated_at,
                    DATEADD(MONTH, ISNULL(p.duration_months, 1), GETDATE()) AS expired_at
                FROM tb_payments pay WITH (UPDLOCK, HOLDLOCK)
                JOIN tb_users u ON pay.user_id = u.user_id
                JOIN tb_ai_packages p ON pay.package_id = p.package_id
                WHERE pay.payment_id = ?
            """;

            String packageId;
            float amount;
            String paymentStatus;
            String role;
            String packageName;
            String packageFeature;
            Timestamp activatedAt;
            Timestamp expiredAt;

            try (PreparedStatement ps = connection.prepareStatement(paymentSql)) {
                ps.setString(1, paymentId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        connection.rollback();
                        return PaymentCompletionResult.INVALID_STATE;
                    }

                    if (!userId.equals(rs.getString("user_id"))) {
                        throw new SQLException(
                                "Payment ownership changed while processing");
                    }
                    packageId = rs.getString("package_id");
                    amount = rs.getFloat("amount");
                    paymentStatus = rs.getString("status");
                    role = rs.getString("role");
                    packageName = rs.getString("name");
                    packageFeature = rs.getString("features");
                    activatedAt = rs.getTimestamp("activated_at");
                    expiredAt = rs.getTimestamp("expired_at");
                }
            }

            if ("SUCCESS".equalsIgnoreCase(paymentStatus)) {
                connection.commit();
                return PaymentCompletionResult.ALREADY_COMPLETED;
            }

            if (!"PENDING".equalsIgnoreCase(paymentStatus)
                    || !isPackageFeatureValidForRole(role, packageFeature)) {
                connection.rollback();
                return PaymentCompletionResult.INVALID_STATE;
            }

            if ("CANDIDATE".equalsIgnoreCase(role)) {
                deactivateCandidatePackages(userId);
                insertCandidatePackage(
                        userId, packageId, amount, packageName,
                        activatedAt, expiredAt);
            } else if ("RECRUITER".equalsIgnoreCase(role)) {
                deactivateRecruiterPackages(userId);
                insertRecruiterPackage(
                        userId, packageId, amount, packageName,
                        activatedAt, expiredAt);
            } else {
                connection.rollback();
                return PaymentCompletionResult.INVALID_STATE;
            }

            updateUserMembership(
                    userId, packageName, activatedAt, expiredAt);
            markPaymentSuccess(paymentId, transactionCode);

            connection.commit();
            return PaymentCompletionResult.COMPLETED;

        } catch (SQLException e) {
            rollbackQuietly();
            throw e;
        } finally {
            restoreAutoCommit(originalAutoCommit);
        }
    }

    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getString("payment_id"));
        payment.setUserId(rs.getString("user_id"));
        payment.setPackageId(rs.getString("package_id"));
        payment.setAmount(rs.getFloat("amount"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setTransactionCode(rs.getString("transaction_code"));
        payment.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            payment.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("paid_at") != null) {
            payment.setPaidAt(
                    rs.getTimestamp("paid_at").toLocalDateTime());
        }

        return payment;
    }

    private boolean isPackageFeatureValidForRole(
            String role, String packageFeature) {
        return ("CANDIDATE".equalsIgnoreCase(role)
                && "CANDIDATE".equalsIgnoreCase(packageFeature))
                || ("RECRUITER".equalsIgnoreCase(role)
                && "RECRUITER".equalsIgnoreCase(packageFeature));
    }

    private String findPaymentUserId(String paymentId)
            throws SQLException {
        String sql = """
            SELECT user_id
            FROM tb_payments
            WHERE payment_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("user_id") : null;
            }
        }
    }

    private void lockUserRow(String userId) throws SQLException {
        String sql = """
            SELECT user_id
            FROM tb_users WITH (UPDLOCK, HOLDLOCK)
            WHERE user_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Payment user no longer exists");
                }
            }
        }
    }

    private void deactivateCandidatePackages(String userId)
            throws SQLException {
        String sql = """
            UPDATE cp
            SET cp.status = 'INACTIVE'
            FROM tb_candidate_package cp
            JOIN tb_candidates c ON cp.candidate_id = c.candidate_id
            WHERE c.user_id = ?
              AND cp.status = 'ACTIVE'
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.executeUpdate();
        }
    }

    private void deactivateRecruiterPackages(String userId)
            throws SQLException {
        String sql = """
            UPDATE tb_recruiter_package
            SET status = 'INACTIVE'
            WHERE recruiter_id = ?
              AND status = 'ACTIVE'
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.executeUpdate();
        }
    }

    private void insertCandidatePackage(
            String userId, String packageId, float amount,
            String packageName, Timestamp activatedAt,
            Timestamp expiredAt) throws SQLException {
        String sql = """
            INSERT INTO tb_candidate_package
            (
                candidate_package_id,
                candidate_id,
                package_id,
                price,
                name,
                buy_at,
                expired_at,
                status
            )
            SELECT ?, c.candidate_id, ?, ?, ?, ?, ?, 'ACTIVE'
            FROM tb_candidates c
            WHERE c.user_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newPackageHistoryId("CP"));
            ps.setString(2, packageId);
            ps.setFloat(3, amount);
            ps.setString(4, packageName);
            ps.setTimestamp(5, activatedAt);
            ps.setTimestamp(6, expiredAt);
            ps.setString(7, userId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Could not create candidate package history");
            }
        }
    }

    private void insertRecruiterPackage(
            String userId, String packageId, float amount,
            String packageName, Timestamp activatedAt,
            Timestamp expiredAt) throws SQLException {
        String sql = """
            INSERT INTO tb_recruiter_package
            (
                recruiter_package_id,
                recruiter_id,
                package_id,
                price,
                name,
                buy_at,
                expired_at,
                status
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE')
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newPackageHistoryId("RP"));
            ps.setString(2, userId);
            ps.setString(3, packageId);
            ps.setFloat(4, amount);
            ps.setString(5, packageName);
            ps.setTimestamp(6, activatedAt);
            ps.setTimestamp(7, expiredAt);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Could not create recruiter package history");
            }
        }
    }

    private void updateUserMembership(
            String userId, String packageName,
            Timestamp activatedAt, Timestamp expiredAt)
            throws SQLException {
        String sql = """
            UPDATE tb_users
            SET membership_level = ?,
                membership_updated_at = ?,
                membership_expired_at = ?
            WHERE user_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, packageName);
            ps.setTimestamp(2, activatedAt);
            ps.setTimestamp(3, expiredAt);
            ps.setString(4, userId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Could not update user membership");
            }
        }
    }

    private void markPaymentSuccess(
            String paymentId, String transactionCode)
            throws SQLException {
        String sql = """
            UPDATE tb_payments
            SET status = 'SUCCESS',
                transaction_code = ?,
                paid_at = GETDATE()
            WHERE payment_id = ?
              AND status = 'PENDING'
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, transactionCode);
            ps.setString(2, paymentId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Payment was already processed by another request");
            }
        }
    }

    private String newPackageHistoryId(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "");
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            rollbackException.printStackTrace();
        }
    }

    private void restoreAutoCommit(boolean autoCommit)
            throws SQLException {
        connection.setAutoCommit(autoCommit);
    }

    public String getUserRoleByPaymentId(String paymentId) {

        String sql = """
        SELECT u.role
        FROM tb_payments pay
        JOIN tb_users u ON pay.user_id = u.user_id
        WHERE pay.payment_id = ?
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("role");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Payment> getPackageHistory() {
        List<Payment> list = new ArrayList<>();

        String sql = """
        SELECT 
            pay.payment_id,
            pay.user_id,
            u.full_name,
            u.email,
            u.role,
            pay.package_id,
            p.name AS package_name,
            pay.amount,
            pay.payment_method,
            pay.transaction_code,
            pay.status,
            pay.created_at,
            pay.paid_at
        FROM tb_payments pay
        JOIN tb_users u ON pay.user_id = u.user_id
        JOIN tb_ai_packages p ON pay.package_id = p.package_id
        ORDER BY pay.created_at DESC
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Payment p = new Payment();

                p.setPaymentId(rs.getString("payment_id"));
                p.setUserId(rs.getString("user_id"));
                p.setPackageId(rs.getString("package_id"));
                p.setAmount(rs.getFloat("amount"));
                p.setPaymentMethod(rs.getString("payment_method"));
                p.setTransactionCode(rs.getString("transaction_code"));
                p.setStatus(rs.getString("status"));

                p.setUserFullName(rs.getString("full_name"));
                p.setUserEmail(rs.getString("email"));
                p.setUserRole(rs.getString("role"));
                p.setPackageName(rs.getString("package_name"));

                if (rs.getTimestamp("created_at") != null) {
                    p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }

                if (rs.getTimestamp("paid_at") != null) {
                    p.setPaidAt(rs.getTimestamp("paid_at").toLocalDateTime());
                }

                list.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public int countPackageHistory(String keyword, String role, String status) {

        StringBuilder sql = new StringBuilder("""
        SELECT COUNT(*)
        FROM tb_payments pay
        JOIN tb_users u ON pay.user_id = u.user_id
        JOIN tb_ai_packages p ON pay.package_id = p.package_id
        WHERE 1=1
    """);

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
            AND (
                u.full_name LIKE ?
                OR u.email LIKE ?
                OR p.name LIKE ?
                OR pay.payment_id LIKE ?
            )
        """);

            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }

        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND u.role = ? ");
            params.add(role.toUpperCase());
        }

        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND pay.status = ? ");
            params.add(status.toUpperCase());
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public List<Payment> searchPackageHistory(
            String keyword,
            String role,
            String status,
            String sort,
            int page,
            int pageSize) {

        List<Payment> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
        SELECT 
            pay.payment_id,
            pay.user_id,
            u.full_name,
            u.email,
            u.role,
            pay.package_id,
            p.name AS package_name,
            pay.amount,
            pay.payment_method,
            pay.transaction_code,
            pay.status,
            pay.created_at,
            pay.paid_at
        FROM tb_payments pay
        JOIN tb_users u ON pay.user_id = u.user_id
        JOIN tb_ai_packages p ON pay.package_id = p.package_id
        WHERE 1=1
    """);

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
            AND (
                u.full_name LIKE ?
                OR u.email LIKE ?
                OR p.name LIKE ?
                OR pay.payment_id LIKE ?
            )
        """);

            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }

        if (role != null && !role.trim().isEmpty()) {
            sql.append(" AND u.role = ? ");
            params.add(role.toUpperCase());
        }

        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND pay.status = ? ");
            params.add(status.toUpperCase());
        }

        if (sort == null || sort.isBlank()) {
            sort = "newest";
        }

        switch (sort) {
            case "oldest":
                sql.append(" ORDER BY pay.created_at ASC ");
                break;
            case "amountAsc":
                sql.append(" ORDER BY pay.amount ASC ");
                break;
            case "amountDesc":
                sql.append(" ORDER BY pay.amount DESC ");
                break;
            case "nameAsc":
                sql.append(" ORDER BY u.full_name ASC ");
                break;
            case "nameDesc":
                sql.append(" ORDER BY u.full_name DESC ");
                break;
            default:
                sql.append(" ORDER BY pay.created_at DESC ");
                break;
        }

        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            int index = 1;

            for (Object param : params) {
                ps.setObject(index++, param);
            }

            ps.setInt(index++, (page - 1) * pageSize);
            ps.setInt(index, pageSize);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Payment p = new Payment();

                p.setPaymentId(rs.getString("payment_id"));
                p.setUserId(rs.getString("user_id"));
                p.setPackageId(rs.getString("package_id"));
                p.setAmount(rs.getFloat("amount"));
                p.setPaymentMethod(rs.getString("payment_method"));
                p.setTransactionCode(rs.getString("transaction_code"));
                p.setStatus(rs.getString("status"));

                p.setUserFullName(rs.getString("full_name"));
                p.setUserEmail(rs.getString("email"));
                p.setUserRole(rs.getString("role"));
                p.setPackageName(rs.getString("package_name"));

                if (rs.getTimestamp("created_at") != null) {
                    p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }

                if (rs.getTimestamp("paid_at") != null) {
                    p.setPaidAt(rs.getTimestamp("paid_at").toLocalDateTime());
                }

                list.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

}
