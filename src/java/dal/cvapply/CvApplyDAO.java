package dal.cvapply;

import dal.DAO;
import enums.ApplyStatus;
import enums.ApplyType;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import model.cvapply.CvApply;

public class CvApplyDAO extends DAO {

    public boolean hasApplied(String jobId, String candidateId) {
        try {
            String sql = """
                    SELECT COUNT(*) AS total
                    FROM tb_cv_apply
                    WHERE job_id = ? AND candidate_id = ?
                    """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(1, jobId);
            ps.setString(2, candidateId);
            ResultSet rs = ps.executeQuery();

            boolean exists = false;
            if (rs.next()) {
                exists = rs.getInt("total") > 0;
            }

            rs.close();
            ps.close();
            return exists;
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("He thong loi vui long thuc hien sau.");
        }
    }

    public void create(CvApply cvApply) {
        try {
            String sql = """
                    INSERT INTO tb_cv_apply
                    (cv_id, job_id, candidate_id, full_name, expected_job_title, avatar_url,
                     gender, phone_number, email, website, address, career_objective, hobby,
                     score, is_reading, apply_type, status, attachment_url, apply_at, date_of_birth)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            int index = 1;
            ps.setString(index++, cvApply.getCvId());
            ps.setString(index++, cvApply.getJobId());
            ps.setString(index++, cvApply.getCandidateId());
            ps.setString(index++, cvApply.getFullName());
            ps.setString(index++, cvApply.getExpectedJobTitle());
            ps.setString(index++, cvApply.getAvatarUrl());
            if (cvApply.getGender() == null) {
                ps.setNull(index++, Types.BIT);
            } else {
                ps.setBoolean(index++, cvApply.getGender());
            }
            ps.setString(index++, cvApply.getPhoneNumber());
            ps.setString(index++, cvApply.getEmail());
            ps.setString(index++, cvApply.getWebsite());
            ps.setString(index++, cvApply.getAddress());
            ps.setString(index++, cvApply.getCareerObjective());
            ps.setString(index++, cvApply.getHobby());
            if (cvApply.getScore() == null) {
                ps.setNull(index++, Types.FLOAT);
            } else {
                ps.setFloat(index++, cvApply.getScore());
            }
            ps.setBoolean(index++, Boolean.TRUE.equals(cvApply.getIsReading()));
            ps.setString(index++, getApplyTypeValue(cvApply.getApplyType()));
            ps.setString(index++, getApplyStatusValue(cvApply.getStatus()));
            ps.setString(index++, cvApply.getAttachmentUrl());
            ps.setTimestamp(index++, Timestamp.valueOf(cvApply.getApplyAt()));
            if (cvApply.getDateOfBirth() == null) {
                ps.setNull(index++, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(index++, Timestamp.valueOf(cvApply.getDateOfBirth()));
            }

            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("He thong loi vui long thuc hien sau.");
        }
    }

    private String getApplyTypeValue(ApplyType applyType) {
        return applyType == null ? null : applyType.getValue();
    }

    private String getApplyStatusValue(ApplyStatus status) {
        return status == null ? null : status.getValue();
    }
}
