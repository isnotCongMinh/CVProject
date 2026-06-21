package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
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

    public List<EducationApply> getByCvApplyId(String cvApplyId) {
        List<EducationApply> educations = new ArrayList<>();
        String sql = """
                SELECT education_id,
                       cv_id,
                       date_start,
                       date_end,
                       school_name,
                       major,
                       description
                FROM tb_educations_apply
                WHERE cv_id = ?
                ORDER BY date_start DESC, education_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EducationApply education = new EducationApply();
                    education.setEducationId(rs.getString("education_id"));
                    education.setCvId(rs.getString("cv_id"));
                    Timestamp dateStart = rs.getTimestamp("date_start");
                    Timestamp dateEnd = rs.getTimestamp("date_end");
                    if (dateStart != null) {
                        education.setDateStart(dateStart.toLocalDateTime());
                    }
                    if (dateEnd != null) {
                        education.setDateEnd(dateEnd.toLocalDateTime());
                    }
                    education.setSchoolName(rs.getString("school_name"));
                    education.setMajor(rs.getString("major"));
                    education.setDescription(rs.getString("description"));
                    educations.add(education);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải học vấn trong CV ứng tuyển.", e);
        }
        return educations;
    }
}
