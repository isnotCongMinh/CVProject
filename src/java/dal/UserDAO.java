package dal;

import enums.Role;
import enums.UserStatus;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import model.User;
import utils.PasswordUtil;

public class UserDAO extends DBContext {

    // CHECK EMAIL EXIST
    public boolean isEmailExist(String email) {

        String sql = """
                     SELECT *
                     FROM tb_users
                     WHERE email = ?
                     """;
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isEmailUsedByOtherUser(String email, String userId) {

        String sql = """
                     SELECT 1
                     FROM tb_users
                     WHERE email = ?
                       AND user_id <> ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, userId);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean isUsernameUsedByOtherUser(String username, String userId) {

        String sql = """
                     SELECT 1
                     FROM tb_users
                     WHERE username = ?
                       AND user_id <> ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, userId);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // REGISTER USER
    public boolean register(String username, String fullName, String email, String password, String role, LocalDate dateOfBirth, String gender, String phoneNumber, String address, String aboutMe) {
        String userId = UUID.randomUUID().toString();
        String sql = """
                     INSERT INTO tb_users
                     (                                              
                        user_id,
                        username,
                        full_name,
                        email,                       
                        password,                        
                        role,
                        status,
                        created_at ,
                        date_of_birth,
                        gender,
                        phone_number,
                        address                     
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
                        ?,
                        ?,
                        ?
                     )
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);
            String status = "ACTIVE";
            if (role.equals("RECRUITER")) {
                status = "PENDING";
            }
            ps.setString(1, userId);
            ps.setString(2, username);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, PasswordUtil.hashPassword(password));
            ps.setString(6, role);
            ps.setString(7, status);
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            ps.setDate(9, Date.valueOf(dateOfBirth));
            ps.setString(10, gender);
            ps.setString(11, phoneNumber);
            ps.setString(12, address);
            int rows = ps.executeUpdate();
            if (rows > 0) {

                // Tạo profile rỗng cho Candidate
                if ("CANDIDATE".equals(role)) {

                    CandidateDAO candidateDAO = new CandidateDAO();

                    candidateDAO.createCandidate(userId, aboutMe);
                }

                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // GET USER BY ID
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

    // CHECK CURRENT PASSWORD
    public boolean isCurrentPasswordCorrect(String userId, String currentPassword) {

        String sql = """
                     SELECT password
                     FROM tb_users
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return PasswordUtil.matches(currentPassword, rs.getString("password"));
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    // UPDATE PASSWORD
    public boolean updatePassword(String userId, String newPassword) {

        String sql = """
                     UPDATE tb_users
                     SET password = ?,
                         updated_at = ?
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, PasswordUtil.hashPassword(newPassword));

            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));

            ps.setString(3, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    public boolean updatePasswordbyEmail(String email, String newPassword) {

        String sql = """
                     UPDATE tb_users
                     SET password = ?,
                         updated_at = ?
                     WHERE email = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, PasswordUtil.hashPassword(newPassword));

            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));

            ps.setString(3, email);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    // UPDATE CANDIDATE USER PROFILE
    public boolean updateCandidateUserProfile(String userId, String avatarUrl, String fullName,
            String phoneNumber, LocalDate dateOfBirth, String gender) {

        String sql = """
                     UPDATE tb_users
                     SET avatar_url = ?,
                         full_name = ?,
                         phone_number = ?,
                         date_of_birth = ?,
                         gender = ?,
                         updated_at = ?
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, avatarUrl);
            ps.setString(2, fullName);
            ps.setString(3, phoneNumber);

            if (dateOfBirth == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(dateOfBirth));
            }

            ps.setString(5, gender);
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(7, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    // UPDATE RECRUITER USER PROFILE
    public boolean updateRecruiterUserProfile(String userId, String avatarUrl, String fullName,
            String phoneNumber, LocalDate dateOfBirth, String gender) {

        String sql = """
                     UPDATE tb_users
                     SET avatar_url = ?,
                         full_name = ?,
                         phone_number = ?,
                         date_of_birth = ?,
                         gender = ?,
                         updated_at = GETDATE()
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, avatarUrl);
            ps.setString(2, fullName);
            ps.setString(3, phoneNumber);

            if (dateOfBirth == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(dateOfBirth));
            }

            ps.setString(5, gender);
            ps.setString(6, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    public boolean updateAdminProfile(String userId, String avatarUrl, String fullName,
            String username, String email, String phoneNumber) {

        String sql = """
                     UPDATE tb_users
                     SET avatar_url = ?,
                         full_name = ?,
                         username = ?,
                         email = ?,
                         phone_number = ?,
                         updated_at = ?
                     WHERE user_id = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, avatarUrl);
            ps.setString(2, fullName);
            ps.setString(3, username);
            ps.setString(4, email);
            ps.setString(5, phoneNumber);
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(7, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // LOGIN
    public User login(String email, String password) {

        String sql = """
                     SELECT *
                     FROM tb_users
                     WHERE email = ?
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                if (!PasswordUtil.matches(password, rs.getString("password"))) {
                    return null;
                }

                return mapUser(rs);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }

    public boolean updateUserStatus(
            String userId,
            UserStatus status) {

        String sql = """
                 UPDATE tb_users
                 SET status = ?
                 WHERE user_id = ?
                 """;

        try {

            PreparedStatement ps
                    = connection.prepareStatement(sql);

            ps.setString(1, status.name());

            ps.setString(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private User mapUser(ResultSet rs) throws SQLException {

        User user = new User();

        user.setUserId(rs.getString("user_id"));

        user.setFullName(rs.getString("full_name"));

        user.setUsername(rs.getString("username"));

        user.setEmail(rs.getString("email"));

        user.setPhoneNumber(rs.getString("phone_number"));

        user.setAvatarUrl(rs.getString("avatar_url"));

        Date dateOfBirth = rs.getDate("date_of_birth");
        if (dateOfBirth != null) {
            user.setDateOfBirth(dateOfBirth.toLocalDate());
        }

        user.setGender(rs.getString("gender"));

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

        user.setMembershipLevel(rs.getString("membership_level"));

        Timestamp expiredAt = rs.getTimestamp("membership_expired_at");
        if (expiredAt != null) {
            user.setMembershipExpiredAt(expiredAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("membership_updated_at");
        if (updatedAt != null) {
            user.setMembershipUpdatedAt(updatedAt.toLocalDateTime());
        }
        return user;
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {

        if (timestamp == null) {
            return null;
        }

        return timestamp.toLocalDateTime();
    }

    public void updateLastLogin(String userId) {

        String sql = """
                 UPDATE tb_users
                 SET last_login_at = ?
                 WHERE user_id = ?
                 """;

        try {

            PreparedStatement ps
                    = connection.prepareStatement(sql);

            ps.setTimestamp(
                    1,
                    Timestamp.valueOf(LocalDateTime.now())
            );

            ps.setString(2, userId);

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public User findUserByEmail(String email) {
        String sql = """                         
                         select * from tb_users
                         where email = ?
                         """;
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String registerRecruiter(
            String username,
            String fullName,
            String email,
            String password,
            String phoneNumber,
            String dob) {

        String userId = UUID.randomUUID().toString();

        String sql = """
        INSERT INTO tb_users
        (
            user_id,
            username,
            full_name,
            email,
            password,           
            phone_number,
            date_of_birth,
            role,
            status,
            created_at
        )
        VALUES
        (
            ?,?,?,?,?,?,?,?,?,?
        )
        """;

        try {

            PreparedStatement ps
                    = connection.prepareStatement(sql);

            ps.setString(1, userId);
            ps.setString(2, username);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, PasswordUtil.hashPassword(password));
            ps.setString(6, phoneNumber);
            ps.setString(7, dob);

            ps.setString(8, "RECRUITER");
            ps.setString(9, "PENDING");

            ps.setTimestamp(
                    10,
                    Timestamp.valueOf(LocalDateTime.now())
            );

            if (ps.executeUpdate() > 0) {
                return userId;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

}
