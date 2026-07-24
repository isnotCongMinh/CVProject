package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Notification;

public class NotificationDAO extends DAO {

    public boolean createNotification(String userId, String senderId, String type,
            String title, String message, String actionUrl) {
        String sql = """
            INSERT INTO tb_notifications
                (user_id, sender_id, type, title, message, action_url, is_read, created_at)
            VALUES (?, ?, ?, ?, ?, ?, 0, GETDATE())
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, senderId);
            ps.setString(3, type);
            ps.setString(4, title);
            ps.setString(5, message);
            ps.setString(6, actionUrl);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int deleteByTypeAndActionUrl(String type, String actionUrl) {
        if (type == null || type.isBlank() || actionUrl == null || actionUrl.isBlank()) {
            return 0;
        }
        String sql = "DELETE FROM tb_notifications WHERE type = ? AND action_url = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, actionUrl);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public List<Notification> getLatestByUserId(String userId, int limit) {
        List<Notification> list = new ArrayList<>();
        String sql = """
            SELECT TOP (?) id, user_id, sender_id, type, title, message, action_url, is_read, created_at
            FROM tb_notifications
            WHERE user_id = ?
            ORDER BY created_at DESC
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setString(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Notification> getByUserId(String userId) {
        return getByUserId(userId, 1, Integer.MAX_VALUE);
    }

    public List<Notification> getByUserId(String userId, int page, int pageSize) {
        List<Notification> list = new ArrayList<>();
        String sql = """
            SELECT id, user_id, sender_id, type, title, message, action_url, is_read, created_at
            FROM tb_notifications
            WHERE user_id = ?
            ORDER BY created_at DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setInt(2, Math.max(0, (page - 1) * pageSize));
            ps.setInt(3, pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countByUserId(String userId) {
        String sql = "SELECT COUNT(*) FROM tb_notifications WHERE user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean markAllAsRead(String userId) {
        String sql = "UPDATE tb_notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Notification> getLatestByUserIdAndTypePrefix(String userId, String typePrefix, int limit) {
        List<Notification> list = new ArrayList<>();
        String sql = """
            SELECT TOP (?) id, user_id, sender_id, type, title, message, action_url, is_read, created_at
            FROM tb_notifications
            WHERE user_id = ? AND type LIKE ?
            ORDER BY created_at DESC
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setString(2, userId);
            ps.setString(3, likePrefix(typePrefix));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Notification> getLatestByUserIdExcludingTypePrefix(String userId, String typePrefix, int limit) {
        List<Notification> list = new ArrayList<>();
        String sql = """
            SELECT TOP (?) id, user_id, sender_id, type, title, message, action_url, is_read, created_at
            FROM tb_notifications
            WHERE user_id = ? AND (type IS NULL OR type NOT LIKE ?)
            ORDER BY created_at DESC
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setString(2, userId);
            ps.setString(3, likePrefix(typePrefix));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countUnreadByUserId(String userId) {
        String sql = "SELECT COUNT(*) FROM tb_notifications WHERE user_id = ? AND is_read = 0";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countUnreadByUserIdAndTypePrefix(String userId, String typePrefix) {
        String sql = "SELECT COUNT(*) FROM tb_notifications WHERE user_id = ? AND is_read = 0 AND type LIKE ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, likePrefix(typePrefix));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countUnreadByUserIdExcludingTypePrefix(String userId, String typePrefix) {
        String sql = "SELECT COUNT(*) FROM tb_notifications WHERE user_id = ? AND is_read = 0 AND (type IS NULL OR type NOT LIKE ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, likePrefix(typePrefix));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<String> getSystemAdminUserIds() {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT user_id FROM tb_users WHERE LOWER(role) = 'system_admin'";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getString("user_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    public String getUserRoleName(String userId) {
        if (userId == null || userId.isBlank()) return null;
        String sql = "SELECT role FROM tb_users WHERE user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean existsByUserIdAndTypeAfter(String userId, String type, LocalDateTime after) {
        if (userId == null || userId.isBlank() || type == null || type.isBlank() || after == null) {
            return false;
        }
        String sql = """
            SELECT 1
            FROM tb_notifications
            WHERE user_id = ?
              AND type = ?
              AND created_at >= ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, type);
            ps.setTimestamp(3, Timestamp.valueOf(after));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean existsByUserIdAndTypeAndActionUrl(String userId, String type, String actionUrl) {
        if (userId == null || userId.isBlank() || type == null || type.isBlank()
                || actionUrl == null || actionUrl.isBlank()) {
            return false;
        }
        String sql = """
            SELECT 1
            FROM tb_notifications
            WHERE user_id = ?
              AND type = ?
              AND action_url = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, type);
            ps.setString(3, actionUrl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String markAsReadAndGetActionUrl(long notificationId, String userId) {
        String actionUrl = null;
        int updated = 0;

        String updateSql = """
            UPDATE tb_notifications
            SET is_read = 1
            WHERE id = ? AND user_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
            ps.setLong(1, notificationId);
            ps.setString(2, userId);
            updated = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        if (updated <= 0) return null;

        String selectSql = """
            SELECT action_url
            FROM tb_notifications
            WHERE id = ? AND user_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
            ps.setLong(1, notificationId);
            ps.setString(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    actionUrl = rs.getString("action_url");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
        return actionUrl;
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getLong("id"));
        n.setUserId(rs.getString("user_id"));
        n.setSenderId(rs.getString("sender_id"));
        n.setType(rs.getString("type"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setActionUrl(rs.getString("action_url"));
        n.setIsRead(rs.getBoolean("is_read"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) n.setCreatedAt(createdAt.toLocalDateTime());
        return n;
    }

    private String likePrefix(String typePrefix) {
        return (typePrefix == null ? "" : typePrefix) + "%";
    }
}
