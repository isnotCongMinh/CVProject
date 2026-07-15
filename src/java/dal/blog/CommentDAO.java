package dal.blog;

import dal.DAO;
import model.Comment;
import model.User;
import java.sql.*;
import java.util.*;

public class CommentDAO extends DAO {

    public List<Comment> getCommentsByPostId(String postId) {
        List<Comment> list = new ArrayList<>();
        String sql = """
            SELECT c.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_comments c
            LEFT JOIN tb_users u ON c.user_created = u.user_id
            WHERE c.post_id = ?
            ORDER BY c.created_at ASC
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Comment getCommentById(String commentId) {
        String sql = """
            SELECT c.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_comments c
            LEFT JOIN tb_users u ON c.user_created = u.user_id
            WHERE c.comment_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, commentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean createComment(String commentId, String postId, String userId, String content) {
        String sql = """
            INSERT INTO tb_comments (comment_id, post_id, user_created, content, created_at)
            SELECT ?, p.post_id, ?, ?, GETDATE()
            FROM tb_posts p
            WHERE p.post_id = ? AND LOWER(p.status) = 'approve'
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, commentId);
            ps.setString(2, userId);
            ps.setString(3, content);
            ps.setString(4, postId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteComment(String commentId, String requestingUserId) {
        Comment existing = getCommentById(commentId);
        if (existing == null || existing.getUserCreated() == null
                || !existing.getUserCreated().equals(requestingUserId)) {
            return false;
        }
        return deleteComment(commentId);
    }

    public boolean deleteComment(String commentId) {
        String sql = "DELETE FROM tb_comments WHERE comment_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, commentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countByPostId(String postId) {
        String sql = "SELECT COUNT(*) FROM tb_comments WHERE post_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean deleteAllByPostId(String postId) {
        String sql = "DELETE FROM tb_comments WHERE post_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Comment mapRow(ResultSet rs) throws SQLException {
        Comment c = new Comment();
        c.setCommentId(rs.getString("comment_id"));
        c.setPostId(rs.getString("post_id"));
        c.setUserCreated(rs.getString("user_created"));
        c.setContent(rs.getString("content"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) c.setCreatedAt(ca.toLocalDateTime());
        try {
            if (rs.getString("user_id") != null) {
                User u = new User();
                u.setUserId(rs.getString("user_id"));
                u.setFullName(rs.getString("full_name"));
                u.setAvatarUrl(rs.getString("avatar_url"));
                c.setUser(u);
            }
        } catch (SQLException ignored) {
            // Some legacy queries may not include joined user columns.
        }
        return c;
    }
}
