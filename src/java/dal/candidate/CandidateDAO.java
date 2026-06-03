
package dal.candidate;

import dal.DAO;
import java.sql.*;
import model.Candidate;

public class CandidateDAO extends DAO{

    public Candidate getCandidateDetailByUserId(String userId) {
    Candidate candidate = new Candidate();
    try{
        String sql = """
                    SELECT *
                    FROM tb_candidates c
                    WHERE c.[user_id] = ?
                    """;
        int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, userId);
            ResultSet rs = ps.executeQuery();
        
            if (rs.next()) {
                candidate.setAboutMe(rs.getString("about_me"));
                candidate.setCandidateId(rs.getString("candidate_id"));
                candidate.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                candidate.setGithubUrl(rs.getString("github_url"));
                candidate.setJobTitle(rs.getString("job_title"));
                candidate.setLinkedinUrl(rs.getString("linkedin_url"));
                candidate.setPortfolioUrl(rs.getString("portfolio_url"));
                candidate.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                candidate.setUserId(rs.getString("user_id"));
                candidate.setYearsOfExperience(rs.getFloat("years_of_experience"));
            }
            
            rs.close();
            ps.close();
        
    }catch(Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    return candidate;
    }
    
}

