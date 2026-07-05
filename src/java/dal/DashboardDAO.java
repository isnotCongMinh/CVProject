package dal;

import dal.DBContext;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardDAO extends DBContext {

    public int countAllUsers() {
        String sql = "SELECT COUNT(*) FROM tb_users";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countUsersByRole(String role) {
        String sql = """
            SELECT COUNT(*)
            FROM tb_users
            WHERE role = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, role);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countBannedUsers() {
        String sql = """
            SELECT COUNT(*)
            FROM tb_users
            WHERE status IN ('BANNED', 'LOCKED', 'INACTIVE')
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countAllCompanies() {
        String sql = "SELECT COUNT(*) FROM tb_companies";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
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
            e.printStackTrace();
        }

        return 0;
    }

    public int countAllJobs() {
        String sql = "SELECT COUNT(*) FROM tb_jobs";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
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
            e.printStackTrace();
        }

        return 0;
    }
    public List<Map<String, Object>> getLatestJobs(int limit) {

    List<Map<String, Object>> list = new ArrayList<>();

    String sql = """
        SELECT TOP (?) 
            j.job_id,
            j.title,
            j.quantity,
            j.status,
            j.created_at,
            c.company_name
        FROM tb_jobs j
        LEFT JOIN tb_companies c
            ON j.company_id = c.company_id
        ORDER BY j.created_at DESC
    """;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    try (PreparedStatement ps = connection.prepareStatement(sql)) {

        ps.setInt(1, limit);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> item = new HashMap<>();

                item.put("jobId", rs.getString("job_id"));
                item.put("title", rs.getString("title"));
                item.put("quantity", rs.getInt("quantity"));
                item.put("status", rs.getString("status"));

                String companyName = rs.getString("company_name");
                item.put("companyName", companyName == null ? "Chưa có công ty" : companyName);

                Timestamp createdAt = rs.getTimestamp("created_at");

                if (createdAt != null) {
                    item.put("createdAtFormatted",
                            createdAt.toLocalDateTime().format(formatter));
                } else {
                    item.put("createdAtFormatted", "");
                }

                list.add(item);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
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
                    item.put("createdAtFormatted",
                            createdAt.toLocalDateTime().format(formatter));
                } else {
                    item.put("createdAtFormatted", "");
                }

                list.add(item);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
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
                    item.put("createdAtFormatted",
                            createdAt.toLocalDateTime().format(formatter));
                } else {
                    item.put("createdAtFormatted", "");
                }

                list.add(item);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}
}