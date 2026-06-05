package dal.blog;

import dal.DAO;
import model.Comment;
import java.sql.*;
import java.util.*;

public class CommentDAO extends DAO {

    public List<Comment> getCommentsByPostId(String postId) {
        List<Comment> list = new ArrayList<>();
        String sql = """
            SELECT * FROM tb_comments
            WHERE post_id = ?
            ORDER BY created_at ASC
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
        String sql = "SELECT * FROM tb_comments WHERE comment_id = ?";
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
            VALUES (?, ?, ?, ?, GETDATE())
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, commentId);
            ps.setString(2, postId);
            ps.setString(3, userId);
            ps.setString(4, content);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteComment(String commentId, String requestingUserId) {
        Comment existing = getCommentById(commentId);
        if (existing == null || !existing.getUserCreated().equals(requestingUserId)) {
            return false;
        }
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
        return c;
    }
}