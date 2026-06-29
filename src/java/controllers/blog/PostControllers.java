package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostDAO;
import model.Comment;
import model.Post;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@WebServlet(urlPatterns = {
    "/blogs",
    "/blog/detail",
    "/blog/create",
    "/blog/update",
    "/blog/delete",
    "/blog/comment/create",
    "/blog/comment/delete"
})
public class PostControllers extends HttpServlet {

    private final PostDAO postDAO = new PostDAO();
    private final CommentDAO commentDAO = new CommentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();

        if (uri.endsWith("/blogs")) {
            int page = parseIntParam(req.getParameter("page"), 1);
            int pageSize = 10;
            List<Post> posts = postDAO.getPublicPostsWithPage(page, pageSize);
            int total = postDAO.getTotalPublicPostCount();
            int totalPages = (int) Math.ceil((double) total / pageSize);

            req.setAttribute("posts", posts);
            req.setAttribute("currentPage", page);
            req.setAttribute("totalPages", totalPages);
            req.getRequestDispatcher("/view/Blogs/blog.jsp").forward(req, resp);

        } else if (uri.endsWith("/blog/detail")) {
            String postId = req.getParameter("postId");
            if (postId == null) {
                resp.sendRedirect(req.getContextPath() + "/blogs");
                return;
            }
            Post post = postDAO.getPostById(postId);
            List<Comment> comments = commentDAO.getCommentsByPostId(postId);
            int commentCount = commentDAO.countByPostId(postId);

            req.setAttribute("post", post);
            req.setAttribute("comments", comments);
            req.setAttribute("commentCount", commentCount);
            req.getRequestDispatcher("/view/Blogs/blog.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String uri = req.getRequestURI();
        String userId = getSessionUserId(req);

        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (uri.endsWith("/blog/create")) {
            handleCreatePost(req, resp, userId);
        } else if (uri.endsWith("/blog/update")) {
            handleUpdatePost(req, resp, userId);
        } else if (uri.endsWith("/blog/delete")) {
            handleDeletePost(req, resp, userId);
        } else if (uri.endsWith("/blog/comment/create")) {
            handleCreateComment(req, resp, userId);
        } else if (uri.endsWith("/blog/comment/delete")) {
            handleDeleteComment(req, resp, userId);
        }
    }

    // ===== POST HANDLERS =====

    private void handleCreatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String content = req.getParameter("content");
        if (content == null || content.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/blogs?error=empty");
            return;
        }
        String postId = UUID.randomUUID().toString();
        boolean ok = postDAO.createPost(postId, userId, content.trim());
        resp.sendRedirect(req.getContextPath() + "/blogs" + (ok ? "" : "?error=create_failed"));
    }

    private void handleUpdatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String postId = req.getParameter("postId");
        String content = req.getParameter("content");
        if (postId == null || content == null || content.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/blogs?error=invalid");
            return;
        }
        boolean ok = postDAO.updatePost(postId, content.trim(), userId);
        resp.sendRedirect(req.getContextPath() + "/blogs" + (ok ? "" : "?error=unauthorized"));
    }

    private void handleDeletePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String postId = req.getParameter("postId");
        if (postId == null) {
            resp.sendRedirect(req.getContextPath() + "/blogs?error=invalid");
            return;
        }
        // Xóa hết comment trước rồi mới xóa post
        commentDAO.deleteAllByPostId(postId);
        boolean ok = postDAO.deletePost(postId, userId);
        resp.sendRedirect(req.getContextPath() + "/blogs" + (ok ? "" : "?error=unauthorized"));
    }

    // ===== COMMENT HANDLERS =====

    private void handleCreateComment(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String postId = req.getParameter("postId");
        String content = req.getParameter("content");
        if (postId == null || content == null || content.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/blogs?error=invalid");
            return;
        }
        String commentId = UUID.randomUUID().toString();
        boolean ok = commentDAO.createComment(commentId, postId, userId, content.trim());
        resp.sendRedirect(req.getContextPath() + "/blog/detail?postId=" + postId
                + (ok ? "" : "&error=comment_failed"));
    }

    private void handleDeleteComment(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String commentId = req.getParameter("commentId");
        String postId = req.getParameter("postId");
        if (commentId == null || postId == null) {
            resp.sendRedirect(req.getContextPath() + "/blogs?error=invalid");
            return;
        }
        boolean ok = commentDAO.deleteComment(commentId, userId);
        resp.sendRedirect(req.getContextPath() + "/blog/detail?postId=" + postId
                + (ok ? "" : "&error=unauthorized"));
    }

    // ===== HELPER =====

private String getSessionUserId(HttpServletRequest req) {
    HttpSession session = req.getSession(false);
    if (session == null) {
        return null;
    }

    Object user = session.getAttribute("user");

    if (user instanceof User) {
        User u = (User) user;
        return u.getUserId();
    }

<<<<<<< Updated upstream
    return null;
}
=======
    private boolean canViewPost(Post post, User user) {
        if (post == null) return false;
        if (post.getStatus() == PostStatus.APPROVE) return true;
        return canManagePost(post, user);
    }

    private boolean canManagePost(Post post, User user) {
        if (post == null || user == null) return false;
        if (isAdmin(user)) return true;
        return post.getUserCreated() != null
                && user.getUserId() != null
                && user.getUserId().equals(post.getUserCreated().getUserId());
    }

    private boolean canDeleteComment(Comment comment, Post post, User user) {
        if (comment == null || post == null || user == null) return false;
        if (isAdmin(user)) return true;
        if (user.getUserId() != null && user.getUserId().equals(comment.getUserCreated())) return true;
        return post.getUserCreated() != null
                && user.getUserId() != null
                && user.getUserId().equals(post.getUserCreated().getUserId());
    }

    private boolean isAdmin(User user) {
        return user != null
                && user.getRole() != null
                && user.getRole().name().equals("SYSTEM_ADMIN");
    }

    private void notifyPostOwner(Post post, User sender, String type, String title,
            String message, String actionUrl) {
        if (post == null || post.getUserCreated() == null
                || post.getUserCreated().getUserId() == null || sender == null) {
            return;
        }
        if (post.getUserCreated().getUserId().equals(sender.getUserId())) {
            return;
        }
        notificationDAO.createNotification(
                post.getUserCreated().getUserId(),
                sender.getUserId(),
                type,
                title,
                message,
                actionUrl
        );
    }

    private void notifyAdminsOfComment(Post post, String commenterId) {
        if (post == null || commenterId == null) return;
        String ownerId = post.getUserCreated() != null ? post.getUserCreated().getUserId() : null;
        for (String adminId : notificationDAO.getSystemAdminUserIds()) {
            if (adminId == null || adminId.equals(commenterId)) continue;
            if (adminId.equals(ownerId)) continue;
            notificationDAO.createNotification(
                    adminId,
                    commenterId,
                    "BLOG_COMMENT_ADMIN",
                    "Co binh luan moi",
                    "Co 1 binh luan moi trong quan ly cong dong.",
                    "/admin/blog/detail?postId=" + post.getPostId()
            );
        }
    }

    private String getBlogDetailUrlForUser(String userId, String postId) {
        String role = notificationDAO.getUserRoleName(userId);
        String normalizedRole = role == null ? "" : role.trim().toUpperCase();
        if ("SYSTEM_ADMIN".equals(normalizedRole)) {
            return "/admin/blog/detail?postId=" + postId;
        }
        if ("RECRUITER".equals(normalizedRole)) {
            return "/recruiter/blog/detail?postId=" + postId;
        }
        return "/blog/detail?postId=" + postId;
    }

    private void setNotificationAttributes(HttpServletRequest req, User user) {
        if (user == null || user.getUserId() == null) return;
        req.setAttribute("blogNotifications",
                notificationDAO.getLatestByUserIdAndTypePrefix(user.getUserId(), "BLOG_", 5));
        req.setAttribute("blogUnreadNotifications",
                notificationDAO.countUnreadByUserIdAndTypePrefix(user.getUserId(), "BLOG_"));
    }

    private void saveFileAttachments(HttpServletRequest req, String postId)
            throws IOException, ServletException {
        String uploadPath = getServletContext().getRealPath(UPLOAD_DIR);
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();
        int count = 0;
        for (Part part : req.getParts()) {
            if (!part.getName().equals("attachments") || part.getSize() == 0 || count >= 5) continue;
            String fileName = part.getSubmittedFileName();
            if (fileName == null || fileName.isEmpty()) continue;
            String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.')) : "";
            String uniqueName = UUID.randomUUID().toString() + ext;
            part.write(uploadPath + File.separator + uniqueName);
            attachmentDAO.save(postId, "/" + UPLOAD_DIR + "/" + uniqueName);
            count++;
        }
    }

    private void saveUrlAttachments(HttpServletRequest req, String postId)
            throws IOException, ServletException {
        int count = 0;
        for (Part part : req.getParts()) {
            if (!part.getName().equals("attachmentUrls")) continue;
            try (var is = part.getInputStream()) {
                String url = new String(is.readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8).trim();
                if (url.isEmpty() || count >= 5) continue;
                attachmentDAO.save(postId, url);
                count++;
            }
        }
    }

    private String getPartAsString(HttpServletRequest req, String fieldName)
            throws IOException, ServletException {
        Part part = req.getPart(fieldName);
        if (part == null) return null;
        try (var is = part.getInputStream()) {
            return new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }

    private String appendError(String redirectUrl, String error) {
        return (redirectUrl.contains("?") ? "&" : "?") + "error=" + error;
    }
>>>>>>> Stashed changes

    private int parseIntParam(String val, int defaultVal) {
        try { return Integer.parseInt(val); }
        catch (Exception e) { return defaultVal; }
    }
}