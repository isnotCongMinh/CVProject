package dal.jobcategory;

import dal.DAO;
import enums.JobCategoryStatus;
import java.util.ArrayList;
import java.util.List;
import model.JobCategory;
import java.sql.*;

public class JobCategoryDAO extends DAO{
    public List<JobCategory> getListJobCategory() {
    List<JobCategory> jobCategories = new ArrayList<>();
    try {
        String sql = """
                SELECT
                    job_category_id,
                    name,
                    description,
                    icon_url,
                    status,
                    created_at,
                    updated_at
                FROM tb_job_categories
                ORDER BY created_at DESC
                """;

        PreparedStatement ps = this.connection.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            JobCategory category = new JobCategory();

            category.setJobCategoryId(rs.getString("job_category_id"));
            category.setName( rs.getString("name"));
            category.setDescription(rs.getString("description"));
            category.setIconUrl(rs.getString("icon_url"));
            String status = rs.getString("status");
            if (status != null) {
                category.setStatus(JobCategoryStatus.valueOf(status.toUpperCase()));
            }

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                category.setCreatedAt(createdAt.toLocalDateTime());
            }

            Timestamp updatedAt = rs.getTimestamp("updated_at");
            if (updatedAt != null) {
                category.setUpdatedAt(updatedAt.toLocalDateTime());
            }
            jobCategories.add(category);
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        this.status = e.getMessage();
        e.printStackTrace();
        throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
    }

    return jobCategories;
}
}
