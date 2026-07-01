package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.LoginHistory;

public class LoginHistoryDAO extends DBContext {

    public void insertLoginHistory(
            String userId,
            String email,
            String role,
            String ipAddress,
            String userAgent,
            String status) {

        String sql = """
            INSERT INTO tb_login_history (
                user_id,
                email,
                role,
                login_time,
                ip_address,
                user_agent,
                status
            )
            VALUES (?, ?, ?, GETDATE(), ?, ?, ?)
        """;

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, userId);
            ps.setString(2, email);
            ps.setString(3, role);
            ps.setString(4, ipAddress);
            ps.setString(5, userAgent);
            ps.setString(6, status);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   public List<LoginHistory> getLatestLoginHistories(int limit) {

    List<LoginHistory> list = new ArrayList<>();

    String sql = """
        SELECT TOP (?)
            login_history_id,
            user_id,
            email,
            role,
            login_time,
            ip_address,
            user_agent,
            status
        FROM tb_login_history
        ORDER BY login_time DESC
    """;

    try {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, limit);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            LoginHistory h = new LoginHistory();

            h.setLoginHistoryId(rs.getInt("login_history_id"));
            h.setUserId(rs.getString("user_id"));
            h.setEmail(rs.getString("email"));
            h.setRole(rs.getString("role"));

            if (rs.getTimestamp("login_time") != null) {
                h.setLoginTime(rs.getTimestamp("login_time").toLocalDateTime());
            }

            h.setIpAddress(rs.getString("ip_address"));
            h.setUserAgent(rs.getString("user_agent"));
            h.setStatus(rs.getString("status"));

            list.add(h);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}
}