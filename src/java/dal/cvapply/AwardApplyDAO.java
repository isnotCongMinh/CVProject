package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cvapply.AwardApply;


public class AwardApplyDAO extends DAO {


    public void createListAwardApply(List<AwardApply> awards) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_awards_apply]
                               ([award_id]
                               ,[cv_id]
                               ,[issue_date]
                               ,[name])
                         VALUES
                               ( ?, ?, ?, ? )
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (AwardApply cs : awards) {
                index = 1;
                ps.setString(index++, cs.getAwardId());
                ps.setString(index++, cs.getCvId());
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getIssueDate()));
                ps.setString(index++, cs.getName());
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

    public List<AwardApply> getByCvApplyId(String cvApplyId) {
        List<AwardApply> awards = new ArrayList<>();
        String sql = """
                SELECT award_id,
                       cv_id,
                       issue_date,
                       name
                FROM tb_awards_apply
                WHERE cv_id = ?
                ORDER BY issue_date DESC, award_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AwardApply award = new AwardApply();
                    award.setAwardId(rs.getString("award_id"));
                    award.setCvId(rs.getString("cv_id"));
                    Timestamp issueDate = rs.getTimestamp("issue_date");
                    if (issueDate != null) {
                        award.setIssueDate(issueDate.toLocalDateTime());
                    }
                    award.setName(rs.getString("name"));
                    awards.add(award);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải giải thưởng trong CV ứng tuyển.", e);
        }
        return awards;
    }
}
