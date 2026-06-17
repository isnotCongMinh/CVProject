package dal.cvapply;

import dal.DAO;
import java.sql.*;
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
}
