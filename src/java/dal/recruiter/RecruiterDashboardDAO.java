package dal.recruiter;

import dal.DAO;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecruiterDashboardDAO extends DAO {

    public int countJobs(String recruiterId, String statusFilter) {
        String sql = """
            SELECT COUNT(*) AS total
            FROM tb_jobs
            WHERE user_created = ?
            """;
        if (statusFilter != null && !statusFilter.isBlank()) {
            sql += " AND status = ?";
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, recruiterId);
            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(2, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể đếm tin tuyển dụng.", e);
        }
    }

    public int countApplications(String recruiterId, String statusFilter) {
        String sql = """
            SELECT COUNT(*) AS total
            FROM tb_cv_apply ca
            INNER JOIN tb_jobs j ON j.job_id = ca.job_id
            WHERE j.user_created = ?
            """;
        if (statusFilter != null && !statusFilter.isBlank()) {
            sql += " AND ca.status = ?";
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, recruiterId);
            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(2, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể đếm CV ứng tuyển.", e);
        }
    }

    public int countUnreadApplications(String recruiterId) {
        String sql = """
            SELECT COUNT(*) AS total
            FROM tb_cv_apply ca
            INNER JOIN tb_jobs j ON j.job_id = ca.job_id
            WHERE j.user_created = ?
              AND (ca.is_reading = 0 OR ca.is_reading IS NULL)
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể đếm CV chưa đọc.", e);
        }
    }

    public double averageScore(String recruiterId) {
        String sql = """
            SELECT AVG(CAST(ca.score AS FLOAT)) AS avg_score
            FROM tb_cv_apply ca
            INNER JOIN tb_jobs j ON j.job_id = ca.job_id
            WHERE j.user_created = ?
              AND ca.score IS NOT NULL
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return 0;
                }
                double value = rs.getDouble("avg_score");
                return rs.wasNull() ? 0 : value;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tính điểm phù hợp trung bình.", e);
        }
    }

    public List<Map<String, Object>> getTopJobsByApplications(String recruiterId, int limit) {
        List<Map<String, Object>> jobs = new ArrayList<>();
        String sql = """
            SELECT TOP (?) j.job_id,
                           j.title,
                           j.status,
                           COUNT(ca.cv_id) AS application_count,
                           COALESCE(SUM(CASE
                               WHEN ca.is_reading = 0 OR ca.is_reading IS NULL THEN 1
                               ELSE 0
                           END), 0) AS unread_count
            FROM tb_jobs j
            LEFT JOIN tb_cv_apply ca ON ca.job_id = j.job_id
            WHERE j.user_created = ?
            GROUP BY j.job_id, j.title, j.status
            ORDER BY application_count DESC, unread_count DESC, j.title ASC
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setString(2, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("jobId", rs.getString("job_id"));
                    row.put("title", rs.getString("title"));
                    row.put("status", normalizeStatus(rs.getString("status")));
                    row.put("applicationCount", rs.getInt("application_count"));
                    row.put("unreadCount", rs.getInt("unread_count"));
                    jobs.add(row);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tải danh sách tin tuyển dụng nổi bật.", e);
        }
        return jobs;
    }

    public List<Map<String, Object>> getApplicationsByRecentDays(String recruiterId, int days) {
        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = """
            WITH date_range AS (
                SELECT CAST(DATEADD(DAY, -?, CAST(GETDATE() AS DATE)) AS DATE) AS apply_date
                UNION ALL
                SELECT DATEADD(DAY, 1, apply_date)
                FROM date_range
                WHERE apply_date < CAST(GETDATE() AS DATE)
            ),
            application_counts AS (
                SELECT CAST(ca.apply_at AS DATE) AS apply_date,
                       COUNT(*) AS total
                FROM tb_cv_apply ca
                INNER JOIN tb_jobs j ON j.job_id = ca.job_id
                WHERE j.user_created = ?
                  AND ca.apply_at >= DATEADD(DAY, -?, CAST(GETDATE() AS DATE))
                GROUP BY CAST(ca.apply_at AS DATE)
            )
            SELECT CONVERT(VARCHAR(10), dr.apply_date, 23) AS apply_date,
                   COALESCE(ac.total, 0) AS total
            FROM date_range dr
            LEFT JOIN application_counts ac ON ac.apply_date = dr.apply_date
            ORDER BY dr.apply_date ASC
            OPTION (MAXRECURSION 100)
            """;

        int dayOffset = Math.max(1, days) - 1;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, dayOffset);
            ps.setString(2, recruiterId);
            ps.setInt(3, dayOffset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("date", rs.getString("apply_date"));
                    row.put("total", rs.getInt("total"));
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tải biểu đồ CV theo ngày.", e);
        }
        return rows;
    }

    public List<Map<String, Object>> getRecentApplications(String recruiterId, int limit) {
        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = """
            SELECT TOP (?) ca.cv_id,
                           ca.full_name,
                           ca.expected_job_title,
                           ca.status,
                           ca.score,
                           ca.apply_at,
                           j.job_id,
                           j.title AS job_title
            FROM tb_cv_apply ca
            INNER JOIN tb_jobs j ON j.job_id = ca.job_id
            WHERE j.user_created = ?
            ORDER BY ca.apply_at DESC, ca.cv_id ASC
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setString(2, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("cvId", rs.getString("cv_id"));
                    row.put("fullName", rs.getString("full_name"));
                    row.put("expectedJobTitle", rs.getString("expected_job_title"));
                    row.put("status", normalizeStatus(rs.getString("status")));
                    float score = rs.getFloat("score");
                    row.put("score", rs.wasNull() ? null : score);
                    row.put("applyAt", rs.getTimestamp("apply_at"));
                    row.put("jobId", rs.getString("job_id"));
                    row.put("jobTitle", rs.getString("job_title"));
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tải CV mới nhất.", e);
        }
        return rows;
    }

    private String normalizeStatus(String rawStatus) {
        return rawStatus == null ? "" : rawStatus.trim().toLowerCase();
    }
}
