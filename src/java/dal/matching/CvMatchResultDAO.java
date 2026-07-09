package dal.matching;

import dal.DAO;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import model.CvMatchResult;

public class CvMatchResultDAO extends DAO {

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
                       matched_skills,
                       missing_skills,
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
                       matched_skills,
                       missing_skills,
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

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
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
        String sql = """
                INSERT INTO tb_cv_match_results
                    (match_result_id, cv_apply_id, job_id, total_score,
                     skill_score, experience_score, project_score,
                     education_score, language_score, matched_skills,
                     missing_skills, strengths, weaknesses, ai_summary,
                     recommendation, status, error_message, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                        GETDATE(), GETDATE())
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            setParameters(ps, result, true);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể lưu kết quả AI CV Matching.", e);
        }
    }

    public boolean update(CvMatchResult result) {
        String sql = """
                UPDATE tb_cv_match_results
                SET job_id = ?,
                    total_score = ?,
                    skill_score = ?,
                    experience_score = ?,
                    project_score = ?,
                    education_score = ?,
                    language_score = ?,
                    matched_skills = ?,
                    missing_skills = ?,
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

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            setParameters(ps, result, false);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể cập nhật kết quả AI CV Matching.", e);
        }
    }

    public boolean saveOrUpdate(CvMatchResult result) {
        CvMatchResult existing = getByCvApplyIdAndJobId(
                result.getCvApplyId(), result.getJobId());
        if (existing == null) {
            return insert(result);
        }
        result.setMatchResultId(existing.getMatchResultId());
        return update(result);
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
        ps.setString(index++, result.getMatchedSkills());
        ps.setString(index++, result.getMissingSkills());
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
        result.setMatchedSkills(rs.getString("matched_skills"));
        result.setMissingSkills(rs.getString("missing_skills"));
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

    private Double getNullableDouble(ResultSet rs, String column)
            throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }
}
