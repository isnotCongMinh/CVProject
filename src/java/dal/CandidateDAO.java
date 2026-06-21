package dal;

import enums.Role;
import enums.UserStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.UUID;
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

    public Candidate getCandidateById(String candidateId) {
        String sql = """
                     SELECT *
                     FROM tb_candidates
                     WHERE candidate_id = ?
                     """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCandidate(rs) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // CREATE OR UPDATE CANDIDATE PROFILE BY USER ID
    public boolean saveCandidateProfile(String userId, String jobTitle, Float yearsOfExperience,
            String aboutMe, String linkedinUrl, String githubUrl, String portfolioUrl) {

        if (getCandidateByUserId(userId) == null) {
            return insertCandidateProfile(userId, jobTitle, yearsOfExperience, aboutMe,
                    linkedinUrl, githubUrl, portfolioUrl);
        }

        return updateCandidateProfile(userId, jobTitle, yearsOfExperience, aboutMe,
                linkedinUrl, githubUrl, portfolioUrl);
    }

    private boolean insertCandidateProfile(String userId, String jobTitle, Float yearsOfExperience,
            String aboutMe, String linkedinUrl, String githubUrl, String portfolioUrl) {

        String sql = """
                     INSERT INTO tb_candidates
                     (
                         candidate_id,
                         user_id,
                         job_title,
                         years_of_experience,
                         about_me,
                         linkedin_url,
                         github_url,
                         portfolio_url,
                         created_at,
                         updated_at
                     )
                     VALUES
                     (
                         ?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?
                     )
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());

            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, userId);
            ps.setString(3, jobTitle);
            setNullableFloat(ps, 4, yearsOfExperience);
            ps.setString(5, aboutMe);
            ps.setString(6, linkedinUrl);
            ps.setString(7, githubUrl);
            ps.setString(8, portfolioUrl);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    private boolean updateCandidateProfile(String userId, String jobTitle, Float yearsOfExperience,
            String aboutMe, String linkedinUrl, String githubUrl, String portfolioUrl) {

        String sql = """
                     UPDATE tb_candidates
                     SET job_title = ?,
                         years_of_experience = ?,
                         about_me = ?,
                         linkedin_url = ?,
                         github_url = ?,
                         portfolio_url = ?,
                         updated_at = ?
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, jobTitle);
            setNullableFloat(ps, 2, yearsOfExperience);
            ps.setString(3, aboutMe);
            ps.setString(4, linkedinUrl);
            ps.setString(5, githubUrl);
            ps.setString(6, portfolioUrl);
            ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(8, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    private void setNullableFloat(PreparedStatement ps, int index, Float value) throws SQLException {

        if (value == null) {
            ps.setNull(index, Types.FLOAT);
        } else {
            ps.setFloat(index, value);
        }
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
        user.setAddress(rs.getString("address"));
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

    public boolean createCandidate(String userId, String aboutMe) {

        String sql = """
        INSERT INTO tb_candidates
        (
            candidate_id,
            user_id,
            created_at,
            updated_at,
            about_me
        )
        VALUES
        (
            ?, ?, ?, ?, ?
        )
        """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            Timestamp now = Timestamp.valueOf(LocalDateTime.now());

            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, userId);
            ps.setTimestamp(3, now);
            ps.setTimestamp(4, now);
            ps.setString(5, aboutMe);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }
}
