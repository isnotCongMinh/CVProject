package dal.cvapply;

import dal.DAO;
import enums.ApplyStatus;
import enums.ApplyType;
import enums.CvStatus;
import java.text.Normalizer;
import java.sql.Connection;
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

    private static volatile boolean cvStatusSnapshotColumnChecked;

    public CvApplyDAO() {
        super();
    }

    public CvApplyDAO(Connection connection) {
        super(connection);
    }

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

    public CvApply getAppliedCvInfoByCandidateAndJob(String candidateId, String jobId) {
        String sql = """
                SELECT TOP 1
                       cva.cv_id,
                       cva.job_id,
                       cva.candidate_id,
                       cva.full_name,
                       cva.expected_job_title,
                       cva.avatar_url,
                       cva.gender,
                       cva.phone_number,
                       cva.email,
                       cva.website,
                       cva.address,
                       cva.career_objective,
                       cva.hobby,
                       cva.score,
                       cva.is_reading,
                       cva.apply_type,
                       cva.status,
                       COALESCE(cva.cv_status_snapshot, fallback_cv.status) AS cv_status_snapshot,
                       cva.attachment_url,
                       cva.apply_at,
                       cva.date_of_birth
                FROM tb_cv_apply cva
                OUTER APPLY (
                    SELECT TOP 1 cv.status
                    FROM tb_cv cv
                    WHERE cv.candidate_id = cva.candidate_id
                      AND (
                          cv.cv_id = cva.cv_id
                          OR (
                              ISNULL(cv.full_name, '') = ISNULL(cva.full_name, '')
                              AND ISNULL(cv.expected_job_title, '') = ISNULL(cva.expected_job_title, '')
                              AND ISNULL(cv.email, '') = ISNULL(cva.email, '')
                              AND ISNULL(cv.phone_number, '') = ISNULL(cva.phone_number, '')
                          )
                      )
                    ORDER BY CASE WHEN cv.cv_id = cva.cv_id THEN 0 ELSE 1 END,
                             cv.updated_at DESC
                ) fallback_cv
                WHERE cva.candidate_id = ?
                  AND cva.job_id = ?
                ORDER BY cva.apply_at DESC, cva.cv_id ASC
                """;

        try {
            ensureCvStatusSnapshotColumn();
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, candidateId);
                ps.setString(2, jobId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapDetail(rs) : null;
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Khong the tai thong tin CV da ung tuyen.", e);
        }
    }

    public void create(CvApply cvApply) {
        try {
            ensureCvStatusSnapshotColumn();
            String sql = """
                    INSERT INTO tb_cv_apply
                    (cv_id, job_id, candidate_id, full_name, expected_job_title, avatar_url,
                     gender, phone_number, email, website, address, career_objective, hobby,
                     score, is_reading, apply_type, status, cv_status_snapshot, attachment_url,
                     apply_at, date_of_birth)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
            ps.setString(index++, getCvStatusValue(cvApply.getCvStatusSnapshot()));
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

    /**
     * Returns pending applications which do not have a completed AI Matching
     * result. A zero score is completed too; eligibility never depends on
     * tb_cv_apply.score.
     */
    public List<CvApply> getPendingApplicationsWithoutCompletedMatch(
            String jobId) {
        List<CvApply> applications = new ArrayList<>();
        String sql = """
                SELECT cva.cv_id,
                       cva.job_id,
                       cva.candidate_id,
                       cva.full_name,
                       cva.expected_job_title,
                       cva.career_objective,
                       cva.avatar_url,
                       cva.score,
                       cva.is_reading,
                       cva.apply_type,
                       cva.status,
                       cva.attachment_url,
                       cva.apply_at
                FROM tb_cv_apply cva
                WHERE cva.job_id = ?
                  AND cva.status = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM tb_cv_match_results mr
                      WHERE mr.cv_apply_id = cva.cv_id
                        AND mr.job_id = cva.job_id
                        AND UPPER(LTRIM(RTRIM(mr.status))) = ?
                  )
                ORDER BY cva.apply_at DESC, cva.cv_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            ps.setString(2, ApplyStatus.PENDING.getValue());
            ps.setString(3, "SUCCESS");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapListItem(rs));
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải danh sách CV chưa được AI Matching.", e);
        }
        return applications;
    }

    public List<CvApply> getCvApplicationsByJobId(String jobId,
            String scoreSort) {
        return getCvApplicationsByJobId(jobId, scoreSort, null, "all");
    }

    public List<CvApply> getCvApplicationsByJobId(String jobId,
            String scoreSort, String keyword, String viewStatus) {
        List<CvApply> applications = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT cv_id,
                       job_id,
                       candidate_id,
                       full_name,
                       expected_job_title,
                       career_objective,
                       avatar_url,
                       score,
                       is_reading,
                       apply_type,
                       status,
                       attachment_url,
                       apply_at
                FROM tb_cv_apply
                WHERE job_id = ?
                """);

        boolean hasKeyword = keyword != null && !keyword.isBlank();
        if (hasKeyword) {
            sql.append(" AND LOWER(full_name) LIKE LOWER(?)");
        }
        if ("read".equals(viewStatus)) {
            sql.append(" AND is_reading = 1");
        } else if ("unread".equals(viewStatus)) {
            sql.append(" AND (is_reading = 0 OR is_reading IS NULL)");
        }
        sql.append('\n').append(resolveApplicationOrderBy(scoreSort));

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            ps.setString(1, jobId);
            if (hasKeyword) {
                ps.setString(2, "%" + keyword.trim() + "%");
            }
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
                SELECT cva.cv_id,
                       cva.job_id,
                       cva.candidate_id,
                       cva.full_name,
                       cva.expected_job_title,
                       cva.avatar_url,
                       cva.gender,
                       cva.phone_number,
                       cva.email,
                       cva.website,
                       cva.address,
                       cva.career_objective,
                       cva.hobby,
                       cva.score,
                       cva.is_reading,
                       cva.apply_type,
                       cva.status,
                       COALESCE(cva.cv_status_snapshot, fallback_cv.status) AS cv_status_snapshot,
                       cva.attachment_url,
                       cva.apply_at,
                       cva.date_of_birth
                FROM tb_cv_apply cva
                OUTER APPLY (
                    SELECT TOP 1 cv.status
                    FROM tb_cv cv
                    WHERE cv.candidate_id = cva.candidate_id
                      AND (
                          cv.cv_id = cva.cv_id
                          OR (
                              ISNULL(cv.full_name, '') = ISNULL(cva.full_name, '')
                              AND ISNULL(cv.expected_job_title, '') = ISNULL(cva.expected_job_title, '')
                              AND ISNULL(cv.email, '') = ISNULL(cva.email, '')
                              AND ISNULL(cv.phone_number, '') = ISNULL(cva.phone_number, '')
                          )
                      )
                    ORDER BY CASE WHEN cv.cv_id = cva.cv_id THEN 0 ELSE 1 END,
                             cv.updated_at DESC
                ) fallback_cv
                WHERE cva.cv_id = ?
                """;

        try {
            ensureCvStatusSnapshotColumn();
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, cvApplyId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapDetail(rs) : null;
                }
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
        return updateScore(connection, cvApplyId, score);
    }

    public boolean updateScore(Connection targetConnection,
            String cvApplyId, double score) {
        String sql = """
                UPDATE tb_cv_apply
                SET score = ?
                WHERE cv_id = ?
                """;

        try (PreparedStatement ps = targetConnection.prepareStatement(sql)) {
            ps.setDouble(1, score);
            ps.setString(2, cvApplyId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể cập nhật điểm phù hợp của CV ứng tuyển.", e);
        }
    }

    /**
     * Updates an AI Matching score only while the application is still
     * pending. Intended for use inside the same transaction that persists the
     * matching result so a concurrent approve/reject rolls the whole write
     * back.
     */
    public boolean updateScoreIfPending(Connection targetConnection,
            String cvApplyId, double score) {
        String sql = """
                UPDATE tb_cv_apply
                SET score = ?
                WHERE cv_id = ?
                  AND status = ?
                """;

        try (PreparedStatement ps = targetConnection.prepareStatement(sql)) {
            ps.setDouble(1, score);
            ps.setString(2, cvApplyId);
            ps.setString(3, ApplyStatus.PENDING.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể cập nhật điểm phù hợp của CV đang chờ duyệt.", e);
        }
    }

    private CvApply mapListItem(ResultSet rs) throws SQLException {
        CvApply application = new CvApply();
        application.setCvId(rs.getString("cv_id"));
        application.setJobId(rs.getString("job_id"));
        application.setCandidateId(rs.getString("candidate_id"));
        application.setFullName(rs.getString("full_name"));
        application.setExpectedJobTitle(rs.getString("expected_job_title"));
        application.setCareerObjective(rs.getString("career_objective"));
        application.setAvatarUrl(rs.getString("avatar_url"));

        float score = rs.getFloat("score");
        application.setScore(rs.wasNull() ? null : score);

        boolean reading = rs.getBoolean("is_reading");
        application.setIsReading(rs.wasNull() ? null : reading);
        application.setApplyType(parseApplyType(rs.getString("apply_type")));
        application.setStatus(parseApplyStatus(rs.getString("status")));
        application.setAttachmentUrl(rs.getString("attachment_url"));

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
        application.setCvStatusSnapshot(parseCvStatus(rs.getString("cv_status_snapshot")));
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

    private CvStatus parseCvStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return null;
        }

        String normalized = Normalizer.normalize(rawStatus.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace("-", "_")
                .replace(" ", "_");
        if ("public".equals(normalized)
                || "cong_khai".equals(normalized)
                || "congkhai".equals(normalized)) {
            return CvStatus.PUBLIC;
        }
        if ("private".equals(normalized)
                || "rieng_tu".equals(normalized)
                || "riengtu".equals(normalized)) {
            return CvStatus.PRIVATE;
        }
        return null;
    }

    private String getCvStatusValue(CvStatus cvStatus) {
        return cvStatus == null ? CvStatus.PRIVATE.name() : cvStatus.name();
    }

    private void ensureCvStatusSnapshotColumn() throws SQLException {
        if (cvStatusSnapshotColumnChecked) {
            return;
        }

        synchronized (CvApplyDAO.class) {
            if (cvStatusSnapshotColumnChecked) {
                return;
            }

            String sql = """
                    IF COL_LENGTH('tb_cv_apply', 'cv_status_snapshot') IS NULL
                    BEGIN
                        ALTER TABLE tb_cv_apply
                        ADD cv_status_snapshot NVARCHAR(20) NULL
                    END
                    """;
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.execute();
            }
            cvStatusSnapshotColumnChecked = true;
        }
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
          AND status = ?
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

        st.setString(
                4,
                ApplyStatus.PENDING.getValue());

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
