package dal.cvapply;

import dal.DAO;
import java.sql.*;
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
}
