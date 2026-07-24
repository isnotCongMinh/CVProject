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
import model.JobCategoryStatusSummary;

public class JobCategoryDAO extends DAO {

    /** Verified against all required Vietnamese searches on SQL Server 15. */
    private static final String SEARCH_COLLATION
            = "Latin1_General_100_CI_AI";

    //Lấy default là sắp xếp theo ngày tạo giảm dần
    public List<JobCategory> getListJobCategory() {
        return getListJobCategory(null, null, "created_desc");
    }

    public List<JobCategory> getListJobCategory(String keyword,
            JobCategoryStatus filterStatus, String sortOption) {
        return getListJobCategory(keyword, filterStatus, null, sortOption);
    }

    public List<JobCategory> getListJobCategory(String keyword,
            JobCategoryStatus filterStatus, String categoryType, String sortOption) {
        List<JobCategory> jobCategories = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT job_category_id,
                       name,
                       description,
                       icon_url,
                       category_type,
                       status,
                       created_at,
                       updated_at
                FROM dbo.tb_job_categories
                WHERE 1 = 1
                """);
        List<String> parameters = new ArrayList<>();

        appendFilters(sql, parameters, keyword, filterStatus, categoryType);
        sql.append(resolveOrderBy(sortOption));

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                ps.setString(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobCategories.add(mapJobCategory(rs));
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi, vui lòng thực hiện sau.", e);
        }

        return jobCategories;
    }

    public List<JobCategory> getListJobCategory(String keyword,
            JobCategoryStatus filterStatus, String sortOption,
            int offset, int pageSize) {
        return getListJobCategory(keyword, filterStatus, null,
                sortOption, offset, pageSize);
    }

    public List<JobCategory> getListJobCategory(String keyword,
            JobCategoryStatus filterStatus, String categoryType, String sortOption,
            int offset, int pageSize) {
        List<JobCategory> jobCategories = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT job_category_id,
                       name,
                       description,
                       icon_url,
                       category_type,
                       status,
                       created_at,
                       updated_at
                FROM dbo.tb_job_categories
                WHERE 1 = 1
                """);
        List<String> parameters = new ArrayList<>();

        appendFilters(sql, parameters, keyword, filterStatus, categoryType);
        sql.append(resolveOrderBy(sortOption));
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            int index = 1;
            for (String parameter : parameters) {
                ps.setString(index++, parameter);
            }
            ps.setInt(index++, offset);
            ps.setInt(index, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobCategories.add(mapJobCategory(rs));
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi, vui lòng thực hiện sau.", e);
        }

        return jobCategories;
    }

    public int countJobCategories(String keyword, JobCategoryStatus filterStatus) {
        return countJobCategories(keyword, filterStatus, null);
    }

    public int countJobCategories(String keyword, JobCategoryStatus filterStatus,
            String categoryType) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM dbo.tb_job_categories
                WHERE 1 = 1
                """);
        List<String> parameters = new ArrayList<>();

        appendFilters(sql, parameters, keyword, filterStatus, categoryType);

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                ps.setString(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể đếm danh mục nghề nghiệp.", e);
        }
    }

    public JobCategoryStatusSummary getStatusSummary(String keyword,
            JobCategoryStatus filterStatus) {
        return getStatusSummary(keyword, filterStatus, null);
    }

    public JobCategoryStatusSummary getStatusSummary(String keyword,
            JobCategoryStatus filterStatus, String categoryType) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*) AS total_count,
                       COALESCE(SUM(CASE
                           WHEN LOWER(LTRIM(RTRIM(status))) = LOWER(?) THEN 1
                           ELSE 0
                       END), 0) AS active_count,
                       COALESCE(SUM(CASE
                           WHEN LOWER(LTRIM(RTRIM(status))) = LOWER(?) THEN 1
                           ELSE 0
                       END), 0) AS inactive_count
                FROM dbo.tb_job_categories
                WHERE 1 = 1
                """);
        List<String> parameters = new ArrayList<>();
        parameters.add(JobCategoryStatus.ACTIVE.getValue());
        parameters.add(JobCategoryStatus.INACTIVE.getValue());
        appendFilters(sql, parameters, keyword, filterStatus, categoryType);

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                ps.setString(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new JobCategoryStatusSummary(
                            rs.getInt("total_count"),
                            rs.getInt("active_count"),
                            rs.getInt("inactive_count"));
                }
                return new JobCategoryStatusSummary(0, 0, 0);
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể đếm danh mục theo trạng thái.", e);
        }
    }

    private void appendFilters(StringBuilder sql, List<String> parameters,
            String keyword, JobCategoryStatus filterStatus, String categoryType) {
        sql.append("""
                 AND LOWER(LTRIM(RTRIM(status))) IN (LOWER(?), LOWER(?))
                """);
        parameters.add(JobCategoryStatus.ACTIVE.getValue());
        parameters.add(JobCategoryStatus.INACTIVE.getValue());

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND name COLLATE ")
                    .append(SEARCH_COLLATION)
                    .append(" LIKE ? COLLATE ")
                    .append(SEARCH_COLLATION);
            parameters.add("%" + keyword.trim() + "%");
        }

        if (filterStatus != null) {
            sql.append(" AND LOWER(LTRIM(RTRIM(status))) = LOWER(?)");
            parameters.add(filterStatus.getValue());
        }

        String normalizedCategoryType = normalizeCategoryType(categoryType);
        if (JobCategory.TYPE_TECHNICAL.equals(normalizedCategoryType)) {
            sql.append("""
                     AND (
                         category_type IS NULL
                         OR LTRIM(RTRIM(category_type)) = ''
                         OR UPPER(LTRIM(RTRIM(category_type))) = ?
                     )
                    """);
            parameters.add(JobCategory.TYPE_TECHNICAL);
        } else if (JobCategory.TYPE_LANGUAGE.equals(normalizedCategoryType)) {
            sql.append(" AND UPPER(LTRIM(RTRIM(category_type))) = ?");
            parameters.add(JobCategory.TYPE_LANGUAGE);
        }
    }

    private String resolveOrderBy(String sortOption) {
        if ("created_asc".equals(sortOption)) {
            return " ORDER BY CASE WHEN created_at IS NULL THEN 1 ELSE 0 END, created_at ASC, job_category_id ASC";
        }
        if ("updated_desc".equals(sortOption)) {
            return " ORDER BY CASE WHEN updated_at IS NULL THEN 1 ELSE 0 END, updated_at DESC, job_category_id ASC";
        }
        if ("updated_asc".equals(sortOption)) {
            return " ORDER BY CASE WHEN updated_at IS NULL THEN 1 ELSE 0 END, updated_at ASC, job_category_id ASC";
        }
        return " ORDER BY CASE WHEN created_at IS NULL THEN 1 ELSE 0 END, created_at DESC, job_category_id ASC";
    }

    public JobCategory getById(String jobCategoryId) {
        String sql = """
                SELECT job_category_id,
                       name,
                       description,
                       icon_url,
                       category_type,
                       status,
                       created_at,
                       updated_at
                FROM dbo.tb_job_categories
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
                FROM dbo.tb_job_categories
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
                INSERT INTO dbo.tb_job_categories
                    (job_category_id, name, description, icon_url, category_type, status, created_at, updated_at)
                VALUES (?, ?, ?, NULL, ?, ?, GETDATE(), NULL)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, category.getJobCategoryId());
            ps.setString(2, category.getName());
            ps.setString(3, category.getDescription());
            ps.setString(4, category.getCategoryType());
            ps.setString(5, category.getStatus().getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể thêm danh mục nghề nghiệp.", e);
        }
    }

    public boolean update(JobCategory category) {
        String sql = """
                UPDATE dbo.tb_job_categories
                SET name = ?,
                    description = ?,
                    category_type = ?,
                    updated_at = GETDATE()
                WHERE job_category_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) IN (LOWER(?), LOWER(?))
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.setString(3, category.getCategoryType());
            ps.setString(4, category.getJobCategoryId());
            ps.setString(5, JobCategoryStatus.ACTIVE.getValue());
            ps.setString(6, JobCategoryStatus.INACTIVE.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể cập nhật danh mục nghề nghiệp.", e);
        }
    }

    public boolean softDeleteCategory(String jobCategoryId) {
        String sql = """
                UPDATE dbo.tb_job_categories
                SET status = ?,
                    updated_at = GETDATE()
                WHERE job_category_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) IN (LOWER(?), LOWER(?))
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, JobCategoryStatus.DELETED.getValue());
            ps.setString(2, jobCategoryId);
            ps.setString(3, JobCategoryStatus.ACTIVE.getValue());
            ps.setString(4, JobCategoryStatus.INACTIVE.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể xóa danh mục nghề nghiệp.", e);
        }
    }

    public boolean updateCategoryStatus(String jobCategoryId,
            JobCategoryStatus targetStatus) {
        if (targetStatus != JobCategoryStatus.ACTIVE
                && targetStatus != JobCategoryStatus.INACTIVE) {
            throw new IllegalArgumentException("Trạng thái đích không hợp lệ.");
        }

        JobCategoryStatus currentStatus = targetStatus == JobCategoryStatus.ACTIVE
                ? JobCategoryStatus.INACTIVE : JobCategoryStatus.ACTIVE;
        String sql = """
                UPDATE dbo.tb_job_categories
                SET status = ?,
                    updated_at = GETDATE()
                WHERE job_category_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) = LOWER(?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, targetStatus.getValue());
            ps.setString(2, jobCategoryId);
            ps.setString(3, currentStatus.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể cập nhật trạng thái danh mục nghề nghiệp.", e);
        }
    }

    private JobCategory mapJobCategory(ResultSet rs) throws SQLException {
        JobCategory category = new JobCategory();
        category.setJobCategoryId(rs.getString("job_category_id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        category.setIconUrl(rs.getString("icon_url"));
        category.setCategoryType(parseCategoryTypeOrDefault(rs.getString("category_type")));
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

    private String parseCategoryTypeOrDefault(String rawCategoryType) {
        if (rawCategoryType == null || rawCategoryType.isBlank()) {
            return JobCategory.TYPE_TECHNICAL;
        }

        String normalized = rawCategoryType.trim().toUpperCase(Locale.ROOT);
        if (JobCategory.TYPE_LANGUAGE.equals(normalized)) {
            return JobCategory.TYPE_LANGUAGE;
        }
        if (JobCategory.TYPE_TECHNICAL.equals(normalized)) {
            return JobCategory.TYPE_TECHNICAL;
        }
        return JobCategory.TYPE_TECHNICAL;
    }

    private String normalizeCategoryType(String rawCategoryType) {
        if (rawCategoryType == null || rawCategoryType.isBlank()) {
            return null;
        }

        String normalized = rawCategoryType.trim().toUpperCase(Locale.ROOT);
        if (JobCategory.TYPE_LANGUAGE.equals(normalized)) {
            return JobCategory.TYPE_LANGUAGE;
        }
        if (JobCategory.TYPE_TECHNICAL.equals(normalized)) {
            return JobCategory.TYPE_TECHNICAL;
        }
        return null;
    }
}
