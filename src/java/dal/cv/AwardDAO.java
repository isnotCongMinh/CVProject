package dal.cv;

import dal.DAO;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.cv.Award;


public class AwardDAO extends DAO {
    public List<Award> getListAwardByCvId(String cvId) {
        try {
            List<Award> awardList = new ArrayList<>();
            String sql = """
                         select * from [tb_awards]
                         where cv_id = ?
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                Award award = new Award();

                award.setAwardId(rs.getString("award_id"));

                award.setCvId(rs.getString("cv_id"));

                // convert datetime -> LocalDateTime
                Timestamp issueDate =rs.getTimestamp("issue_date");

                award.setIssueDate(issueDate != null? issueDate.toLocalDateTime(): null);

                award.setName(rs.getString("name"));

                awardList.add(award);
            }

            rs.close();
            ps.close();

            return awardList;
        } catch(Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }
    
    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_awards where cv_id = ?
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

    public void createListAward(List<Award> awards) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_awards]
                               ([award_id]
                               ,[cv_id]
                               ,[issue_date]
                               ,[name])
                         VALUES
                               ( ?, ?, ?, ? )
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (Award cs : awards) {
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
}
