package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardDAO extends DBContext {

    public int countAllUsers() {
        String sql = """
            SELECT COUNT(*)
            FROM tb_users
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            throw dashboardDataError("count users", e);
        }

        return 0;
    }

    public int countAllCompanies() {
        String sql = """
            SELECT COUNT(*)
            FROM tb_companies
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            throw dashboardDataError("count companies", e);
        }

        return 0;
    }

    public int countCompaniesByStatus(String status) {
        String sql = """
            SELECT COUNT(*)
            FROM tb_companies
            WHERE status = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            throw dashboardDataError("count companies by status", e);
        }

        return 0;
    }

    public int countAllJobs() {
        String sql = """
            SELECT COUNT(*)
            FROM tb_jobs
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            throw dashboardDataError("count jobs", e);
        }

        return 0;
    }

    public int countJobsByStatus(String status) {
        String sql = """
            SELECT COUNT(*)
            FROM tb_jobs
            WHERE status = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            throw dashboardDataError("count jobs by status", e);
        }

        return 0;
    }

    public int countAllPosts() {
        String sql = """
            SELECT COUNT(*)
            FROM tb_posts
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            throw dashboardDataError("count posts", e);
        }

        return 0;
    }

    public int countPostsByStatus(String status) {
        String sql = """
            SELECT COUNT(*)
            FROM tb_posts
            WHERE status = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            throw dashboardDataError("count posts by status", e);
        }

        return 0;
    }

    public List<Map<String, Object>> getLatestCompanies(int limit) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql = """
            SELECT TOP (?)
                company_id,
                company_name,
                email,
                status,
                created_at
            FROM tb_companies
            ORDER BY created_at DESC
        """;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> item = new HashMap<>();

                    item.put("companyId", rs.getString("company_id"));
                    item.put("companyName", rs.getString("company_name"));
                    item.put("email", rs.getString("email"));
                    item.put("status", rs.getString("status"));

                    Timestamp createdAt = rs.getTimestamp("created_at");

                    if (createdAt != null) {
                        item.put(
                                "createdAtFormatted",
                                createdAt.toLocalDateTime().format(formatter)
                        );
                    } else {
                        item.put("createdAtFormatted", "");
                    }

                    list.add(item);
                }
            }

        } catch (Exception e) {
            throw dashboardDataError("load latest companies", e);
        }

        return list;
    }

    public List<Map<String, Object>> getLatestPosts(int limit) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql = """
            SELECT TOP (?)
                p.post_id,
                p.title,
                p.status,
                p.created_at,
                u.full_name AS author_name
            FROM tb_posts p
            LEFT JOIN tb_users u
                ON p.user_created = u.user_id
            ORDER BY p.created_at DESC
        """;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> item = new HashMap<>();

                    item.put("postId", rs.getString("post_id"));
                    item.put("title", rs.getString("title"));
                    item.put("status", rs.getString("status"));

                    String authorName = rs.getString("author_name");
                    item.put("authorName", authorName == null ? "Không rõ" : authorName);

                    Timestamp createdAt = rs.getTimestamp("created_at");

                    if (createdAt != null) {
                        item.put(
                                "createdAtFormatted",
                                createdAt.toLocalDateTime().format(formatter)
                        );
                    } else {
                        item.put("createdAtFormatted", "");
                    }

                    list.add(item);
                }
            }

        } catch (Exception e) {
            throw dashboardDataError("load latest posts", e);
        }

        return list;
    }

    public int countAllPackages() {
        String sql = """
        SELECT COUNT(*)
        FROM tb_ai_packages
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            throw dashboardDataError("count packages", e);
        }

        return 0;
    }

    public int countSuccessfulPayments() {
        String sql = """
        SELECT COUNT(*)
        FROM tb_payments
        WHERE UPPER(status) = 'SUCCESS'
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            throw dashboardDataError("count successful payments", e);
        }

        return 0;
    }

    public double getTotalPaymentRevenue() {
        String sql = """
        SELECT COALESCE(SUM(amount), 0)
        FROM tb_payments
        WHERE UPPER(status) = 'SUCCESS'
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (Exception e) {
            throw dashboardDataError("calculate total revenue", e);
        }

        return 0;
    }

    public List<Map<String, Object>> getRevenueByPackageGroup() {
        List<Map<String, Object>> list = new ArrayList<>();

        String sql = """
        SELECT
            COALESCE(ap.package_group, ap.features, 'UNKNOWN') AS group_name,
            COUNT(p.payment_id) AS purchase_count,
            COALESCE(SUM(p.amount), 0) AS revenue
        FROM tb_ai_packages ap
        LEFT JOIN tb_payments p
            ON ap.package_id = p.package_id
           AND UPPER(p.status) = 'SUCCESS'
        GROUP BY COALESCE(ap.package_group, ap.features, 'UNKNOWN')
        ORDER BY revenue DESC
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();

                item.put("groupName", rs.getString("group_name"));
                item.put("purchaseCount", rs.getInt("purchase_count"));
                item.put("revenue", rs.getDouble("revenue"));

                list.add(item);
            }

        } catch (Exception e) {
            throw dashboardDataError("load package group revenue", e);
        }

        return list;
    }

   public List<Map<String, Object>> getTopPackagePurchases(int limit) {
    List<Map<String, Object>> list = new ArrayList<>();

    String sql = """
        SELECT TOP (?)
            ap.package_id,
            ap.name AS package_name,
            ap.price,
            ap.features,
            ap.package_group,
            COUNT(p.payment_id) AS purchase_count,
            COALESCE(SUM(p.amount), 0) AS revenue
        FROM tb_ai_packages ap
        LEFT JOIN tb_payments p
            ON ap.package_id = p.package_id
           AND UPPER(p.status) = 'SUCCESS'
        GROUP BY
            ap.package_id,
            ap.name,
            ap.price,
            ap.features,
            ap.package_group
        ORDER BY purchase_count DESC, revenue DESC
    """;

    NumberFormat nf = NumberFormat.getInstance(Locale.US);

    try (PreparedStatement ps = connection.prepareStatement(sql)) {

        ps.setInt(1, limit);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();

                double price = rs.getDouble("price");

                item.put("packageId", rs.getString("package_id"));
                item.put("packageName", rs.getString("package_name"));
                item.put("packagePrice", price);
                item.put("packagePriceFormatted", nf.format(Math.round(price)) + " VNĐ");
                item.put("features", rs.getString("features"));
                item.put("packageGroup", rs.getString("package_group"));
                item.put("purchaseCount", rs.getInt("purchase_count"));
                item.put("revenue", rs.getDouble("revenue"));

                list.add(item);
            }
        }

    } catch (Exception e) {
        throw dashboardDataError("load top package purchases", e);
    }

    return list;
}
    public int countUsersByRole(String role) {
    String sql = """
        SELECT COUNT(*)
        FROM tb_users
        WHERE UPPER(role) = UPPER(?)
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, role);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }

    } catch (Exception e) {
        throw dashboardDataError("count users by role", e);
    }

    return 0;
}

public int countCompaniesByStatuses(String... statuses) {
    if (statuses == null || statuses.length == 0) {
        return 0;
    }

    StringBuilder sql = new StringBuilder("""
        SELECT COUNT(*)
        FROM tb_companies
        WHERE UPPER(status) IN (
    """);

    for (int i = 0; i < statuses.length; i++) {
        sql.append("?");
        if (i < statuses.length - 1) {
            sql.append(",");
        }
    }

    sql.append(")");

    try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
        for (int i = 0; i < statuses.length; i++) {
            ps.setString(i + 1, statuses[i].toUpperCase());
        }

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }

    } catch (Exception e) {
        throw dashboardDataError("count companies by statuses", e);
    }

    return 0;
}

public int countJobsByStatuses(String... statuses) {
    if (statuses == null || statuses.length == 0) {
        return 0;
    }

    StringBuilder sql = new StringBuilder("""
        SELECT COUNT(*)
        FROM tb_jobs
        WHERE UPPER(status) IN (
    """);

    for (int i = 0; i < statuses.length; i++) {
        sql.append("?");
        if (i < statuses.length - 1) {
            sql.append(",");
        }
    }

    sql.append(")");

    try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
        for (int i = 0; i < statuses.length; i++) {
            ps.setString(i + 1, statuses[i].toUpperCase());
        }

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }

    } catch (Exception e) {
        throw dashboardDataError("count jobs by statuses", e);
    }

    return 0;
}

public int countPostsByStatuses(String... statuses) {
    if (statuses == null || statuses.length == 0) {
        return 0;
    }

    StringBuilder sql = new StringBuilder("""
        SELECT COUNT(*)
        FROM tb_posts
        WHERE UPPER(status) IN (
    """);

    for (int i = 0; i < statuses.length; i++) {
        sql.append("?");
        if (i < statuses.length - 1) {
            sql.append(",");
        }
    }

    sql.append(")");

    try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
        for (int i = 0; i < statuses.length; i++) {
            ps.setString(i + 1, statuses[i].toUpperCase());
        }

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }

    } catch (Exception e) {
        throw dashboardDataError("count posts by statuses", e);
    }

    return 0;
}

public int getOldestPendingCompanyDays() {
    String sql = """
        SELECT ISNULL(MAX(DATEDIFF(DAY, created_at, GETDATE())), 0)
        FROM tb_companies
        WHERE UPPER(status) = 'PENDING'
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        throw dashboardDataError("load oldest pending company", e);
    }

    return 0;
}

public int getOldestPendingJobDays() {
    String sql = """
        SELECT ISNULL(MAX(DATEDIFF(DAY, created_at, GETDATE())), 0)
        FROM tb_jobs
        WHERE UPPER(status) = 'PENDING'
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        throw dashboardDataError("load oldest pending job", e);
    }

    return 0;
}

public int getOldestPendingPostDays() {
    String sql = """
        SELECT ISNULL(MAX(DATEDIFF(DAY, created_at, GETDATE())), 0)
        FROM tb_posts
        WHERE UPPER(status) = 'PENDING'
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        throw dashboardDataError("load oldest pending post", e);
    }

    return 0;
}

public int countAllPayments() {
    String sql = """
        SELECT COUNT(*)
        FROM tb_payments
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        throw dashboardDataError("count payments", e);
    }

    return 0;
}

public int countPaymentsByStatus(String status) {
    String sql = """
        SELECT COUNT(*)
        FROM tb_payments
        WHERE UPPER(status) = UPPER(?)
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, status);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }

    } catch (Exception e) {
        throw dashboardDataError("count payments by status", e);
    }

    return 0;
}

public double getCurrentMonthRevenue() {
    String sql = """
        SELECT COALESCE(SUM(amount), 0)
        FROM tb_payments
        WHERE UPPER(status) = 'SUCCESS'
          AND MONTH(created_at) = MONTH(GETDATE())
          AND YEAR(created_at) = YEAR(GETDATE())
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getDouble(1);
        }

    } catch (Exception e) {
        throw dashboardDataError("calculate current month revenue", e);
    }

    return 0;
}

public int countCurrentMonthSuccessfulPayments() {
    String sql = """
        SELECT COUNT(*)
        FROM tb_payments
        WHERE UPPER(status) = 'SUCCESS'
          AND MONTH(created_at) = MONTH(GETDATE())
          AND YEAR(created_at) = YEAR(GETDATE())
    """;

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        throw dashboardDataError("count current month purchases", e);
    }

    return 0;
}

private IllegalStateException dashboardDataError(String operation,
        Exception cause) {
    return new IllegalStateException(
            "Unable to " + operation + " for Admin Dashboard", cause);
}
}
