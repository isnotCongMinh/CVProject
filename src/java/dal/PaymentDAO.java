package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Payment;

public class PaymentDAO extends DBContext {

    // =========================================================
    // 1. INSERT PAYMENT (PENDING trước khi redirect VNPay)
    // =========================================================
    public boolean insertPayment(Payment p) {

        String sql = """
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
            VALUES (?, ?, ?, ?, ?, ?, GETDATE())
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, p.getPaymentId());
            ps.setString(2, p.getUserId());
            ps.setString(3, p.getPackageId());
            ps.setFloat(4, p.getAmount());
            ps.setString(5, p.getPaymentMethod());
            ps.setString(6, p.getStatus());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // 2. UPDATE SUCCESS (VNPay return OK)
    // =========================================================
    public boolean updatePaymentSuccess(String paymentId, String transactionCode) {

        String sql = """
            UPDATE tb_payments
            SET status = 'SUCCESS',
                transaction_code = ?,
                paid_at = GETDATE()
            WHERE payment_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, transactionCode);
            ps.setString(2, paymentId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // 3. UPDATE FAILED
    // =========================================================
    public boolean updatePaymentFailed(String paymentId) {

        String sql = """
            UPDATE tb_payments
            SET status = 'FAILED'
            WHERE payment_id = ?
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

    public Payment getPendingPayment(String userId, String packageId) {
        String sql = """
        SELECT TOP 1 *
        FROM tb_payments
        WHERE user_id = ?
          AND package_id = ?
          AND status = 'PENDING'
        ORDER BY created_at DESC
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, packageId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Payment p = new Payment();
                p.setPaymentId(rs.getString("payment_id"));
                p.setUserId(rs.getString("user_id"));
                p.setPackageId(rs.getString("package_id"));
                p.setAmount(rs.getFloat("amount"));
                p.setPaymentMethod(rs.getString("payment_method"));
                p.setStatus(rs.getString("status"));
                return p;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insertCandidatePackage(String paymentId) {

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
        SELECT
            CONCAT('CP', FORMAT(GETDATE(), 'yyyyMMddHHmmssfff')),
            c.candidate_id,
            p.package_id,
            pay.amount,
            p.name,
            GETDATE(),
            DATEADD(MONTH, ISNULL(p.duration_months, 1), GETDATE()),
            'ACTIVE'
        FROM tb_payments pay
        JOIN tb_candidates c ON pay.user_id = c.user_id
        JOIN tb_ai_packages p ON pay.package_id = p.package_id
        WHERE pay.payment_id = ?
          AND pay.status = 'SUCCESS'
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean insertRecruiterPackage(String paymentId) {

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
        SELECT
            CONCAT('RP', FORMAT(GETDATE(), 'yyyyMMddHHmmssfff')),
            pay.user_id,
            p.package_id,
            pay.amount,
            p.name,
            GETDATE(),
            DATEADD(MONTH, ISNULL(p.duration_months, 1), GETDATE()),
            'ACTIVE'
        FROM tb_payments pay
        JOIN tb_ai_packages p ON pay.package_id = p.package_id
        WHERE pay.payment_id = ?
          AND pay.status = 'SUCCESS'
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateUserMembership(String paymentId) {

        String sql = """
        UPDATE u
        SET 
            u.membership_level = p.name,
            u.membership_updated_at = GETDATE(),
            u.membership_expired_at = DATEADD(MONTH, ISNULL(p.duration_months, 1), GETDATE())
        FROM tb_users u
        JOIN tb_payments pay ON u.user_id = pay.user_id
        JOIN tb_ai_packages p ON pay.package_id = p.package_id
        WHERE pay.payment_id = ?
          AND pay.status = 'SUCCESS'
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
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
