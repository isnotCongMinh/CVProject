package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.List;
import model.cvapply.EducationApply;



public class EducationApplyDAO extends DAO {

    public void createListEducationApply(List<EducationApply> educations) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_educations_apply]
                               ([education_id]
                               ,[cv_id]
                               ,[date_start]
                               ,[date_end]
                               ,[school_name]
                               ,[major]
                               ,[description])
                         VALUES
                               ( ?, ?, ?, ? ,?,?,?)
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (EducationApply cs : educations) {
                index = 1;
                ps.setString(index++, cs.getEducationId());
                ps.setString(index++, cs.getCvId());
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateStart()));
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateEnd()));
                ps.setString(index++, cs.getSchoolName());
                ps.setString(index++, cs.getMajor());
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
