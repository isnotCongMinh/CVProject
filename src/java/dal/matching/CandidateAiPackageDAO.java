
package dal.matching;

import dal.DBContext;
import model.AiRecommendConfig;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CandidateAiPackageDAO extends DBContext{

    public AiRecommendConfig getActiveJobRecommendationPackage(String candidateId) {

        String sql = """
            SELECT TOP 1
                cp.package_id,
                cp.name AS candidate_package_name,
                cp.buy_at,
                cp.expired_at,

                p.name AS package_name,
                p.daily_usage_limit,
                p.recommend_limit,
                p.has_ai_summary
            FROM tb_candidate_package cp
            JOIN tb_ai_packages p
                ON cp.package_id = p.package_id
            WHERE cp.candidate_id = ?
              AND cp.status = 'ACTIVE'
              AND cp.expired_at >= GETDATE()
              AND p.features = 'candidate'
              AND p.package_group IN ('JOB_RECOMMENDATION', 'JD_MATCHING')
              AND p.status = 'ACTIVE'
            ORDER BY cp.expired_at DESC
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, candidateId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    AiRecommendConfig config = new AiRecommendConfig();

                    config.setPackageId(rs.getString("package_id"));

                    String packageName = rs.getString("package_name");
                    if (packageName == null || packageName.trim().isEmpty()) {
                        packageName = rs.getString("candidate_package_name");
                    }

                    config.setPackageName(packageName);
                    config.setDailyUsageLimit(rs.getInt("daily_usage_limit"));
                    config.setRecommendLimit(rs.getInt("recommend_limit"));
                    config.setHasAiSummary(rs.getBoolean("has_ai_summary"));

                    return config;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public AiRecommendConfig getFreeConfig() {
        return new AiRecommendConfig(
                null,
                "FREE",
                1,
                3,
                false
        );
    }
}
