package dal.user;

import dal.DBContext;
import model.User;
import enums.Role;
import enums.UserStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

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

                list.add(u);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;

    }

    public List<User> searchUsers(String search,
            String role,
            String sort) {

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
        if (sort != null) {

            if (sort.equals("newest")) {

                sql += " ORDER BY created_at DESC ";

            } else if (sort.equals("oldest")) {

                sql += " ORDER BY created_at ASC ";
            }
        }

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

                list.add(u);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;

    }
    public static void main(String[] args) {

    UserDAO dao = new UserDAO();

    List<User> list = dao.getAllUsers();

    System.out.println("Size = " + list.size());

    for (User u : list) {

        System.out.println(
                u.getUserId() + " | "
                + u.getFullName() + " | "
                + u.getRole()
        );

    }
}       
}
