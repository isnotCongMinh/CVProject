package dal.cvapply;

import dal.DAO;
import enums.ApplyStatus;
import enums.ApplyType;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.cvapply.CvApply;
import model.cvapply.CvApplySummary;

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

    public List<CvApply> getCvApplicationsByJobId(String jobId) {
        return getCvApplicationsByJobId(jobId, "newest");
    }

    public List<CvApply> getCvApplicationsByJobId(String jobId,
            String scoreSort) {
        List<CvApply> applications = new ArrayList<>();
        String sql = """
                SELECT cv_id,
                       job_id,
                       candidate_id,
                       full_name,
                       expected_job_title,
                       avatar_url,
                       score,
                       is_reading,
                       apply_type,
                       status,
                       apply_at
                FROM tb_cv_apply
                WHERE job_id = ?
                """ + resolveApplicationOrderBy(scoreSort);

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapListItem(rs));
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải danh sách CV ứng tuyển.", e);
        }
        return applications;
    }

    private String resolveApplicationOrderBy(String scoreSort) {
        if ("desc".equals(scoreSort)) {
            return """
                    ORDER BY CASE WHEN score IS NULL THEN 1 ELSE 0 END,
                             score DESC,
                             apply_at DESC,
                             cv_id ASC
                    """;
        }
        if ("asc".equals(scoreSort)) {
            return """
                    ORDER BY CASE WHEN score IS NULL THEN 1 ELSE 0 END,
                             score ASC,
                             apply_at DESC,
                             cv_id ASC
                    """;
        }
        return """
                ORDER BY apply_at DESC, cv_id ASC
                """;
    }

    public CvApplySummary getSummaryByJobId(String jobId) {
        String sql = """
                SELECT COUNT(*) AS total_count,
                       COALESCE(SUM(CASE
                           WHEN is_reading = 0 OR is_reading IS NULL THEN 1
                           ELSE 0
                       END), 0) AS unread_count
                FROM tb_cv_apply
                WHERE job_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CvApplySummary(
                            rs.getInt("total_count"),
                            rs.getInt("unread_count"));
                }
                return new CvApplySummary(0, 0);
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể đếm CV ứng tuyển.", e);
        }
    }

    public CvApply getById(String cvApplyId) {
        String sql = """
                SELECT cv_id,
                       job_id,
                       candidate_id,
                       full_name,
                       expected_job_title,
                       avatar_url,
                       gender,
                       phone_number,
                       email,
                       website,
                       address,
                       career_objective,
                       hobby,
                       score,
                       is_reading,
                       apply_type,
                       status,
                       attachment_url,
                       apply_at,
                       date_of_birth
                FROM tb_cv_apply
                WHERE cv_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapDetail(rs) : null;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải CV ứng tuyển.", e);
        }
    }

    public boolean markAsRead(String cvApplyId, String jobId) {
        String sql = """
                UPDATE tb_cv_apply
                SET is_reading = 1
                WHERE cv_id = ?
                  AND job_id = ?
                  AND (is_reading = 0 OR is_reading IS NULL)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            ps.setString(2, jobId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể cập nhật trạng thái xem CV.", e);
        }
    }

    public boolean updateScore(String cvApplyId, double score) {
        String sql = """
                UPDATE tb_cv_apply
                SET score = ?
                WHERE cv_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, score);
            ps.setString(2, cvApplyId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể cập nhật điểm phù hợp của CV ứng tuyển.", e);
        }
    }

    private CvApply mapListItem(ResultSet rs) throws SQLException {
        CvApply application = new CvApply();
        application.setCvId(rs.getString("cv_id"));
        application.setJobId(rs.getString("job_id"));
        application.setCandidateId(rs.getString("candidate_id"));
        application.setFullName(rs.getString("full_name"));
        application.setExpectedJobTitle(rs.getString("expected_job_title"));
        application.setAvatarUrl(rs.getString("avatar_url"));

        float score = rs.getFloat("score");
        application.setScore(rs.wasNull() ? null : score);

        boolean reading = rs.getBoolean("is_reading");
        application.setIsReading(rs.wasNull() ? null : reading);
        application.setApplyType(parseApplyType(rs.getString("apply_type")));
        application.setStatus(parseApplyStatus(rs.getString("status")));

        Timestamp applyAt = rs.getTimestamp("apply_at");
        if (applyAt != null) {
            application.setApplyAt(applyAt.toLocalDateTime());
        }
        return application;
    }

    private CvApply mapDetail(ResultSet rs) throws SQLException {
        CvApply application = mapListItem(rs);

        boolean gender = rs.getBoolean("gender");
        application.setGender(rs.wasNull() ? null : gender);
        application.setPhoneNumber(rs.getString("phone_number"));
        application.setEmail(rs.getString("email"));
        application.setWebsite(rs.getString("website"));
        application.setAddress(rs.getString("address"));
        application.setCareerObjective(rs.getString("career_objective"));
        application.setHobby(rs.getString("hobby"));
        application.setApplyType(parseApplyType(rs.getString("apply_type")));
        application.setAttachmentUrl(rs.getString("attachment_url"));

        Timestamp dateOfBirth = rs.getTimestamp("date_of_birth");
        if (dateOfBirth != null) {
            application.setDateOfBirth(dateOfBirth.toLocalDateTime());
        }
        return application;
    }

    private ApplyStatus parseApplyStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return null;
        }

        String normalized = rawStatus.trim().toLowerCase(Locale.ROOT);
        for (ApplyStatus applyStatus : ApplyStatus.values()) {
            if (applyStatus.getValue().equalsIgnoreCase(normalized)
                    || applyStatus.name().equalsIgnoreCase(normalized)) {
                return applyStatus;
            }
        }
        return null;
    }

    private ApplyType parseApplyType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            return null;
        }

        String normalized = rawType.trim().toLowerCase(Locale.ROOT);
        for (ApplyType applyType : ApplyType.values()) {
            if (applyType.getValue().equalsIgnoreCase(normalized)
                    || applyType.name().equalsIgnoreCase(normalized)) {
                return applyType;
            }
        }
        return null;
    }

    private String getApplyTypeValue(ApplyType applyType) {
        return applyType == null ? null : applyType.getValue();
    }

    private String getApplyStatusValue(ApplyStatus status) {
        return status == null ? null : status.getValue();
    }
    public boolean updateStatus(
        String cvId,
        ApplyStatus status,
        String reason) {

    String sql = """
        UPDATE tb_cv_apply
        SET status = ?,
            reject_reason = ?
        WHERE cv_id = ?
        """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);

        st.setString(
                1,
                status.getValue());

        st.setString(
                2,
                reason);

        st.setString(
                3,
                cvId);

        return st.executeUpdate() > 0;

    } catch (Exception e) {

        e.printStackTrace();
    }

    return false;
}
    public boolean rejectApplication(
        String cvId,
        String reason) {

    String sql = """
        UPDATE tb_cv_apply
        SET status = ?,
            reject_reason = ?
        WHERE cv_id = ?
        """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);

        st.setString(
                1,
                ApplyStatus.REJECT.getValue());

        st.setString(2, reason);

        st.setString(3, cvId);

        return st.executeUpdate() > 0;

    } catch (Exception e) {

        e.printStackTrace();
    }

    return false;
}
    public boolean approveApplication(
        String cvId) {

    String sql = """
        UPDATE tb_cv_apply
        SET status = ?,
            reject_reason = NULL
        WHERE cv_id = ?
        """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);

        st.setString(
                1,
                ApplyStatus.APPROVE.getValue());

        st.setString(2, cvId);

        return st.executeUpdate() > 0;

    } catch (Exception e) {

        e.printStackTrace();
    }

    return false;
}
}
