package dal.cv;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cv.WorkExperience;


public class WorkExperienceDAO extends DAO {
    public List<WorkExperience> getListWorkExperienceByCvId(String cvId) {
        try {
            List<WorkExperience> workExperienceList = new ArrayList<>();
            String sql = """
                         select * from [tb_work_experiences]
                         where cv_id = ?
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                WorkExperience we =new WorkExperience();

                we.setExperienceId(rs.getString("experience_id"));

                we.setCvId(rs.getString("cv_id"));

                // convert datetime -> LocalDateTime
                Timestamp startDate =rs.getTimestamp("date_start");

                Timestamp endDate =rs.getTimestamp("date_end");

                we.setDateStart(startDate != null? startDate.toLocalDateTime(): null);

                we.setDateEnd(endDate != null? endDate.toLocalDateTime(): null);

                we.setCompanyName(rs.getString("company_name"));

                we.setPosition(rs.getString("position") );

                we.setDescription(rs.getString("description"));

                workExperienceList.add(we);
            }
            ps.close();
            rs.close();
            return workExperienceList;
        } catch(Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }
    
    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_work_experiences where cv_id = ?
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

    public void createListExperience(List<WorkExperience> workExperiences) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_work_experiences]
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
            for (WorkExperience cs : workExperiences) {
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
