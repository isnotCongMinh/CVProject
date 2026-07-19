/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal.matching;
import dal.DBContext;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;
public class CandidateAiUsageDAO extends DBContext{
    
    public int countTodayUsage(String candidateId, String packageId) {
        String sql;

        if (packageId == null) {
            sql = """
                SELECT COUNT(*) AS used_count
                FROM tb_candidate_ai_usage
                WHERE candidate_id = ?
                  AND usage_type = 'JOB_RECOMMENDATION'
                  AND package_id IS NULL
                  AND CAST(used_at AS DATE) = CAST(GETDATE() AS DATE)
            """;
        } else {
            sql = """
                SELECT COUNT(*) AS used_count
                FROM tb_candidate_ai_usage
                WHERE candidate_id = ?
                  AND usage_type = 'JOB_RECOMMENDATION'
                  AND package_id = ?
                  AND CAST(used_at AS DATE) = CAST(GETDATE() AS DATE)
            """;
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, candidateId);

            if (packageId != null) {
                ps.setString(2, packageId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("used_count");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public void insertUsage(String candidateId, String cvId, String packageId) {
        String sql = """
            INSERT INTO tb_candidate_ai_usage (
                usage_id,
                candidate_id,
                cv_id,
                package_id,
                usage_type,
                used_at
            )
            VALUES (?, ?, ?, ?, 'JOB_RECOMMENDATION', GETDATE())
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, candidateId);
            ps.setString(3, cvId);

            if (packageId == null) {
                ps.setNull(4, java.sql.Types.NVARCHAR);
            } else {
                ps.setString(4, packageId);
            }

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void deleteCandidateAIUsageByCvId(String id) {
        try {
            String sql = """
                    delete from tb_candidate_ai_usage where cv_id = ?
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, id);
            ps.execute();
            ps.close();

        } catch (Exception e) {
            System.err.println("Error at: " + e.getMessage());
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    }
}
