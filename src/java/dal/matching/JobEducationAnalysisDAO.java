package dal.matching;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import dal.DAO;
import java.lang.reflect.Type;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import service.matching.education.JobEducationAnalysisStore;
import service.matching.semantic.SemanticMatchingBatchResponse.MajorRequirement;

/** SQL-backed, versioned cache of Gemini's JD major extraction. */
public class JobEducationAnalysisDAO extends DAO
        implements JobEducationAnalysisStore {

    private static final Gson GSON = new Gson();
    private static final Type STRING_LIST_TYPE
            = new TypeToken<List<String>>() { }.getType();

    @Override
    public MajorRequirement findValid(String jobId, String requirementsHash,
            String educationRequirement, String analysisVersion) {
        String sql = """
                SELECT major_requirement_found, required_majors,
                       allows_related_majors
                FROM tb_job_ai_education_analysis
                WHERE job_id = ?
                  AND candidate_requirements_hash = ?
                  AND education_requirement = ?
                  AND analysis_version = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, jobId);
            statement.setString(2, requirementsHash);
            statement.setString(3, educationRequirement);
            statement.setString(4, analysisVersion);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                List<String> majors = parseMajors(
                        result.getString("required_majors"));
                boolean found = result.getBoolean("major_requirement_found");
                boolean allowsRelated = result.getBoolean(
                        "allows_related_majors");
                if (!isValid(found, majors, allowsRelated)) {
                    return null;
                }
                return new MajorRequirement(found, majors, allowsRelated);
            }
        } catch (SQLException exception) {
            status = exception.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải kết quả phân tích học vấn của tin tuyển dụng.",
                    exception);
        }
    }

    @Override
    public void save(String jobId, String requirementsHash,
            String educationRequirement, String analysisVersion,
            MajorRequirement result) {
        if (result == null) {
            throw new IllegalArgumentException(
                    "Kết quả phân tích học vấn của tin tuyển dụng không hợp lệ.");
        }
        String sql = """
                MERGE tb_job_ai_education_analysis WITH (HOLDLOCK) AS target
                USING (SELECT ? AS job_id) AS source
                   ON target.job_id = source.job_id
                WHEN MATCHED THEN
                    UPDATE SET candidate_requirements_hash = ?,
                               education_requirement = ?,
                               analysis_version = ?,
                               major_requirement_found = ?,
                               required_majors = ?,
                               allows_related_majors = ?,
                               updated_at = GETDATE()
                WHEN NOT MATCHED THEN
                    INSERT (job_id, candidate_requirements_hash,
                            education_requirement, analysis_version,
                            major_requirement_found, required_majors,
                            allows_related_majors, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, GETDATE(), GETDATE());
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            String majorsJson = GSON.toJson(result.getRequiredMajors(),
                    STRING_LIST_TYPE);
            int index = 1;
            statement.setString(index++, jobId);
            statement.setString(index++, requirementsHash);
            statement.setString(index++, educationRequirement);
            statement.setString(index++, analysisVersion);
            statement.setBoolean(index++, result.isMajorRequirementFound());
            statement.setString(index++, majorsJson);
            statement.setBoolean(index++, result.isAllowsRelatedMajors());
            statement.setString(index++, jobId);
            statement.setString(index++, requirementsHash);
            statement.setString(index++, educationRequirement);
            statement.setString(index++, analysisVersion);
            statement.setBoolean(index++, result.isMajorRequirementFound());
            statement.setString(index++, majorsJson);
            statement.setBoolean(index,
                    result.isAllowsRelatedMajors());
            statement.executeUpdate();
        } catch (SQLException exception) {
            status = exception.getMessage();
            throw new IllegalArgumentException(
                    "Không thể lưu kết quả phân tích học vấn của tin tuyển dụng.",
                    exception);
        }
    }

    private List<String> parseMajors(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            List<String> values = GSON.fromJson(json, STRING_LIST_TYPE);
            return values == null ? new ArrayList<>() : values;
        } catch (JsonSyntaxException exception) {
            return null;
        }
    }

    private boolean isValid(boolean found, List<String> majors,
            boolean allowsRelated) {
        if (majors == null || found != !majors.isEmpty()
                || (!found && allowsRelated)) {
            return false;
        }
        for (String major : majors) {
            if (major == null || major.isBlank()) {
                return false;
            }
        }
        return true;
    }
}
