package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostAttachmentDAO;
import dal.blog.PostDAO;
import dal.NotificationDAO;
import enums.NotificationType;
import enums.PostStatus;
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
import service.NotificationService;
import utils.BlogPackageValidation;
import utils.NotificationRoutes;
import utils.PostAttachmentValidation;

@MultipartConfig(
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 30 * 1024 * 1024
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
    private final NotificationService notificationService = new NotificationService();
    private static final String UPLOAD_DIR = "uploads/posts";
    private static final int PAGE_SIZE = 10;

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
            int filteredPostCount = postDAO.countAllPostsWithFilter(
                    statusFilter, keyword, ownerId);
            int totalPages = Math.max(1,
                    (int) Math.ceil((double) filteredPostCount / PAGE_SIZE));
            int currentPage = Math.min(
                    parsePositiveInt(req.getParameter("page"), 1), totalPages);
            List<Post> posts = postDAO.getAllPostsWithFilterAndPage(
                    statusFilter, keyword, sort, ownerId, currentPage, PAGE_SIZE);
            setNotificationAttributes(req, admin);
            req.setAttribute("posts", posts);
            req.setAttribute("currentPage", currentPage);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("pageSize", PAGE_SIZE);
            req.setAttribute("totalPosts",
                    postDAO.countAllPostsWithFilter(null, keyword, ownerId));
            req.setAttribute("pendingCount",
                    postDAO.countAllPostsWithFilter("pending", keyword, ownerId));
            req.setAttribute("approveCount",
                    postDAO.countAllPostsWithFilter("approve", keyword, ownerId));
            req.setAttribute("rejectCount",
                    postDAO.countAllPostsWithFilter("reject", keyword, ownerId));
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
                if (!isPostOwner(post, getSessionUser(req))) {
                    resp.sendRedirect(req.getContextPath() + "/admin/blog/detail?postId=" + postId
                            + "&error=unauthorized");
                    return;
                }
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
            if (post != null && post.getStatus() == PostStatus.PENDING
                    && postDAO.approvePost(postId)) {
                notifyPostOwner(post, admin, NotificationType.BLOG_APPROVED, "Bài viết đã được duyệt",
                        "Admin đã duyệt bài viết của bạn.",
                        getBlogDetailUrlForOwner(post, postId));
            }
        } else if (uri.endsWith("/blog/reject")) {
            if (post != null && post.getStatus() == PostStatus.PENDING
                    && postDAO.rejectPost(postId)) {
                notifyPostOwner(post, admin, NotificationType.BLOG_REJECTED, "Bài viết bị từ chối",
                        "Admin đã từ chối bài viết của bạn.",
                        getBlogDetailUrlForOwner(post, postId));
            }
        } else if (uri.endsWith("/admin/blog")) {
            if (post != null
                    && (post.getStatus() == PostStatus.APPROVE
                        || post.getStatus() == PostStatus.REJECT)
                    && postDAO.deletePost(postId)) {
                deleteSubmittedNotifications(postId);
                notifyPostOwner(post, admin, NotificationType.BLOG_DELETED, "Bài viết đã bị xóa",
                        "Admin đã xóa bài viết của bạn.",
                        getBlogListUrlForOwner(post));
            }
        }
        resp.sendRedirect(req.getContextPath() + redirectUrl);
    }

    private void handleSavePost(HttpServletRequest req, HttpServletResponse resp, User admin)
            throws ServletException, IOException {
        String postId = getPartAsString(req, "postId");
        String title = getPartAsString(req, "title");
        String content = getPartAsString(req, "content");
        Post originalPost = null;

        if (postId != null && !postId.isBlank()) {
            originalPost = postDAO.getPostById(postId);
            if (!isPostOwner(originalPost, admin)) {
                resp.sendRedirect(req.getContextPath() + "/admin/blog/detail?postId=" + postId
                        + "&error=unauthorized");
                return;
            }
        }

        String validationError = BlogPackageValidation.getPostError(title, content);
        if (validationError != null) {
            req.setAttribute("error", validationError);
            req.setAttribute("formTitle", title);
            req.setAttribute("formContent", content);
            if (originalPost != null) {
                req.setAttribute("post", originalPost);
                req.setAttribute("existingAttachments",
                        attachmentDAO.getByPostId(originalPost.getPostId()));
            }
            setNotificationAttributes(req, admin);
            req.getRequestDispatcher("/view/admin/blog-form.jsp").forward(req, resp);
            return;
        }

        String normalizedTitle = BlogPackageValidation.normalize(title);
        String normalizedContent = BlogPackageValidation.normalize(content);
        boolean ok;
        String savedPostId;
        if (postId != null && !postId.isBlank()) {
            savedPostId = postId;
            ok = postDAO.updatePostAdmin(savedPostId, normalizedTitle,
                    normalizedContent, admin.getUserId());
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
            ok = postDAO.createPost(savedPostId, admin.getUserId(),
                    normalizedTitle, normalizedContent);
        }

        if (ok) {
            saveAttachments(req, savedPostId);
            postDAO.approvePost(savedPostId);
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

    private boolean isPostOwner(Post post, User user) {
        return post != null
                && post.getUserCreated() != null
                && user != null
                && user.getUserId() != null
                && user.getUserId().equals(post.getUserCreated().getUserId());
    }

    private void notifyPostOwner(Post post, User admin, NotificationType type, String title,
            String message, String actionUrl) {
        if (post == null || post.getUserCreated() == null
                || post.getUserCreated().getUserId() == null || admin == null) {
            return;
        }
        if (post.getUserCreated().getUserId().equals(admin.getUserId())) {
            return;
        }
        notificationService.send(
                post.getUserCreated().getUserId(),
                admin.getUserId(),
                type,
                title,
                message,
                actionUrl
        );
    }

    private void deleteSubmittedNotifications(String postId) {
        notificationDAO.deleteByTypeAndActionUrl(
                NotificationType.BLOG_SUBMITTED.name(),
                NotificationRoutes.blogDetail("SYSTEM_ADMIN", postId)
        );
    }

    private String getBlogDetailUrlForOwner(Post post, String postId) {
        return getBlogUrlForOwner(post, "/blog/detail?postId=" + postId);
    }

    private String getBlogListUrlForOwner(Post post) {
        return getBlogUrlForOwner(post, "/blog?mine=1");
    }

    private String getBlogUrlForOwner(Post post, String publicUrl) {
        if (post == null || post.getUserCreated() == null) return publicUrl;
        String role = notificationDAO.getUserRoleName(post.getUserCreated().getUserId());
        if (publicUrl.startsWith("/blog/detail?postId=")) {
            return NotificationRoutes.blogDetail(role,
                    publicUrl.substring(publicUrl.indexOf('=') + 1));
        }
        return NotificationRoutes.blogList(role);
    }

    private void setNotificationAttributes(HttpServletRequest req, User user) {
        if (user == null || user.getUserId() == null) return;
        req.setAttribute("headerNotifications",
                notificationDAO.getLatestByUserId(user.getUserId(), 5));
        req.setAttribute("headerUnreadNotifications",
                notificationDAO.countUnreadByUserId(user.getUserId()));
    }

    private String getPartAsString(HttpServletRequest req, String fieldName)
            throws IOException, ServletException {
        Part part = req.getPart(fieldName);
        if (part == null) return null;
        try (var is = part.getInputStream()) {
            return new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private int parsePositiveInt(String value, int defaultValue) {
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private void saveAttachments(HttpServletRequest req, String postId)
            throws IOException, ServletException {
        int remaining = PostAttachmentValidation.MAX_ATTACHMENTS
                - attachmentDAO.countByPostId(postId);
        if (remaining <= 0) return;

        String uploadPath = getServletContext().getRealPath(UPLOAD_DIR);
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();
        for (Part part : req.getParts()) {
            if (!part.getName().equals("attachments") || remaining <= 0
                    || !PostAttachmentValidation.isValidImage(part)) continue;
            String ext = PostAttachmentValidation.getAllowedExtension(part.getSubmittedFileName());
            String uniqueName = UUID.randomUUID().toString() + ext;
            part.write(uploadPath + File.separator + uniqueName);
            if (attachmentDAO.save(postId, "/" + UPLOAD_DIR + "/" + uniqueName)) remaining--;
        }

        for (Part part : req.getParts()) {
            if (!part.getName().equals("attachmentUrls") || remaining <= 0) continue;
            try (var is = part.getInputStream()) {
                String rawUrl = new String(is.readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8);
                String url = PostAttachmentValidation.normalizeRemoteImageUrl(rawUrl);
                if (url != null && attachmentDAO.save(postId, url)) remaining--;
            }
        }
    }
}
