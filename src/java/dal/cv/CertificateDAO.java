package dal.cv;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cv.Certificate;

public class CertificateDAO extends DAO {

    public List<Certificate> getListCertificateByCvId(String cvId) {
        try {
            List<Certificate> certificateList = new ArrayList<>();
            String sql = """
                         select * from tb_certificates
                         where cv_id = ?
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                Certificate certificate = new Certificate();

                certificate.setCertificateId(rs.getString("certificate_id")
                );

                certificate.setCvId(rs.getString("cv_id")
                );

                // convert datetime -> LocalDateTime
                Timestamp issueDate = rs.getTimestamp("issue_date");

                certificate.setIssueDate(issueDate != null ? issueDate.toLocalDateTime() : null
                );

                certificate.setName(rs.getString("name")
                );

                certificateList.add(certificate);
            }

            ps.close();
            rs.close();
            return certificateList;
        } catch (Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }

    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_certificates where cv_id = ?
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

    public void createListCertificate(List<Certificate> certificate) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_certificates]
                                    ([certificate_id]
                                    ,[cv_id]
                                    ,[issue_date]
                                    ,[name])
                              VALUES
                               ( ?, ?, ?, ? )
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (Certificate cs : certificate) {
                index = 1;
                ps.setString(index++, cs.getCertificateId());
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
