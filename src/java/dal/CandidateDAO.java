package dal;

import enums.Role;
import enums.UserStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import model.Candidate;
import model.User;

public class CandidateDAO extends DBContext {

    // GET USER PROFILE BY ID
    public User getUserById(String userId) {

        String sql = """
                     SELECT *
                     FROM tb_users
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return mapUser(rs);
            }

        } catch (SQLException | IllegalArgumentException e) {

            e.printStackTrace();
        }

        return null;
    }

    // GET CANDIDATE BY USER ID
    public Candidate getCandidateByUserId(String userId) {

        String sql = """
                     SELECT *
                     FROM tb_candidates
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return mapCandidate(rs);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }

    private Candidate mapCandidate(ResultSet rs) throws SQLException {

        Candidate candidate = new Candidate();

        candidate.setCandidateId(rs.getString("candidate_id"));
        candidate.setUserId(rs.getString("user_id"));
        candidate.setJobTitle(rs.getString("job_title"));
        candidate.setAboutMe(rs.getString("about_me"));
        candidate.setLinkedinUrl(rs.getString("linkedin_url"));
        candidate.setGithubUrl(rs.getString("github_url"));
        candidate.setPortfolioUrl(rs.getString("portfolio_url"));

        float yearsOfExperience = rs.getFloat("years_of_experience");
        if (!rs.wasNull()) {
            candidate.setYearsOfExperience(yearsOfExperience);
        }

        candidate.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        candidate.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));

        return candidate;
    }

    private User mapUser(ResultSet rs) throws SQLException {

        User user = new User();

        user.setUserId(rs.getString("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setAvatarUrl(rs.getString("avatar_url"));
        user.setPassword(rs.getString("password"));

        String status = rs.getString("status");
        if (status != null) {
            user.setStatus(UserStatus.valueOf(status.toUpperCase()));
        }

        String role = rs.getString("role");
        if (role != null) {
            user.setRole(Role.valueOf(role.toUpperCase()));
        }

        user.setEmailVerifiedAt(rs.getString("email_verified_at"));
        user.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        user.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        user.setLastLoginAt(toLocalDateTime(rs.getTimestamp("last_login_at")));

        return user;
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {

        if (timestamp == null) {
            return null;
        }

        return timestamp.toLocalDateTime();
    }
}
