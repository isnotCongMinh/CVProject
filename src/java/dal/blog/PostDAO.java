package dal.blog;

import dal.DAO;
import enums.PostStatus;
import model.Post;
import java.sql.*;
import java.util.*;

public class PostDAO extends DAO {

    public int getTotalPublicPostCount() {
        String sql = "SELECT COUNT(*) FROM tb_posts WHERE status = 'approve'";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Post> getPublicPostsWithPage(int pageNo, int pageSize) {
    List<Post> list = new ArrayList<>();
    String sql = """
        SELECT * FROM tb_posts
        WHERE status = 'approve'
        ORDER BY created_at DESC
        OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setInt(1, (pageNo - 1) * pageSize);
        ps.setInt(2, pageSize);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Post post = mapRow(rs);
                post.setAttachments(attachmentDAO.getByPostId(post.getPostId()));
                list.add(post);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

    public Post getPostById(String postId) {
    String sql = "SELECT * FROM tb_posts WHERE post_id = ?";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, postId);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Post post = mapRow(rs);
                return post;
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}

   public boolean createPost(String postId, String userId, String title, String content) {
    String sql = """
        INSERT INTO tb_posts (post_id, user_created, title, content, status, created_at, updated_at)
        VALUES (?, ?, ?, ?, 'approve', GETDATE(), GETDATE())
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, postId);
        ps.setString(2, userId);
        ps.setString(3, title);
        ps.setString(4, content);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    public boolean updatePost(String postId, String title, String content, String requestingUserId) {
    Post existing = getPostById(postId);
    if (existing == null || !existing.getUserCreated().equals(requestingUserId)) {
        return false;
    }
    String sql = """
        UPDATE tb_posts SET title = ?, content = ?, status = 'approve',
        updated_at = GETDATE() WHERE post_id = ?
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, title);
        ps.setString(2, content);
        ps.setString(3, postId);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

    public boolean deletePost(String postId, String requestingUserId) {
        Post existing = getPostById(postId);
        if (existing == null || !existing.getUserCreated().equals(requestingUserId)) {
            return false;
        }
        String sql = "DELETE FROM tb_posts WHERE post_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean approvePost(String postId) {
        String sql = """
            UPDATE tb_posts SET status = 'approve',
            approve_at = GETDATE() WHERE post_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Post> getAllPostsAdmin(String statusFilter) {
        List<Post> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_posts"
            + (statusFilter != null && !statusFilter.isEmpty() ? " WHERE status = ?" : "")
            + " ORDER BY created_at DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (statusFilter != null && !statusFilter.isEmpty())
                ps.setString(1, statusFilter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


 private final PostAttachmentDAO attachmentDAO = new PostAttachmentDAO();

private Post mapRow(ResultSet rs) throws SQLException {
    Post p = new Post();
    p.setPostId(rs.getString("post_id"));
    p.setUserCreated(rs.getString("user_created"));
    p.setContent(rs.getString("content"));
    String s = rs.getString("status");
     p.setTitle(rs.getString("title"));
    if (s != null) p.setStatus(PostStatus.valueOf(s.toUpperCase()));
    Timestamp ap = rs.getTimestamp("approve_at");
    if (ap != null) p.setApproveAt(ap.toLocalDateTime());
    Timestamp ca = rs.getTimestamp("created_at");
    if (ca != null) p.setCreatedAt(ca.toLocalDateTime());
    Timestamp ua = rs.getTimestamp("updated_at");
    if (ua != null) p.setUpdatedAt(ua.toLocalDateTime());
    p.setAttachments(attachmentDAO.getByPostId(p.getPostId()));
   
    return p;
}
}