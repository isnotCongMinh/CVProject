package dal.user;

import java.time.format.DateTimeFormatter;
import dal.DBContext;
import java.util.ArrayList;
import java.util.List;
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
    
    

    public List<User> getAllUsers() {

        List<User> list = new ArrayList<>();

        String sql = "SELECT * FROM tb_users";

        try {

            PreparedStatement st = connection.prepareStatement(sql);

            ResultSet rs = st.executeQuery();

            while (rs.next()) {

                User u = new User();

                u.setUserId(rs.getString("user_id"));
                u.setFullName(rs.getString("full_name"));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));

                u.setRole(
                        Role.valueOf(
                                rs.getString("role").toUpperCase()
                        )
                );
                u.setStatus(UserStatus.valueOf(rs.getString("status")));

                u.setCreatedAt(
                        rs.getTimestamp("created_at").toLocalDateTime()
                );
                DateTimeFormatter formatter
                        = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

                u.setCreatedAtDisplay(
                        u.getCreatedAt().format(formatter)
                );
                list.add(u);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;

    }

    public List<User> searchUsers(String search,
            String role,
            String sort, int page,
            int pageSize) {

        List<User> list = new ArrayList<>();

        String sql = "SELECT * FROM tb_users WHERE 1=1 ";

        // SEARCH
        if (search != null && !search.trim().isEmpty()) {

            sql += " AND (full_name LIKE ? "
                    + "OR email LIKE ?) ";
        }

        // ROLE
        if (role != null && !role.isEmpty()) {

            sql += " AND role = ? ";
        }

        // SORT
        if ("oldest".equals(sort)) {

            sql += " ORDER BY created_at ASC ";

        } else {

            sql += " ORDER BY created_at DESC ";
        }
        sql += " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";
        try {

            PreparedStatement st = connection.prepareStatement(sql);

            int index = 1;

            // SEARCH
            if (search != null && !search.trim().isEmpty()) {

                st.setString(index++, "%" + search + "%");
                st.setString(index++, "%" + search + "%");
            }

            // ROLE
            if (role != null && !role.isEmpty()) {

                st.setString(index++, role);
            }
            int offset
                    = (page - 1) * pageSize;

            st.setInt(index++, offset);

            st.setInt(index++, pageSize);
            ResultSet rs = st.executeQuery();

            while (rs.next()) {

                User u = new User();

                u.setUserId(rs.getString("user_id"));
                u.setFullName(rs.getString("full_name"));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));

                u.setRole(
                        Role.valueOf(
                                rs.getString("role").toUpperCase()
                        )
                );
                u.setStatus(UserStatus.valueOf(rs.getString("status")));

                u.setCreatedAt(
                        rs.getTimestamp("created_at").toLocalDateTime()
                );
                DateTimeFormatter formatter
                        = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

                u.setCreatedAtDisplay(
                        u.getCreatedAt().format(formatter)
                );
                list.add(u);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;

    }

        public User getUserById(String userId) {

        String sql = "SELECT * FROM tb_users WHERE user_id = ?";


        try {

        PreparedStatement st = connection.prepareStatement(sql);
        st.setQueryTimeout(10);


            

            st.setString(1, userId);

            ResultSet rs = st.executeQuery();

            if (rs.next()) {

                User u = new User();

                u.setUserId(rs.getString("user_id"));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));
                u.setPhoneNumber(rs.getString("phone_number"));
                u.setFullName(rs.getString("full_name"));
                u.setAvatarUrl(rs.getString("avatar_url"));

                if (rs.getDate("date_of_birth") != null) {
                    u.setDateOfBirth(
                            rs.getDate("date_of_birth").toLocalDate()
                    );
                }

                u.setGender(rs.getString("gender"));

                u.setRole(
                        Role.valueOf(
                                rs.getString("role").toUpperCase()
                        )
                );

                u.setStatus(
                        UserStatus.valueOf(
                                rs.getString("status")
                        )
                );

                if (rs.getTimestamp("created_at") != null) {
                    u.setCreatedAt(
                            rs.getTimestamp("created_at")
                                    .toLocalDateTime()
                    );
                    DateTimeFormatter formatter
                        = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

                u.setCreatedAtDisplay(
                        u.getCreatedAt().format(formatter)
                );
                }

                if (rs.getTimestamp("updated_at") != null) {
                    u.setUpdatedAt(
                            rs.getTimestamp("updated_at")
                                    .toLocalDateTime()
                    );
                }

                if (rs.getTimestamp("last_login_at") != null) {
                    u.setLastLoginAt(
                            rs.getTimestamp("last_login_at")
                                    .toLocalDateTime()
                    );
                    DateTimeFormatter formatter
                        = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

                u.setLastLoginAtDisplay(
                        u.getLastLoginAt().format(formatter)
                );
                }
                
                return u;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateUserStatus(String userId,
            UserStatus status) {

        String sql
                = "UPDATE tb_users "
                + "SET status = ? "
                + "WHERE user_id = ?";

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.setString(1, status.name());
            st.setString(2, userId);

            return st.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public int countUsers(
            String search,
            String role) {

        String sql
                = "SELECT COUNT(*) "
                + "FROM tb_users "
                + "WHERE 1=1 ";

        if (search != null
                && !search.trim().isEmpty()) {

            sql
                    += " AND (full_name LIKE ? "
                    + "OR email LIKE ?) ";
        }

        if (role != null
                && !role.isEmpty()) {

            sql
                    += " AND role = ? ";
        }

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            int index = 1;

            if (search != null
                    && !search.trim().isEmpty()) {

                st.setString(
                        index++,
                        "%" + search + "%");

                st.setString(
                        index++,
                        "%" + search + "%");
            }

            if (role != null
                    && !role.isEmpty()) {

                st.setString(
                        index++,
                        role);
            }

            ResultSet rs
                    = st.executeQuery();

            if (rs.next()) {

                return rs.getInt(1);
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return 0;
    }
}
