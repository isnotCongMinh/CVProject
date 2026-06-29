package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostAttachmentDAO;
import dal.blog.PostDAO;
import dal.NotificationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.Comment;
import model.Post;
import model.PostAttachment;
import model.User;

@MultipartConfig(
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 25 * 1024 * 1024
)
@WebServlet(urlPatterns = {
    "/admin/blog",
    "/admin/blog/detail",
    "/admin/blog/form",
    "/blog/approve",
    "/blog/reject"
})
public class AdminBlogControllers extends HttpServlet {

    private final PostDAO postDAO = new PostDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final PostAttachmentDAO attachmentDAO = new PostAttachmentDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private static final String UPLOAD_DIR = "uploads/posts";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        String uri = req.getRequestURI();

        if (uri.endsWith("/admin/blog")) {
            String statusFilter = req.getParameter("status");
            String keyword      = req.getParameter("keyword");
            String sort         = req.getParameter("sort");
            String mine         = req.getParameter("mine");
            User admin          = getSessionUser(req);
            if ("1".equals(mine)) {
                statusFilter = null;
            }
            String ownerId      = "1".equals(mine) && admin != null ? admin.getUserId() : null;
            List<Post> posts = postDAO.getAllPostsWithFilter(statusFilter, keyword, sort, ownerId);
            setNotificationAttributes(req, admin);
            req.setAttribute("posts", posts);
            req.getRequestDispatcher("/view/admin/blog-management.jsp").forward(req, resp);

        } else if (uri.endsWith("/admin/blog/detail")) {
            String postId = req.getParameter("postId");
            if (postId == null) { resp.sendRedirect(req.getContextPath() + "/admin/blog"); return; }
            Post post = postDAO.getPostById(postId);
            if (post == null) { resp.sendRedirect(req.getContextPath() + "/admin/blog"); return; }
            List<Comment> comments = commentDAO.getCommentsByPostId(postId);
            int commentCount = commentDAO.countByPostId(postId);
            req.setAttribute("post", post);
            req.setAttribute("comments", comments);
            req.setAttribute("commentCount", commentCount);
            req.getRequestDispatcher("/view/admin/blog-detail.jsp").forward(req, resp);
        } else if (uri.endsWith("/admin/blog/form")) {
            String postId = req.getParameter("postId");
            if (postId != null && !postId.isBlank()) {
                Post post = postDAO.getPostById(postId);
                if (post == null) { resp.sendRedirect(req.getContextPath() + "/admin/blog"); return; }
                List<PostAttachment> attachments = attachmentDAO.getByPostId(postId);
                req.setAttribute("post", post);
                req.setAttribute("existingAttachments", attachments);
            }
            req.getRequestDispatcher("/view/admin/blog-form.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User admin = getSessionUser(req);
        if (!isAdmin(admin)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        String uri    = req.getRequestURI();

        if (uri.endsWith("/admin/blog/form")) {
            handleSavePost(req, resp, admin);
            return;
        }

        String postId = req.getParameter("postId");
        String back   = req.getParameter("back");
        String redirectUrl = (back != null && !back.isBlank()) ? back : "/admin/blog";
        if (postId == null) { resp.sendRedirect(req.getContextPath() + redirectUrl); return; }

        Post post = postDAO.getPostById(postId);
        if (uri.endsWith("/blog/approve")) {
            if (postDAO.approvePost(postId)) {
                notifyPostOwner(post, admin, "BLOG_APPROVED", "Bai viet da duoc duyet",
                        "Admin da duyet bai viet cua ban.", "/blog/detail?postId=" + postId);
            }
        } else if (uri.endsWith("/blog/reject")) {
            if (postDAO.rejectPost(postId)) {
                notifyPostOwner(post, admin, "BLOG_REJECTED", "Bai viet bi tu choi",
                        "Admin da tu choi bai viet cua ban.", "/blog?mine=1");
            }
        } else if (uri.endsWith("/admin/blog")) {
            if (postDAO.deletePost(postId)) {
                notifyPostOwner(post, admin, "BLOG_DELETED", "Bai viet da bi xoa",
                        "Admin da xoa bai viet cua ban.", "/blog?mine=1");
            }
        }
        resp.sendRedirect(req.getContextPath() + redirectUrl);
    }

    private void handleSavePost(HttpServletRequest req, HttpServletResponse resp, User admin)
            throws ServletException, IOException {
        String postId = getPartAsString(req, "postId");
        String title = getPartAsString(req, "title");
        String content = getPartAsString(req, "content");

        if (title == null || title.trim().isEmpty()
                || content == null || content.trim().isEmpty()) {
            req.setAttribute("error", "Vui long nhap day du thong tin!");
            req.getRequestDispatcher("/view/admin/blog-form.jsp").forward(req, resp);
            return;
        }

        boolean ok;
        String savedPostId;
        Post originalPost = null;
        if (postId != null && !postId.isBlank()) {
            savedPostId = postId;
            originalPost = postDAO.getPostById(savedPostId);
            ok = postDAO.updatePostAdmin(savedPostId, title.trim(), content.trim());
            if (ok) {
                List<String> keepIds = new ArrayList<>();
                for (Part part : req.getParts()) {
                    if (part.getName().equals("keepAttachmentIds")) {
                        try (var is = part.getInputStream()) {
                            String id = new String(is.readAllBytes(),
                                    java.nio.charset.StandardCharsets.UTF_8).trim();
                            if (!id.isEmpty()) keepIds.add(id);
                        }
                    }
                }
                attachmentDAO.deleteExcept(savedPostId, keepIds);
            }
        } else {
            savedPostId = UUID.randomUUID().toString();
            ok = postDAO.createPost(savedPostId, admin.getUserId(), title.trim(), content.trim());
        }

        if (ok) {
            saveFileAttachments(req, savedPostId);
            saveUrlAttachments(req, savedPostId);
            postDAO.approvePost(savedPostId);
            if (originalPost != null) {
                notifyPostOwner(originalPost, admin, "BLOG_UPDATED", "Bai viet da duoc cap nhat",
                        "Admin da cap nhat bai viet cua ban.", "/blog/detail?postId=" + savedPostId);
            }
            resp.sendRedirect(req.getContextPath() + "/admin/blog/detail?postId=" + savedPostId);
        } else {
            resp.sendRedirect(req.getContextPath() + "/admin/blog?error=save_failed");
        }
    }

    private boolean isAdmin(HttpServletRequest req) {
        return isAdmin(getSessionUser(req));
    }

    private User getSessionUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        Object user = session.getAttribute("user");
        return (user instanceof User) ? (User) user : null;
    }

    private boolean isAdmin(User user) {
        return user != null
                && user.getRole() != null
                && user.getRole().name().equals("SYSTEM_ADMIN");
    }

    private void notifyPostOwner(Post post, User admin, String type, String title,
            String message, String actionUrl) {
        if (post == null || post.getUserCreated() == null
                || post.getUserCreated().getUserId() == null || admin == null) {
            return;
        }
        if (post.getUserCreated().getUserId().equals(admin.getUserId())) {
            return;
        }
        notificationDAO.createNotification(
                post.getUserCreated().getUserId(),
                admin.getUserId(),
                type,
                title,
                message,
                actionUrl
        );
    }

    private void setNotificationAttributes(HttpServletRequest req, User user) {
        if (user == null || user.getUserId() == null) return;
        req.setAttribute("blogNotifications",
                notificationDAO.getLatestByUserIdAndTypePrefix(user.getUserId(), "BLOG_", 5));
        req.setAttribute("blogUnreadNotifications",
                notificationDAO.countUnreadByUserIdAndTypePrefix(user.getUserId(), "BLOG_"));
    }

    private String getPartAsString(HttpServletRequest req, String fieldName)
            throws IOException, ServletException {
        Part part = req.getPart(fieldName);
        if (part == null) return null;
        try (var is = part.getInputStream()) {
            return new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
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
}
