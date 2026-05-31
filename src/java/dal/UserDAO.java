package dal;

import enums.Role;
import enums.UserStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import model.User;
import dal.DBContext;
import java.util.UUID;
import java.sql.Timestamp;
import java.time.LocalDateTime;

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

    // LOGIN
    public User login(String email, String password) {

        String sql = """
                     SELECT *
                     FROM tb_users
                     WHERE email = ?
                     AND password = ?                                        
                     """;

        try {

            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, email);

            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                User user = new User();

                user.setUserId(rs.getString("user_id"));

                user.setFullName(rs.getString("full_name"));

                user.setUsername(rs.getString("username"));

                user.setEmail(rs.getString("email"));

                user.setPhoneNumber(rs.getString("phone_number"));

                user.setAvatarUrl(rs.getString("avatar_url"));

                user.setPassword(rs.getString("password"));

                user.setStatus(UserStatus.valueOf(rs.getString("status")));

                user.setRole(Role.valueOf(rs.getString("role")));

                return user;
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

}
