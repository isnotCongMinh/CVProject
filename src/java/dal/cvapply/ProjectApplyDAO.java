package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cvapply.ProjectApply;


public class ProjectApplyDAO extends DAO {
    

    public void createListProjectApply(List<ProjectApply> projects) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_projects_apply]
                               ([project_id]
                               ,[cv_id]
                               ,[date_start]
                               ,[date_end]
                               ,[project_name]
                               ,[position]
                               ,[description])
                         VALUES
                               ( ?, ?, ?, ? ,?,?,?)
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (ProjectApply cs : projects) {
                index = 1;
                ps.setString(index++, cs.getProjectId());
                ps.setString(index++, cs.getCvId());
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateStart()));
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateEnd()));
                ps.setString(index++, cs.getProjectName());
                ps.setString(index++, cs.getPosition());
                ps.setString(index++, cs.getDescription());
                
                
                ps.addBatch();
            }
            ps.executeBatch();
            ps.close();

        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    }

    public List<ProjectApply> getByCvApplyId(String cvApplyId) {
        List<ProjectApply> projects = new ArrayList<>();
        String sql = """
                SELECT project_id,
                       cv_id,
                       date_start,
                       date_end,
                       project_name,
                       position,
                       description
                FROM tb_projects_apply
                WHERE cv_id = ?
                ORDER BY date_start DESC, project_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProjectApply project = new ProjectApply();
                    project.setProjectId(rs.getString("project_id"));
                    project.setCvId(rs.getString("cv_id"));
                    Timestamp dateStart = rs.getTimestamp("date_start");
                    Timestamp dateEnd = rs.getTimestamp("date_end");
                    if (dateStart != null) {
                        project.setDateStart(dateStart.toLocalDateTime());
                    }
                    if (dateEnd != null) {
                        project.setDateEnd(dateEnd.toLocalDateTime());
                    }
                    project.setProjectName(rs.getString("project_name"));
                    project.setPosition(rs.getString("position"));
                    project.setDescription(rs.getString("description"));
                    projects.add(project);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải dự án trong CV ứng tuyển.", e);
        }
        return projects;
    }
}
