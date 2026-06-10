package dal.blog;

import dal.DAO;
import dal.DBContext;
import enums.PostStatus;
import model.Post;
import java.sql.*;
import java.util.*;
import model.User;

public class PostDAO extends DAO {

    public int getTotalPublicPostCount() {
        String sql = "SELECT COUNT(*) FROM tb_posts WHERE status = 'approve'";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Post> getPublicPostsWithPage(int pageNo, int pageSize) {
        List<Post> list = new ArrayList<>();
        String sql = """
    SELECT p.*,
               u.user_id,
               u.full_name,
               u.avatar_url
        FROM tb_posts p
        LEFT JOIN tb_users u
               ON p.user_created = u.user_id
        WHERE p.status = 'approve'
        ORDER BY p.created_at DESC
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
        String sql = """
                    SELECT p.*,
                            u.user_id,
                            u.full_name,
                            u.avatar_url
                     FROM tb_posts p
                     LEFT JOIN tb_users u
                            ON p.user_created = u.user_id
                     WHERE p.post_id = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Post post = mapRow(rs);
                      post.setAttachments(attachmentDAO.getByPostId(post.getPostId()));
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
        if (existing == null
                || existing.getUserCreated() == null
                || !existing.getUserCreated().getUserId().equals(requestingUserId)) {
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

   public boolean deletePost(String postId) {
    String deleteAttachments = "DELETE FROM tb_post_attachments WHERE post_id = ?";
    String deleteComments    = "DELETE FROM tb_comments WHERE post_id = ?";
    String deletePost        = "DELETE FROM tb_posts WHERE post_id = ?";

    try {
        connection.setAutoCommit(false);

        try (PreparedStatement ps = connection.prepareStatement(deleteAttachments)) {
            ps.setString(1, postId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = connection.prepareStatement(deleteComments)) {
            ps.setString(1, postId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = connection.prepareStatement(deletePost)) {
            ps.setString(1, postId);
            int rows = ps.executeUpdate();
            connection.commit();
            return rows > 0;
        }

    } catch (SQLException e) {
        try { connection.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        e.printStackTrace();
        return false;
    } finally {
        try { connection.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
    }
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
        String sql = """
                       SELECT p.*,
                                u.user_id,
                                u.full_name,
                                u.avatar_url
                         FROM tb_posts p
                         LEFT JOIN tb_users u
                                ON p.user_created = u.user_id
                     """
                + (statusFilter != null && !statusFilter.isEmpty() ? " WHERE status = ?" : "")
                + " ORDER BY created_at DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (statusFilter != null && !statusFilter.isEmpty()) {
                ps.setString(1, statusFilter);
            }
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

    private final PostAttachmentDAO attachmentDAO = new PostAttachmentDAO();

    private Post mapRow(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setPostId(rs.getString("post_id"));
        p.setContent(rs.getString("content"));
        String s = rs.getString("status");
        p.setTitle(rs.getString("title"));
        if (s != null) {
            p.setStatus(PostStatus.valueOf(s.toUpperCase()));
        }
        Timestamp ap = rs.getTimestamp("approve_at");
        if (ap != null) {
            p.setApproveAt(ap.toLocalDateTime());
        }
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) {
            p.setCreatedAt(ca.toLocalDateTime());
        }
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) {
            p.setUpdatedAt(ua.toLocalDateTime());
        }
        p.setAttachments(attachmentDAO.getByPostId(p.getPostId()));
if (rs.getString("user_id") != null) {

    User u = new User();

    u.setUserId(rs.getString("user_id"));
    u.setFullName(rs.getString("full_name"));
    u.setAvatarUrl(rs.getString("avatar_url"));

    p.setUserCreated(u);
}
        return p;
    }
public List<Post> getPublicPostsWithPage(int pageNo, int pageSize, String keyword, String sort) {
    List<Post> list = new ArrayList<>();
    String order = "oldest".equals(sort) ? "ASC" : "DESC";
    String sql = """
        SELECT p.*, u.user_id, u.full_name, u.avatar_url
        FROM tb_posts p
        LEFT JOIN tb_users u ON p.user_created = u.user_id
        WHERE p.status = 'approve'
        AND (? IS NULL OR p.title LIKE ? OR p.content LIKE ?)
        ORDER BY p.created_at
        """ + order + """
        
        OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        String kw = (keyword == null || keyword.trim().isEmpty()) ? null : "%" + keyword.trim() + "%";
        ps.setString(1, kw);
        ps.setString(2, kw);
        ps.setString(3, kw);
        ps.setInt(4, (pageNo - 1) * pageSize);
        ps.setInt(5, pageSize);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Post post = mapRow(rs);
                list.add(post);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

public int getTotalPublicPostCount(String keyword) {
    String sql = """
        SELECT COUNT(*) FROM tb_posts
        WHERE status = 'approve'
        AND (? IS NULL OR title LIKE ? OR content LIKE ?)
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        String kw = (keyword == null || keyword.trim().isEmpty()) ? null : "%" + keyword.trim() + "%";
        ps.setString(1, kw);
        ps.setString(2, kw);
        ps.setString(3, kw);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}
public boolean rejectPost(String postId) {
    String sql = "UPDATE tb_posts SET status = 'reject' WHERE post_id = ?";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, postId);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}

public List<Post> getPostsByUserId(String userId, String keyword, String sort) {
    List<Post> list = new ArrayList<>();
    String order = "oldest".equals(sort) ? "ASC" : "DESC";
    String sql = """
        SELECT p.*, u.user_id, u.full_name, u.avatar_url
        FROM tb_posts p
        LEFT JOIN tb_users u ON p.user_created = u.user_id
        WHERE p.user_created = ?
        AND (? IS NULL OR p.title LIKE ? OR p.content LIKE ?)
        ORDER BY p.created_at 
        """ + order;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        String kw = (keyword != null && !keyword.isBlank()) ? "%" + keyword + "%" : null;
        ps.setString(1, userId);
        ps.setString(2, kw);
        ps.setString(3, kw);
        ps.setString(4, kw);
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

public List<Post> getAllPostsWithFilter(String statusFilter, String keyword, String sort) {
    List<Post> list = new ArrayList<>();
    String order = "oldest".equals(sort) ? "ASC" : "DESC";
    boolean hasStatus = statusFilter != null && !statusFilter.isBlank();
    boolean hasKeyword = keyword != null && !keyword.isBlank();
    String sql = """
        SELECT p.*, u.user_id, u.full_name, u.avatar_url
        FROM tb_posts p
        LEFT JOIN tb_users u ON p.user_created = u.user_id
        WHERE 1=1
        """ 
        + (hasStatus  ? " AND p.status = ?"                             : "")
        + (hasKeyword ? " AND (p.title LIKE ? OR p.content LIKE ?)"     : "")
        + " ORDER BY p.created_at " + order;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        int idx = 1;
        if (hasStatus)  ps.setString(idx++, statusFilter);
        if (hasKeyword) { 
            String kw = "%" + keyword + "%";
            ps.setString(idx++, kw);
            ps.setString(idx++, kw);
        }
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
// Dùng chung cho cả recruiter list — nếu userId null thì lấy tất cả approve,
// nếu có userId thì lấy tất cả status của user đó
public List<Post> getPostsForRecruiter(String userId, String keyword, String sort, int pageNo, int pageSize) {
    List<Post> list = new ArrayList<>();
    String order = "oldest".equals(sort) ? "ASC" : "DESC";
    boolean filterByUser = (userId != null && !userId.isBlank());
    String sql = """
        SELECT p.*, u.user_id, u.full_name, u.avatar_url
        FROM tb_posts p
        LEFT JOIN tb_users u ON p.user_created = u.user_id
        WHERE (? IS NULL OR p.title LIKE ? OR p.content LIKE ?)
        """
        + (filterByUser ? " AND p.user_created = ?" : " AND p.status = 'approve'")
        + " ORDER BY p.created_at " + order
        + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        String kw = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim() + "%";
        ps.setString(1, kw);
        ps.setString(2, kw);
        ps.setString(3, kw);
        int idx = 4;
        if (filterByUser) ps.setString(idx++, userId);
        ps.setInt(idx++, (pageNo - 1) * pageSize);
        ps.setInt(idx, pageSize);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Post post = mapRow(rs);
                post.setAttachments(attachmentDAO.getByPostId(post.getPostId()));
                list.add(post);
            }
        }
    } catch (SQLException e) { e.printStackTrace(); }
    return list;
}

public int countPostsForRecruiter(String userId, String keyword) {
    boolean filterByUser = (userId != null && !userId.isBlank());
    String sql = """
        SELECT COUNT(*) FROM tb_posts p
        WHERE (? IS NULL OR p.title LIKE ? OR p.content LIKE ?)
        """
        + (filterByUser ? " AND p.user_created = ?" : " AND p.status = 'approve'");
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        String kw = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim() + "%";
        ps.setString(1, kw);
        ps.setString(2, kw);
        ps.setString(3, kw);
        if (filterByUser) ps.setString(4, userId);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
}
}
