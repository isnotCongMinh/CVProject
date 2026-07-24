package dal.matching;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import dal.DAO;
import dal.cvapply.CvApplyDAO;
import enums.MatchingCriterion;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.CvMatchResult;
import model.CriterionScore;
import model.RelatedSkillMatch;

public class CvMatchResultDAO extends DAO {

    public static final String COMPLETED_STATUS = "SUCCESS";
    private static final Gson GSON = new Gson();
    private static final Type RELATED_SKILL_LIST_TYPE
            = new TypeToken<List<RelatedSkillMatch>>() { }.getType();

    public CvMatchResultDAO() {
        super();
    }

    public CvMatchResultDAO(Connection connection) {
        super(connection);
    }

    public CvMatchResult getByCvApplyId(String cvApplyId) {
        String sql = """
                SELECT match_result_id,
                       cv_apply_id,
                       job_id,
                       total_score,
                       skill_score,
                       experience_score,
                       project_score,
                       education_score,
                       language_score,
                       technical_weight,
                       experience_weight,
                       project_weight,
                       education_weight,
                       language_weight,
                       is_technical_important,
                       is_experience_important,
                       is_project_important,
                       is_education_important,
                       is_language_important,
                       matched_skills,
                       missing_skills,
                       related_skills,
                       strengths,
                       weaknesses,
                       ai_summary,
                       recommendation,
                       status,
                       error_message,
                       created_at,
                       updated_at
                FROM tb_cv_match_results
                WHERE cv_apply_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResult(rs) : null;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải kết quả AI CV Matching.", e);
        }
    }

    public CvMatchResult getByCvApplyIdAndJobId(String cvApplyId,
            String jobId) {
        return getByCvApplyIdAndJobId(connection, cvApplyId, jobId);
    }

    public boolean hasCompletedResult(String cvApplyId, String jobId) {
        String sql = """
                SELECT CASE WHEN EXISTS (
                    SELECT 1
                    FROM tb_cv_match_results
                    WHERE cv_apply_id = ?
                      AND job_id = ?
                      AND UPPER(LTRIM(RTRIM(status))) = ?
                ) THEN 1 ELSE 0 END
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            ps.setString(2, jobId);
            ps.setString(3, COMPLETED_STATUS);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể kiểm tra kết quả AI CV Matching.", e);
        }
    }

    public static boolean isCompletedStatus(String resultStatus) {
        return resultStatus != null
                && COMPLETED_STATUS.equalsIgnoreCase(resultStatus.trim());
    }

    private boolean hasCompletedResultForUpdate(Connection targetConnection,
            String cvApplyId, String jobId) {
        String sql = """
                SELECT status
                FROM tb_cv_match_results WITH (UPDLOCK, HOLDLOCK)
                WHERE cv_apply_id = ?
                  AND job_id = ?
                """;
        try (PreparedStatement ps = targetConnection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            ps.setString(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String resultStatus = rs.getString("status");
                    if (isCompletedStatus(resultStatus)) {
                        return true;
                    }
                }
                return false;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể khóa kết quả AI CV Matching để lưu.", e);
        }
    }

    private CvMatchResult getByCvApplyIdAndJobId(Connection targetConnection,
            String cvApplyId, String jobId) {
        String sql = """
                SELECT match_result_id,
                       cv_apply_id,
                       job_id,
                       total_score,
                       skill_score,
                       experience_score,
                       project_score,
                       education_score,
                       language_score,
                       technical_weight,
                       experience_weight,
                       project_weight,
                       education_weight,
                       language_weight,
                       is_technical_important,
                       is_experience_important,
                       is_project_important,
                       is_education_important,
                       is_language_important,
                       matched_skills,
                       missing_skills,
                       related_skills,
                       strengths,
                       weaknesses,
                       ai_summary,
                       recommendation,
                       status,
                       error_message,
                       created_at,
                       updated_at
                FROM tb_cv_match_results
                WHERE cv_apply_id = ?
                  AND job_id = ?
                """;

        try (PreparedStatement ps = targetConnection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            ps.setString(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResult(rs) : null;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "KhÃ´ng thá»ƒ táº£i káº¿t quáº£ AI CV Matching.", e);
        }
    }

    public boolean insert(CvMatchResult result) {
        return insert(connection, result);
    }

    private boolean insert(Connection targetConnection, CvMatchResult result) {
        String sql = """
                INSERT INTO tb_cv_match_results
                    (match_result_id, cv_apply_id, job_id, total_score,
                     skill_score, experience_score, project_score,
                     education_score, language_score, technical_weight,
                     experience_weight, project_weight, education_weight,
                     language_weight, is_technical_important,
                     is_experience_important, is_project_important,
                     is_education_important, is_language_important, matched_skills,
                     missing_skills, related_skills, strengths, weaknesses, ai_summary,
                     recommendation, status, error_message, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                        ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                        GETDATE(), GETDATE())
                """;

        try (PreparedStatement ps = targetConnection.prepareStatement(sql)) {
            setParameters(ps, result, true);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể lưu kết quả AI CV Matching.", e);
        }
    }

    public boolean update(CvMatchResult result) {
        return update(connection, result);
    }

    private boolean update(Connection targetConnection, CvMatchResult result) {
        String sql = """
                UPDATE tb_cv_match_results
                SET job_id = ?,
                    total_score = ?,
                    skill_score = ?,
                    experience_score = ?,
                    project_score = ?,
                    education_score = ?,
                    language_score = ?,
                    technical_weight = ?,
                    experience_weight = ?,
                    project_weight = ?,
                    education_weight = ?,
                    language_weight = ?,
                    is_technical_important = ?,
                    is_experience_important = ?,
                    is_project_important = ?,
                    is_education_important = ?,
                    is_language_important = ?,
                    matched_skills = ?,
                    missing_skills = ?,
                    related_skills = ?,
                    strengths = ?,
                    weaknesses = ?,
                    ai_summary = ?,
                    recommendation = ?,
                    status = ?,
                    error_message = ?,
                    updated_at = GETDATE()
                WHERE cv_apply_id = ?
                  AND job_id = ?
                """;

        try (PreparedStatement ps = targetConnection.prepareStatement(sql)) {
            setParameters(ps, result, false);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể cập nhật kết quả AI CV Matching.", e);
        }
    }

    public boolean saveOrUpdate(CvMatchResult result) {
        return saveOrUpdate(connection, result);
    }

    private boolean saveOrUpdate(Connection targetConnection,
            CvMatchResult result) {
        CvMatchResult existing = getByCvApplyIdAndJobId(targetConnection,
                result.getCvApplyId(), result.getJobId());
        if (existing == null) {
            return insert(targetConnection, result);
        }
        result.setMatchResultId(existing.getMatchResultId());
        return update(targetConnection, result);
    }

    public boolean saveOrUpdateAndUpdateApplicationScore(
            CvApplyDAO cvApplyDAO, CvMatchResult result) {
        if (connection == null) {
            throw new IllegalStateException(
                    "Không có kết nối để lưu kết quả AI CV Matching.");
        }
        if (cvApplyDAO == null || result == null
                || result.getCvApplyId() == null
                || result.getCvApplyId().isBlank()
                || result.getTotalScore() == null) {
            throw new IllegalArgumentException(
                    "Kết quả AI CV Matching không hợp lệ.");
        }

        final boolean originalAutoCommit;
        try {
            originalAutoCommit = connection.getAutoCommit();
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể bắt đầu transaction lưu kết quả AI CV Matching.", e);
        }

        RuntimeException failure = null;
        try {
            connection.setAutoCommit(false);
            if (hasCompletedResultForUpdate(connection,
                    result.getCvApplyId(), result.getJobId())) {
                connection.rollback();
                return false;
            }
            if (!saveOrUpdate(connection, result)) {
                throw new IllegalStateException(
                        "Không thể lưu kết quả AI CV Matching.");
            }
            if (!cvApplyDAO.updateScoreIfPending(connection,
                    result.getCvApplyId(),
                    result.getTotalScore())) {
                connection.rollback();
                return false;
            }
            connection.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackException) {
                e.addSuppressed(rollbackException);
            }
            status = e.getMessage();
            failure = e instanceof RuntimeException
                    ? (RuntimeException) e
                    : new IllegalArgumentException(
                            "Không thể lưu đồng bộ kết quả AI CV Matching.", e);
            throw failure;
        } finally {
            try {
                connection.setAutoCommit(originalAutoCommit);
            } catch (SQLException restoreException) {
                if (failure != null) {
                    failure.addSuppressed(restoreException);
                } else {
                    throw new IllegalStateException(
                            "Không thể khôi phục trạng thái kết nối AI CV Matching.",
                            restoreException);
                }
            }
        }
    }

    private void setParameters(PreparedStatement ps, CvMatchResult result,
            boolean inserting) throws SQLException {
        int index = 1;
        if (inserting) {
            ps.setString(index++, result.getMatchResultId());
            ps.setString(index++, result.getCvApplyId());
        }
        ps.setString(index++, result.getJobId());
        setNullableDouble(ps, index++, result.getTotalScore());
        setNullableDouble(ps, index++, result.getSkillScore());
        setNullableDouble(ps, index++, result.getExperienceScore());
        setNullableDouble(ps, index++, result.getProjectScore());
        setNullableDouble(ps, index++, result.getEducationScore());
        setNullableDouble(ps, index++, result.getLanguageScore());
        ps.setDouble(index++, result.getTechnicalWeight());
        ps.setDouble(index++, result.getExperienceWeight());
        ps.setDouble(index++, result.getProjectWeight());
        ps.setDouble(index++, result.getEducationWeight());
        ps.setDouble(index++, result.getLanguageWeight());
        ps.setBoolean(index++, result.isTechnicalImportant());
        ps.setBoolean(index++, result.isExperienceImportant());
        ps.setBoolean(index++, result.isProjectImportant());
        ps.setBoolean(index++, result.isEducationImportant());
        ps.setBoolean(index++, result.isLanguageImportant());
        ps.setString(index++, result.getMatchedSkills());
        ps.setString(index++, result.getMissingSkills());
        ps.setString(index++, serializeRelatedSkills(result.getRelatedSkills()));
        ps.setString(index++, result.getStrengths());
        ps.setString(index++, result.getWeaknesses());
        ps.setString(index++, result.getAiSummary());
        ps.setString(index++, result.getRecommendation());
        ps.setString(index++, result.getStatus());
        ps.setString(index++, result.getErrorMessage());
        if (!inserting) {
            ps.setString(index++, result.getCvApplyId());
            ps.setString(index, result.getJobId());
        }
    }

    private void setNullableDouble(PreparedStatement ps, int index,
            Double value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DOUBLE);
        } else {
            ps.setDouble(index, value);
        }
    }

    private CvMatchResult mapResult(ResultSet rs) throws SQLException {
        CvMatchResult result = new CvMatchResult();
        result.setMatchResultId(rs.getString("match_result_id"));
        result.setCvApplyId(rs.getString("cv_apply_id"));
        result.setJobId(rs.getString("job_id"));
        result.setTotalScore(getNullableDouble(rs, "total_score"));
        result.setSkillScore(getNullableDouble(rs, "skill_score"));
        result.setExperienceScore(getNullableDouble(rs, "experience_score"));
        result.setProjectScore(getNullableDouble(rs, "project_score"));
        result.setEducationScore(getNullableDouble(rs, "education_score"));
        result.setLanguageScore(getNullableDouble(rs, "language_score"));
        restoreCriterionScores(result, rs);
        result.setMatchedSkills(rs.getString("matched_skills"));
        result.setMissingSkills(rs.getString("missing_skills"));
        result.setRelatedSkills(deserializeRelatedSkills(
                rs.getString("related_skills")));
        result.setStrengths(rs.getString("strengths"));
        result.setWeaknesses(rs.getString("weaknesses"));
        result.setAiSummary(rs.getString("ai_summary"));
        result.setRecommendation(rs.getString("recommendation"));
        result.setStatus(rs.getString("status"));
        result.setErrorMessage(rs.getString("error_message"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            result.setCreatedAt(createdAt.toLocalDateTime());
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            result.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return result;
    }

    private void restoreCriterionScores(CvMatchResult result, ResultSet rs)
            throws SQLException {
        result.setCriterionScore(CriterionScore.restore(
                MatchingCriterion.TECHNICAL, result.getSkillScore(),
                getNullableDouble(rs, "technical_weight"),
                rs.getBoolean("is_technical_important")));
        result.setCriterionScore(CriterionScore.restore(
                MatchingCriterion.EXPERIENCE, result.getExperienceScore(),
                getNullableDouble(rs, "experience_weight"),
                rs.getBoolean("is_experience_important")));
        result.setCriterionScore(CriterionScore.restore(
                MatchingCriterion.PROJECT, result.getProjectScore(),
                getNullableDouble(rs, "project_weight"),
                rs.getBoolean("is_project_important")));
        result.setCriterionScore(CriterionScore.restore(
                MatchingCriterion.EDUCATION, result.getEducationScore(),
                getNullableDouble(rs, "education_weight"),
                rs.getBoolean("is_education_important")));
        result.setCriterionScore(CriterionScore.restore(
                MatchingCriterion.LANGUAGE, result.getLanguageScore(),
                getNullableDouble(rs, "language_weight"),
                rs.getBoolean("is_language_important")));
    }

    private String serializeRelatedSkills(List<RelatedSkillMatch> values) {
        if (values == null || values.isEmpty()) {
            return "[]";
        }
        return GSON.toJson(values, RELATED_SKILL_LIST_TYPE);
    }

    private List<RelatedSkillMatch> deserializeRelatedSkills(String json)
            throws SQLException {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            List<RelatedSkillMatch> values = GSON.fromJson(
                    json, RELATED_SKILL_LIST_TYPE);
            if (values == null) {
                return new ArrayList<>();
            }
            for (RelatedSkillMatch value : values) {
                if (value != null) {
                    value.setRelationLevel(value.getRelationLevel());
                }
            }
            return values;
        } catch (JsonSyntaxException ex) {
            throw new SQLException("Invalid related_skills JSON.", ex);
        }
    }

    private Double getNullableDouble(ResultSet rs, String column)
            throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }
}
