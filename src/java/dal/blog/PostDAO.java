package dal.blog;

import dal.DAO;
import enums.PostStatus;
import model.Post;
import model.User;
import java.sql.*;
import java.util.*;

public class PostDAO extends DAO {

    private final PostAttachmentDAO attachmentDAO = new PostAttachmentDAO();

    // ── PUBLIC ───────────────────────────────────────────────────────────────
    public List<Post> getPublicPostsWithPage(int pageNo, int pageSize, String keyword, String sort) {
        List<Post> list = new ArrayList<>();
        String order = "oldest".equals(sort) ? "ASC" : "DESC";
        String sql = """
            SELECT p.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_posts p
            LEFT JOIN tb_users u ON p.user_created = u.user_id
            WHERE p.status = 'approve'
            AND (? IS NULL OR p.title LIKE ? OR p.content LIKE ?)
            ORDER BY p.updated_at
            """ + order + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String kw = toKw(keyword);
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ps.setInt(4, (pageNo - 1) * pageSize);
            ps.setInt(5, pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getTotalPublicPostCount(String keyword) {
        String sql = """
            SELECT COUNT(*) FROM tb_posts
            WHERE status = 'approve'
            AND (? IS NULL OR title LIKE ? OR content LIKE ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String kw = toKw(keyword);
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ── RECRUITER ────────────────────────────────────────────────────────────
    public List<Post> getPostsByUserId(String userId, String keyword, String sort) {
        List<Post> list = new ArrayList<>();
        String order = "oldest".equals(sort) ? "ASC" : "DESC";
        String sql = """
            SELECT p.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_posts p
            LEFT JOIN tb_users u ON p.user_created = u.user_id
            WHERE p.user_created = ?
            AND (? IS NULL OR p.title LIKE ? OR p.content LIKE ?)
            ORDER BY p.updated_at
            """ + order;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String kw = toKw(keyword);
            ps.setString(1, userId);
            ps.setString(2, kw); ps.setString(3, kw); ps.setString(4, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Post> getPostsByUserIdWithPage(String userId, int pageNo, int pageSize, String keyword, String sort) {
        List<Post> list = new ArrayList<>();
        String order = "oldest".equals(sort) ? "ASC" : "DESC";
        String sql = """
            SELECT p.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_posts p
            LEFT JOIN tb_users u ON p.user_created = u.user_id
            WHERE p.user_created = ?
            AND (? IS NULL OR p.title LIKE ? OR p.content LIKE ?)
            ORDER BY p.updated_at
            """ + order + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String kw = toKw(keyword);
            ps.setString(1, userId);
            ps.setString(2, kw); ps.setString(3, kw); ps.setString(4, kw);
            ps.setInt(5, Math.max(0, (pageNo - 1) * pageSize));
            ps.setInt(6, pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countPostsByUserId(String userId, String keyword) {
        String sql = """
            SELECT COUNT(*) FROM tb_posts
            WHERE user_created = ?
            AND (? IS NULL OR title LIKE ? OR content LIKE ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String kw = toKw(keyword);
            ps.setString(1, userId);
            ps.setString(2, kw); ps.setString(3, kw); ps.setString(4, kw);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ── ADMIN ────────────────────────────────────────────────────────────────
    public List<Post> getAllPostsWithFilter(String statusFilter, String keyword, String sort) {
        return getAllPostsWithFilter(statusFilter, keyword, sort, null);
    }

    public List<Post> getAllPostsWithFilter(String statusFilter, String keyword, String sort, String userId) {
        List<Post> list = new ArrayList<>();
        String order = "oldest".equals(sort) ? "ASC" : "DESC";
        boolean hasStatus  = statusFilter != null && !statusFilter.isBlank();
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasUser    = userId != null && !userId.isBlank();
        String sql = """
            SELECT p.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_posts p
            LEFT JOIN tb_users u ON p.user_created = u.user_id
            WHERE 1=1
            """
            + (hasStatus  ? " AND p.status = ?"                         : "")
            + (hasKeyword ? " AND (p.title LIKE ? OR p.content LIKE ?)" : "")
            + (hasUser    ? " AND p.user_created = ?"                    : "")
            + " ORDER BY p.updated_at " + order;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int idx = 1;
            if (hasStatus)  ps.setString(idx++, statusFilter);
            if (hasKeyword) {
                String kw = "%" + keyword.trim() + "%";
                ps.setString(idx++, kw); ps.setString(idx++, kw);
            }
            if (hasUser) ps.setString(idx++, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── ADMIN PAGINATION ─────────────────────────────────────────────────────
    public List<Post> getAllPostsWithFilterAndPage(String statusFilter, String keyword,
            String sort, String userId, int pageNo, int pageSize) {
        List<Post> list = new ArrayList<>();
        String order = "oldest".equals(sort) ? "ASC" : "DESC";
        boolean hasStatus = statusFilter != null && !statusFilter.isBlank();
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasUser = userId != null && !userId.isBlank();
        String sql = """
            SELECT p.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_posts p
            LEFT JOIN tb_users u ON p.user_created = u.user_id
            WHERE 1=1
            """
            + (hasStatus ? " AND p.status = ?" : "")
            + (hasKeyword ? " AND (p.title LIKE ? OR p.content LIKE ?)" : "")
            + (hasUser ? " AND p.user_created = ?" : "")
            + " ORDER BY p.updated_at " + order + ", p.post_id " + order
            + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int idx = 1;
            if (hasStatus) {
                ps.setString(idx++, statusFilter);
            }
            if (hasKeyword) {
                String kw = "%" + keyword.trim() + "%";
                ps.setString(idx++, kw);
                ps.setString(idx++, kw);
            }
            if (hasUser) {
                ps.setString(idx++, userId);
            }
            ps.setInt(idx++, Math.max(0, (pageNo - 1) * pageSize));
            ps.setInt(idx, pageSize);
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

    public int countAllPostsWithFilter(String statusFilter, String keyword, String userId) {
        boolean hasStatus = statusFilter != null && !statusFilter.isBlank();
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasUser = userId != null && !userId.isBlank();
        String sql = """
            SELECT COUNT(*)
            FROM tb_posts p
            WHERE 1=1
            """
            + (hasStatus ? " AND p.status = ?" : "")
            + (hasKeyword ? " AND (p.title LIKE ? OR p.content LIKE ?)" : "")
            + (hasUser ? " AND p.user_created = ?" : "");
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int idx = 1;
            if (hasStatus) {
                ps.setString(idx++, statusFilter);
            }
            if (hasKeyword) {
                String kw = "%" + keyword.trim() + "%";
                ps.setString(idx++, kw);
                ps.setString(idx++, kw);
            }
            if (hasUser) {
                ps.setString(idx, userId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────
    public Post getPostById(String postId) {
        String sql = """
            SELECT p.*, u.user_id, u.full_name, u.avatar_url
            FROM tb_posts p
            LEFT JOIN tb_users u ON p.user_created = u.user_id
            WHERE p.post_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean createPost(String postId, String userId, String title, String content) {
        String sql = """
            INSERT INTO tb_posts (post_id, user_created, title, content, status, created_at, updated_at)
            VALUES (?, ?, ?, ?, 'pending', GETDATE(), GETDATE())
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId); ps.setString(2, userId);
            ps.setString(3, title);  ps.setString(4, content);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updatePost(String postId, String title, String content, String requestingUserId) {
        Post existing = getPostById(postId);
        if (existing == null || existing.getUserCreated() == null
                || !existing.getUserCreated().getUserId().equals(requestingUserId)) {
            return false;
        }
        String sql = """
            UPDATE tb_posts SET title = ?, content = ?, status = 'pending',
            updated_at = GETDATE() WHERE post_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, title); ps.setString(2, content); ps.setString(3, postId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deletePost(String postId) {
        String[] sqls = {
            "DELETE FROM tb_post_attachments WHERE post_id = ?",
            "DELETE FROM tb_comments WHERE post_id = ?",
            "DELETE FROM tb_posts WHERE post_id = ?"
        };
        try {
            connection.setAutoCommit(false);
            for (String sql : sqls) {
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    ps.setString(1, postId); ps.executeUpdate();
                }
            }
            connection.commit();
            return true;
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
            UPDATE tb_posts SET status = 'approve', approve_at = GETDATE(),
            updated_at = GETDATE()
            WHERE post_id = ? AND status = 'pending'
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean rejectPost(String postId) {
        String sql = """
            UPDATE tb_posts SET status = 'reject', updated_at = GETDATE()
            WHERE post_id = ? AND status = 'pending'
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, postId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────
    private String toKw(String keyword) {
        return (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim() + "%";
    }

    private Post mapRow(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setPostId(rs.getString("post_id"));
        p.setTitle(rs.getString("title"));
        p.setContent(rs.getString("content"));
        String s = rs.getString("status");
        if (s != null) p.setStatus(PostStatus.valueOf(s.toUpperCase()));
        Timestamp ap = rs.getTimestamp("approve_at");
        if (ap != null) p.setApproveAt(ap.toLocalDateTime());
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) p.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) p.setUpdatedAt(ua.toLocalDateTime());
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
    public boolean updatePostAdmin(String postId, String title, String content, String adminId) {
    String sql = """
        UPDATE tb_posts SET title = ?, content = ?, status = 'pending',
        updated_at = GETDATE() WHERE post_id = ? AND user_created = ?
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, title);
        ps.setString(2, content);
        ps.setString(3, postId);
        ps.setString(4, adminId);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) { e.printStackTrace(); }
    return false;
}
}
