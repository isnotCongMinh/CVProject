package dal;

import enums.Role;
import enums.UserStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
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

    // REGISTER USER
    public boolean register(String username, String fullName, String email, String password, String role) {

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
                        created_at                      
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
                        ?
                     )
                     """;

        try {
            String userId = UUID.randomUUID().toString();
            PreparedStatement ps = connection.prepareStatement(sql);
            String status = "ACTIVE";
            if (role.equals("RECRUITER")) {
                status = "PENDING";
            }
            ps.setString(1, userId);
            ps.setString(2, username);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, password);
            ps.setString(6, role);
            ps.setString(7, status);
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            return ps.executeUpdate() > 0;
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

        String status = rs.getString("status");
        if (status != null) {
            user.setStatus(UserStatus.valueOf(status.toUpperCase()));
        }

        String role = rs.getString("role");
        if (role != null) {
            user.setRole(Role.valueOf(role.toUpperCase()));
        }

        return user;
    }
    

}
