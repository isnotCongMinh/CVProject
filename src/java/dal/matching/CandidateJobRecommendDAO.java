package dal.matching;

import dal.DBContext;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.JobMatchResult;

public class CandidateJobRecommendDAO extends DBContext {

    /**
     * Loads every job eligible for recommendation. Scoring and limiting are
     * intentionally left to the shared Java matching engine so SQL cannot
     * alter the final score or paginate before the global ranking is known.
     */
    public List<JobMatchResult> getRecommendableJobs() {
        List<JobMatchResult> list = new ArrayList<>();

        String sql = """
            SELECT
                j.job_id,
                j.title,
                c.company_name,
                j.location,
                j.salary,
                j.experience,
                j.level
            FROM tb_jobs j
            JOIN tb_companies c
                ON j.company_id = c.company_id
            WHERE
                j.status IN ('ACTIVE', 'APPROVE', 'APPROVED', 'OPEN')
            ORDER BY j.job_id ASC
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JobMatchResult item = new JobMatchResult();

                    item.setJobId(rs.getString("job_id"));
                    item.setTitle(rs.getString("title"));
                    item.setCompanyName(rs.getString("company_name"));
                    item.setLocation(rs.getString("location"));
                    item.setSalary(rs.getString("salary"));
                    item.setExperience(rs.getString("experience"));
                    item.setLevel(rs.getString("level"));
                    list.add(item);
                }
            }
        } catch (SQLException e) {
            throw new IllegalArgumentException(
                    "Không thể tải danh sách việc làm để gợi ý.", e);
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

}
