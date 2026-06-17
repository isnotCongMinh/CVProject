package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.List;
import model.cvapply.ReferenceApply;



public class ReferenceApplyDAO extends DAO {


    public void createListReferenceApply(List<ReferenceApply> references) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_references_apply]
                               ([reference_id]
                               ,[cv_id]
                               ,[name])
                         VALUES
                               ( ?, ?, ?)
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (ReferenceApply cs : references) {
                index = 1;
                ps.setString(index++, cs.getReferenceId());
                ps.setString(index++, cs.getCvId());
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
