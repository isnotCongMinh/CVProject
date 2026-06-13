package dal.cv;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cv.Education;



public class EducationDAO extends DAO {
    public List<Education> getListEducationByCvId(String cvId) {
        try {
            List<Education> educationList = new ArrayList<>();
            String sql = """
                         select * from [tb_educations]
                         where cv_id = ?
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                Education education =new Education();

                education.setEducationId(rs.getString("education_id"));

                education.setCvId(rs.getString("cv_id"));

                // convert datetime -> LocalDateTime
                Timestamp startDate =rs.getTimestamp("date_start");

                Timestamp endDate =rs.getTimestamp("date_end");

                education.setDateStart(startDate != null? startDate.toLocalDateTime(): null);

                education.setDateEnd(endDate != null? endDate.toLocalDateTime(): null);

                education.setSchoolName(rs.getString("school_name"));

                education.setMajor(rs.getString("major"));

                education.setDescription(rs.getString("description"));

                educationList.add(education);
            }
            ps.close();
            rs.close();
            return educationList;
        } catch(Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }
    
    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_educations where cv_id = ?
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

    public void createListEducation(List<Education> educations) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_educations]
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
            for (Education cs : educations) {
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
