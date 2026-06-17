package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.List;
import model.cvapply.WorkExperienceApply;


public class WorkExperienceApplyDAO extends DAO {
   

    public void createListExperienceApply(List<WorkExperienceApply> workExperiences) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_work_experiences_apply]
                               ([experience_id]
                               ,[cv_id]
                               ,[date_start]
                               ,[date_end]
                               ,[company_name]
                               ,[position]
                               ,[description])
                         VALUES
                               ( ?, ?, ?, ? ,?,?,?)
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (WorkExperienceApply cs : workExperiences) {
                index = 1;
                ps.setString(index++, cs.getExperienceId());
                ps.setString(index++, cs.getCvId());
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateStart()));
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateEnd()));
                ps.setString(index++, cs.getCompanyName());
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
