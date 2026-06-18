package dal.cv;

import dal.DAO;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.cv.CvAttachment;

public class CvAttachmentDAO extends DAO {

    public List<CvAttachment> getListCvAttachmentByCandidateId(String candidateId) {
        List<CvAttachment> attachments = new ArrayList<>();
        try {
            String sql = """
                    SELECT *
                    FROM tb_cv_attachments
                    WHERE candidate_id = ?
                    ORDER BY updated_at DESC
                    """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(1, candidateId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                attachments.add(mapAttachment(rs));
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("He thong loi vui long thuc hien sau.");
        }
        return attachments;
    }

    public CvAttachment getByIdAndCandidateId(String attachmentId, String candidateId) {
        CvAttachment attachment = null;
        try {
            String sql = """
                    SELECT *
                    FROM tb_cv_attachments
                    WHERE cv_attachments_id = ? AND candidate_id = ?
                    """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(1, attachmentId);
            ps.setString(2, candidateId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                attachment = mapAttachment(rs);
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("He thong loi vui long thuc hien sau.");
        }
        return attachment;
    }

    public void create(CvAttachment attachment) {
        try {
            String sql = """
                    INSERT INTO tb_cv_attachments
                    (cv_attachments_id, candidate_id, url, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?)
                    """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(1, attachment.getCvAttachmentsId());
            ps.setString(2, attachment.getCandidateId());
            ps.setString(3, attachment.getUrl());
            ps.setTimestamp(4, Timestamp.valueOf(attachment.getCreatedAt()));
            ps.setTimestamp(5, Timestamp.valueOf(attachment.getUpdatedAt()));
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("He thong loi vui long thuc hien sau.");
        }
    }

    public CvAttachment create(String candidateId, String url) {
        CvAttachment attachment = new CvAttachment();
        LocalDateTime now = LocalDateTime.now();
        attachment.setCvAttachmentsId(java.util.UUID.randomUUID().toString());
        attachment.setCandidateId(candidateId);
        attachment.setUrl(url);
        attachment.setCreatedAt(now);
        attachment.setUpdatedAt(now);
        create(attachment);
        return attachment;
    }

    private CvAttachment mapAttachment(ResultSet rs) throws Exception {
        CvAttachment attachment = new CvAttachment();
        attachment.setCvAttachmentsId(rs.getString("cv_attachments_id"));
        attachment.setCandidateId(rs.getString("candidate_id"));
        attachment.setUrl(rs.getString("url"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        attachment.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
        attachment.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);
        return attachment;
    }
}
