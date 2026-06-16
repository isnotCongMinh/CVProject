package dal.cv;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cv.Project;


public class ProjectDAO extends DAO {
    public List<Project> getListProjectByCvId(String cvId) {
        try {
            List<Project> projectList = new ArrayList<>();
            String sql = """
                         select * from [tb_projects]
                         where cv_id = ?
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                Project project = new Project();

                project.setProjectId(rs.getString("project_id"));

                project.setCvId(rs.getString("cv_id"));

                // convert datetime -> LocalDateTime
                Timestamp startDate =rs.getTimestamp("date_start");

                Timestamp endDate = rs.getTimestamp("date_end");

                project.setDateStart(startDate != null? startDate.toLocalDateTime(): null);

                project.setDateEnd(endDate != null? endDate.toLocalDateTime(): null);

                project.setProjectName(rs.getString("project_name"));

                project.setPosition(rs.getString("position"));

                project.setDescription(rs.getString("description"));

                projectList.add(project);
            }
            ps.close();
            rs.close();
            return projectList;
        } catch(Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }
    
    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_projects where cv_id = ?
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, id);
            ps.execute();
            ps.close();

        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    }

    public void createListProject(List<Project> projects) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_projects]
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
            for (Project cs : projects) {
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
}
