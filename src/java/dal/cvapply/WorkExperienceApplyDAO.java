package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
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

    public List<WorkExperienceApply> getByCvApplyId(String cvApplyId) {
        List<WorkExperienceApply> experiences = new ArrayList<>();
        String sql = """
                SELECT experience_id,
                       cv_id,
                       date_start,
                       date_end,
                       company_name,
                       position,
                       description
                FROM tb_work_experiences_apply
                WHERE cv_id = ?
                ORDER BY date_start DESC, experience_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WorkExperienceApply experience = new WorkExperienceApply();
                    experience.setExperienceId(rs.getString("experience_id"));
                    experience.setCvId(rs.getString("cv_id"));
                    Timestamp dateStart = rs.getTimestamp("date_start");
                    Timestamp dateEnd = rs.getTimestamp("date_end");
                    if (dateStart != null) {
                        experience.setDateStart(dateStart.toLocalDateTime());
                    }
                    if (dateEnd != null) {
                        experience.setDateEnd(dateEnd.toLocalDateTime());
                    }
                    experience.setCompanyName(rs.getString("company_name"));
                    experience.setPosition(rs.getString("position"));
                    experience.setDescription(rs.getString("description"));
                    experiences.add(experience);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải kinh nghiệm trong CV ứng tuyển.", e);
        }
        return experiences;
    }
}
