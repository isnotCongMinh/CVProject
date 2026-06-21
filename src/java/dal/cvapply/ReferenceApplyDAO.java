package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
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

    public List<ReferenceApply> getByCvApplyId(String cvApplyId) {
        List<ReferenceApply> references = new ArrayList<>();
        String sql = """
                SELECT reference_id,
                       cv_id,
                       name
                FROM tb_references_apply
                WHERE cv_id = ?
                ORDER BY name ASC, reference_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReferenceApply reference = new ReferenceApply();
                    reference.setReferenceId(rs.getString("reference_id"));
                    reference.setCvId(rs.getString("cv_id"));
                    reference.setName(rs.getString("name"));
                    references.add(reference);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải người giới thiệu trong CV ứng tuyển.", e);
        }
        return references;
    }
}
