package dal.jobcategory;

import dal.DAO;
import enums.JobCategoryStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.JobCategory;

public class JobCategoryDAO extends DAO {

    public List<JobCategory> getListJobCategory() {
        List<JobCategory> jobCategories = new ArrayList<>();
        String sql = """
                SELECT job_category_id,
                       name,
                       description,
                       icon_url,
                       status,
                       created_at,
                       updated_at
                FROM tb_job_categories
                ORDER BY created_at DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jobCategories.add(mapJobCategory(rs));
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi, vui lòng thực hiện sau.", e);
        }

        return jobCategories;
    }

    public JobCategory getById(String jobCategoryId) {
        String sql = """
                SELECT job_category_id,
                       name,
                       description,
                       icon_url,
                       status,
                       created_at,
                       updated_at
                FROM tb_job_categories
                WHERE job_category_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobCategoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapJobCategory(rs) : null;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi, vui lòng thực hiện sau.", e);
        }
    }

    public boolean existsByName(String name) {
        return existsByNameExcludingId(name, null);
    }

    public boolean existsByNameExcludingId(String name, String excludedId) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM tb_job_categories
                WHERE LOWER(LTRIM(RTRIM(name))) = LOWER(?)
                """);
        if (excludedId != null && !excludedId.isBlank()) {
            sql.append(" AND job_category_id <> ?");
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            ps.setString(1, name.trim());
            if (excludedId != null && !excludedId.isBlank()) {
                ps.setString(2, excludedId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi, vui lòng thực hiện sau.", e);
        }
    }

    public boolean insert(JobCategory category) {
        String sql = """
                INSERT INTO tb_job_categories
                    (job_category_id, name, description, icon_url, status, created_at, updated_at)
                VALUES (?, ?, ?, NULL, ?, GETDATE(), NULL)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, category.getJobCategoryId());
            ps.setString(2, category.getName());
            ps.setString(3, category.getDescription());
            ps.setString(4, category.getStatus().getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể thêm danh mục nghề nghiệp.", e);
        }
    }

    public boolean update(JobCategory category) {
        String sql = """
                UPDATE tb_job_categories
                SET name = ?,
                    description = ?,
                    updated_at = GETDATE()
                WHERE job_category_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.setString(3, category.getJobCategoryId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể cập nhật danh mục nghề nghiệp.", e);
        }
    }

    public boolean softDelete(String jobCategoryId) {
        String sql = """
                UPDATE tb_job_categories
                SET status = ?,
                    updated_at = GETDATE()
                WHERE job_category_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, JobCategoryStatus.INACTIVE.getValue());
            ps.setString(2, jobCategoryId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể ngừng hoạt động danh mục nghề nghiệp.", e);
        }
    }

    public boolean activateJobCategory(String jobCategoryId) {
        String sql = """
                UPDATE tb_job_categories
                SET status = ?,
                    updated_at = GETDATE()
                WHERE job_category_id = ?
                  AND status = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, JobCategoryStatus.ACTIVE.getValue());
            ps.setString(2, jobCategoryId);
            ps.setString(3, JobCategoryStatus.INACTIVE.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể kích hoạt lại danh mục nghề nghiệp.", e);
        }
    }

    private JobCategory mapJobCategory(ResultSet rs) throws SQLException {
        JobCategory category = new JobCategory();
        category.setJobCategoryId(rs.getString("job_category_id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        category.setIconUrl(rs.getString("icon_url"));
        category.setStatus(parseStatus(rs.getString("status")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            category.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            category.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return category;
    }

    private JobCategoryStatus parseStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return null;
        }

        try {
            return JobCategoryStatus.valueOf(rawStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
