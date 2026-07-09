package dal.matching;

import dal.DBContext;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.JobMatchResult;

public class CandidateJobRecommendDAO extends DBContext {

    public List<JobMatchResult> getRecommendedJobsByCv(String cvId, int limit) {
        List<JobMatchResult> list = new ArrayList<>();

        String sql = """
            SELECT TOP (?)
                j.job_id,
                c.company_name,
                j.location,
                j.salary,
                j.experience,
                j.level,

                COUNT(DISTINCT js.skill_id) AS total_job_skills,

                COUNT(DISTINCT CASE
                    WHEN cvs.skill_id IS NOT NULL THEN js.skill_id
                END) AS matched_skill_count,

                CAST(
                    COUNT(DISTINCT CASE
                        WHEN cvs.skill_id IS NOT NULL THEN js.skill_id
                    END) * 100.0
                    / NULLIF(COUNT(DISTINCT js.skill_id), 0)
                    AS DECIMAL(5,2)
                ) AS match_score

            FROM tb_jobs j
            JOIN tb_companies c
                ON j.company_id = c.company_id

            JOIN tb_job_skill js
                ON j.job_id = js.job_id

            LEFT JOIN tb_cv_skill cvs
                ON cvs.cv_id = ?
                AND cvs.skill_id = js.skill_id

            WHERE
                j.status IN ('ACTIVE', 'APPROVE', 'APPROVED', 'OPEN')

            GROUP BY
                j.job_id,
                c.company_name,
                j.location,
                j.salary,
                j.experience,
                j.level

            ORDER BY match_score DESC
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setString(2, cvId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JobMatchResult item = new JobMatchResult();

                    item.setJobId(rs.getString("job_id"));
                    item.setCompanyName(rs.getString("company_name"));
                    item.setLocation(rs.getString("location"));
                    item.setSalary(rs.getString("salary"));
                    item.setExperience(rs.getString("experience"));
                    item.setLevel(rs.getString("level"));

                    item.setTotalJobSkills(rs.getInt("total_job_skills"));
                    item.setMatchedSkillCount(rs.getInt("matched_skill_count"));
                    item.setMatchScore(rs.getDouble("match_score"));

                    String jobId = rs.getString("job_id");

                    item.setMatchedSkills(getMatchedSkills(cvId, jobId));
                    item.setMissingSkills(getMissingSkills(cvId, jobId));

                    list.add(item);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean isCvOwnedByCandidate(String cvId, String candidateId) {
        String sql = """
        SELECT COUNT(*) AS total
        FROM tb_cv
        WHERE cv_id = ?
          AND candidate_id = ?
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvId);
            ps.setString(2, candidateId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<String> getMatchedSkills(String cvId, String jobId) {
        List<String> skills = new ArrayList<>();

        String sql = """
        SELECT DISTINCT s.name
        FROM tb_job_skill js
        JOIN tb_skills s 
            ON js.skill_id = s.skill_id
        JOIN tb_cv_skill cvs
            ON cvs.skill_id = js.skill_id
        WHERE js.job_id = ?
          AND cvs.cv_id = ?
        ORDER BY s.name
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            ps.setString(2, cvId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(rs.getString("name"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return skills;
    }

    public List<String> getMissingSkills(String cvId, String jobId) {
        List<String> skills = new ArrayList<>();

        String sql = """
        SELECT DISTINCT s.name
        FROM tb_job_skill js
        JOIN tb_skills s 
            ON js.skill_id = s.skill_id
        WHERE js.job_id = ?
          AND js.skill_id NOT IN (
              SELECT skill_id
              FROM tb_cv_skill
              WHERE cv_id = ?
          )
        ORDER BY s.name
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            ps.setString(2, cvId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(rs.getString("name"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return skills;
    }

}
