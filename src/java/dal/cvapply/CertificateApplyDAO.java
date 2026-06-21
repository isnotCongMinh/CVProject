package dal.cvapply;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cvapply.CertificateApply;

public class CertificateApplyDAO extends DAO {

    public void createListCertificateApply(List<CertificateApply> certificate) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_certificates_apply]
                                    ([certificate_id]
                                    ,[cv_id]
                                    ,[issue_date]
                                    ,[name])
                              VALUES
                               ( ?, ?, ?, ? )
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (CertificateApply cs : certificate) {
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

    public List<CertificateApply> getByCvApplyId(String cvApplyId) {
        List<CertificateApply> certificates = new ArrayList<>();
        String sql = """
                SELECT certificate_id,
                       cv_id,
                       issue_date,
                       name
                FROM tb_certificates_apply
                WHERE cv_id = ?
                ORDER BY issue_date DESC, certificate_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CertificateApply certificate = new CertificateApply();
                    certificate.setCertificateId(rs.getString("certificate_id"));
                    certificate.setCvId(rs.getString("cv_id"));
                    Timestamp issueDate = rs.getTimestamp("issue_date");
                    if (issueDate != null) {
                        certificate.setIssueDate(issueDate.toLocalDateTime());
                    }
                    certificate.setName(rs.getString("name"));
                    certificates.add(certificate);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải chứng chỉ trong CV ứng tuyển.", e);
        }
        return certificates;
    }
}
