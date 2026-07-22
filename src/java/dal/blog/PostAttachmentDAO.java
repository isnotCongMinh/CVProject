package dal.blog;

import dal.DAO;
import model.PostAttachment;
import java.sql.*;
import java.util.*;

public class PostAttachmentDAO extends DAO {

    // Lấy tất cả attachment của 1 post
    public List<PostAttachment> getByPostId(String postId) {
        List<PostAttachment> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_post_attachments WHERE post_id = ? ORDER BY created_at ASC";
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

    // Lưu 1 attachment (URL hoặc file đã upload)
    public boolean save(String postId, String url) {
        String sql = """
            INSERT INTO tb_post_attachments
            (post_attachments_id, post_id, url, created_at, updated_at)
            VALUES (?, ?, ?, GETDATE(), GETDATE())
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, postId);
            ps.setString(3, url);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Xóa toàn bộ attachment của 1 post (dùng khi update hoặc delete post)
    public boolean deleteAllByPostId(String postId) {
        String sql = "DELETE FROM tb_post_attachments WHERE post_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countByPostId(String postId) {
        String sql = "SELECT COUNT(*) FROM tb_post_attachments WHERE post_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean deleteExcept(String postId, List<String> keepIds) {
    if (keepIds == null || keepIds.isEmpty()) {
        return deleteAllByPostId(postId);
    }

    // Tạo placeholders: (?, ?, ?)
    String placeholders = String.join(",", Collections.nCopies(keepIds.size(), "?"));
    String sql = "DELETE FROM tb_post_attachments WHERE post_id = ? AND post_attachments_id NOT IN (" + placeholders + ")";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, postId);
        for (int i = 0; i < keepIds.size(); i++) {
            ps.setString(i + 2, keepIds.get(i));
        }
        return ps.executeUpdate() >= 0;
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    private PostAttachment mapRow(ResultSet rs) throws SQLException {
        PostAttachment a = new PostAttachment();
        a.setPostAttachmentsId(rs.getString("post_attachments_id"));
        a.setPostId(rs.getString("post_id"));
        a.setUrl(rs.getString("url"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) a.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) a.setUpdatedAt(ua.toLocalDateTime());
        return a;
    }
}
