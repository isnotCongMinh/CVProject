package dal.cv;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cv.Reference;



public class ReferenceDAO extends DAO {
    public List<Reference> getListReferenceByCvId(String cvId) {
        try {
            List<Reference> referenceList = new ArrayList<>();
            String sql = """
                         select * from tb_references
                         where cv_id = ?
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                Reference reference =new Reference();

                reference.setReferenceId(rs.getString("reference_id"));

                reference.setCvId(rs.getString("cv_id"));

                reference.setName(rs.getString("name"));

                referenceList.add(reference);
            }
            ps.close();
            rs.close();
            return referenceList;
        } catch(Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }
    
    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_references where cv_id = ?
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

    public void createListReference(List<Reference> references) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_references]
                               ([reference_id]
                               ,[cv_id]
                               ,[name])
                         VALUES
                               ( ?, ?, ?)
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (Reference cs : references) {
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
