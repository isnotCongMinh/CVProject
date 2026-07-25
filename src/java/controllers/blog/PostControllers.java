package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostAttachmentDAO;
import dal.blog.PostDAO;
import dal.NotificationDAO;
import enums.NotificationType;
import enums.PostStatus;
import filters.AccessDeniedUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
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
import filters.PostAuthorizationPolicy;

@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 30 * 1024 * 1024
)
@WebServlet(urlPatterns = {
    "/blog",
    "/blog/detail",
    "/blog/new",
    "/blog/edit",
    "/blog/create",
    "/blog/update",
    "/blog/delete",
    "/blog/comment/create",
    "/blog/comment/delete"
})
public class PostControllers extends HttpServlet {

    private final PostDAO postDAO = new PostDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final PostAttachmentDAO attachmentDAO = new PostAttachmentDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();
    private static final String UPLOAD_DIR = "uploads/posts";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();

        if (uri.endsWith("/blog")) {
            handleList(req, resp);
        } else if (uri.endsWith("/blog/detail")) {
            handleDetail(req, resp);
        } else if (uri.endsWith("/blog/edit")) {
            handleEdit(req, resp);
        } else if (uri.endsWith("/blog/new") || uri.endsWith("/blog/create")) {
            if (getSessionUser(req) == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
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
            handleDeletePost(req, resp);
        } else if (uri.endsWith("/blog/comment/create")) {
            handleCreateComment(req, resp, userId);
        } else if (uri.endsWith("/blog/comment/delete")) {
            handleDeleteComment(req, resp, userId);
        }
    }

    private void handleList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int page = parseIntParam(req.getParameter("page"), 1);
        int pageSize = 10;
        String keyword = req.getParameter("keyword");
        String sort = req.getParameter("sort");
        String mine = req.getParameter("mine");
        User sessionUser = getSessionUser(req);
        setNotificationAttributes(req, sessionUser);

        List<Post> posts;
        int total;
        if ("1".equals(mine) && sessionUser != null) {
            posts = postDAO.getPostsByUserIdWithPage(sessionUser.getUserId(), page, pageSize, keyword, sort);
            total = postDAO.countPostsByUserId(sessionUser.getUserId(), keyword);
        } else {
            mine = null;
            posts = postDAO.getPublicPostsWithPage(page, pageSize, keyword, sort);
            total = postDAO.getTotalPublicPostCount(keyword);
        }

        int totalPages = (int) Math.ceil((double) total / pageSize);
        req.setAttribute("posts", posts);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("mine", mine);
        req.getRequestDispatcher("/view/Blogs/blog.jsp").forward(req, resp);
    }

    private void handleDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String postId = req.getParameter("postId");
        if (postId == null) {
            resp.sendRedirect(req.getContextPath() + "/blog");
            return;
        }

        Post post = postDAO.getPostById(postId);
        if (post == null) {
            resp.sendRedirect(req.getContextPath() + "/blog");
            return;
        }
        if (!canViewPost(post, getSessionUser(req))) {
            denyPostAccess(req, resp);
            return;
        }

        List<Comment> comments = commentDAO.getCommentsByPostId(postId);
        int commentCount = commentDAO.countByPostId(postId);
        req.setAttribute("post", post);
        req.setAttribute("comments", comments);
        req.setAttribute("commentCount", commentCount);
        req.getRequestDispatcher("/view/Blogs/post-detail.jsp").forward(req, resp);
    }

    private void handleEdit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String postId = req.getParameter("postId");
        if (postId == null) {
            resp.sendRedirect(req.getContextPath() + "/blog");
            return;
        }

        Post post = postDAO.getPostById(postId);
        if (!isPostOwner(post, getSessionUser(req))) {
            denyPostAccess(req, resp);
            return;
        }

        List<PostAttachment> attachments = attachmentDAO.getByPostId(postId);
        req.setAttribute("post", post);
        req.setAttribute("existingAttachments", attachments);
        req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
    }

    private void handleCreatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException, ServletException {
        String title = getPartAsString(req, "title");
        String content = getPartAsString(req, "content");
        String back = getPartAsString(req, "back");
        String validationError = BlogPackageValidation.getPostError(title, content);
        if (validationError != null) {
            req.setAttribute("error", validationError);
            req.setAttribute("formTitle", title);
            req.setAttribute("formContent", content);
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
            return;
        }

        String normalizedTitle = BlogPackageValidation.normalize(title);
        String normalizedContent = BlogPackageValidation.normalize(content);
        String postId = UUID.randomUUID().toString();
        boolean ok = postDAO.createPost(postId, userId, normalizedTitle, normalizedContent);
        if (ok) {
            saveAttachments(req, postId);
            notifyAdminsPostSubmitted(getSessionUser(req), postId, normalizedTitle, false);
        }

        String redirectUrl = !isBlank(back) ? back : "/blog";
        resp.sendRedirect(req.getContextPath() + redirectUrl + (ok ? "" : "?error=create_failed"));
    }

    private void handleUpdatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException, ServletException {
        String postId = getPartAsString(req, "postId");
        String title = getPartAsString(req, "title");
        String content = getPartAsString(req, "content");
        String back = getPartAsString(req, "back");
        String redirectUrl = !isBlank(back) ? back : "/blog";

        String validationError = BlogPackageValidation.getPostError(title, content);
        if (isBlank(postId) || validationError != null) {
            req.setAttribute("error", isBlank(postId)
                    ? "Dữ liệu bài viết không hợp lệ."
                    : validationError);
            req.setAttribute("formTitle", title);
            req.setAttribute("formContent", content);
            if (!isBlank(postId)) {
                Post existingPost = postDAO.getPostById(postId);
                if (isPostOwner(existingPost, getSessionUser(req))) {
                    req.setAttribute("post", existingPost);
                    req.setAttribute("existingAttachments",
                            attachmentDAO.getByPostId(postId));
                }
            }
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
            return;
        }

        String normalizedTitle = BlogPackageValidation.normalize(title);
        String normalizedContent = BlogPackageValidation.normalize(content);
        User sessionUser = getSessionUser(req);
        Post existing = postDAO.getPostById(postId);
        if (!isPostOwner(existing, sessionUser)) {
            denyPostAccess(req, resp);
            return;
        }

        boolean ok = isAdmin(sessionUser)
                ? postDAO.updatePostAdmin(postId, normalizedTitle, normalizedContent, userId)
                : postDAO.updatePost(postId, normalizedTitle, normalizedContent, userId);
        if (ok) {
            List<String> keepIds = new ArrayList<>();
            for (Part part : req.getParts()) {
                if (part.getName().equals("keepAttachmentIds")) {
                    try (var is = part.getInputStream()) {
                        String id = new String(is.readAllBytes(),
                                java.nio.charset.StandardCharsets.UTF_8).trim();
                        if (!id.isEmpty()) {
                            keepIds.add(id);
                        }
                    }
                }
            }
            attachmentDAO.deleteExcept(postId, keepIds);
            saveAttachments(req, postId);
            if (!isAdmin(sessionUser)) {
                notifyAdminsPostSubmitted(sessionUser, postId, normalizedTitle, true);
            }
        }
        resp.sendRedirect(req.getContextPath() + redirectUrl + (ok ? "" : "?error=update_failed"));
    }

    private void handleDeletePost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String postId = req.getParameter("postId");
        String back = req.getParameter("back");
        String redirectUrl = !isBlank(back) ? back : "/blog";
        if (isBlank(postId)) {
            resp.sendRedirect(req.getContextPath() + redirectUrl + "?error=invalid");
            return;
        }

        Post post = postDAO.getPostById(postId);
        User sessionUser = getSessionUser(req);
        if (!canManagePost(post, sessionUser)) {
            denyPostAccess(req, resp);
            return;
        }
        boolean ok = postDAO.deletePost(postId);
        if (ok) {
            deleteSubmittedNotifications(postId);
        }
        if (ok && isAdmin(sessionUser)) {
            notifyPostOwner(post, sessionUser, NotificationType.BLOG_DELETED, "Bài viết đã bị xóa",
                    "Admin đã xóa bài viết của bạn.", getBlogListUrlForUser(
                            post.getUserCreated() != null
                            ? post.getUserCreated().getUserId() : null));
        }
        resp.sendRedirect(req.getContextPath() + redirectUrl + (ok ? "" : "?error=unauthorized"));
    }

    private void handleCreateComment(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String postId = req.getParameter("postId");
        String content = req.getParameter("content");
        String back = req.getParameter("back");
        String redirectUrl = !isBlank(back) ? back : "/blog/detail?postId=" + postId;
        if (isBlank(postId)) {
            resp.sendRedirect(req.getContextPath() + "/blog?error=invalid");
            return;
        }
        String validationError = BlogPackageValidation.getCommentError(content);
        if (validationError != null) {
            String errorCode = BlogPackageValidation.normalize(content) == null
                    ? "invalid" : "comment_too_long";
            resp.sendRedirect(req.getContextPath() + redirectUrl
                    + appendError(redirectUrl, errorCode));
            return;
        }

        Post post = postDAO.getPostById(postId);
        if (post == null) {
            resp.sendRedirect(req.getContextPath() + "/blog?error=invalid");
            return;
        }
        if (post.getStatus() != PostStatus.APPROVE) {
            resp.sendRedirect(req.getContextPath() + redirectUrl
                    + appendError(redirectUrl, "post_not_approved"));
            return;
        }

        String commentId = UUID.randomUUID().toString();
        boolean ok = commentDAO.createComment(commentId, postId, userId,
                BlogPackageValidation.normalize(content));
        if (ok && post.getUserCreated() != null
                && post.getUserCreated().getUserId() != null
                && !post.getUserCreated().getUserId().equals(userId)) {
            notificationService.send(
                    post.getUserCreated().getUserId(),
                    userId,
                    NotificationType.BLOG_COMMENT,
                    "Có bình luận mới",
                    "Bạn có 1 bình luận mới trong bài viết.",
                    getBlogDetailUrlForUser(post.getUserCreated().getUserId(), postId)
            );
        }
        if (ok) {
            notifyAdminsOfComment(post, userId);
        }
        resp.sendRedirect(req.getContextPath() + redirectUrl
                + (ok ? "" : appendError(redirectUrl, "comment_failed")));
    }

    private void handleDeleteComment(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String commentId = req.getParameter("commentId");
        String postId = req.getParameter("postId");
        String back = req.getParameter("back");
        String redirectUrl = !isBlank(back) ? back : "/blog/detail?postId=" + postId;
        if (isBlank(commentId) || isBlank(postId)) {
            resp.sendRedirect(req.getContextPath() + "/blog?error=invalid");
            return;
        }

        Comment comment = commentDAO.getCommentById(commentId);
        Post post = postDAO.getPostById(postId);
        User sessionUser = getSessionUser(req);
        boolean ok = canDeleteComment(comment, post, sessionUser)
                && postId.equals(comment.getPostId())
                && commentDAO.deleteComment(commentId);
        if (ok && isAdmin(sessionUser)
                && comment.getUserCreated() != null
                && !comment.getUserCreated().equals(sessionUser.getUserId())) {
            notificationService.send(
                    comment.getUserCreated(),
                    sessionUser.getUserId(),
                    NotificationType.BLOG_COMMENT_ADMIN,
                    "Bình luận đã bị xóa",
                    "Admin đã xóa bình luận của bạn trên một bài viết.",
                    getBlogDetailUrlForUser(comment.getUserCreated(), postId)
            );
        }
        resp.sendRedirect(req.getContextPath() + redirectUrl
                + (ok ? "" : appendError(redirectUrl, "unauthorized")));
    }

    private String getSessionUserId(HttpServletRequest req) {
        User u = getSessionUser(req);
        return u != null ? u.getUserId() : null;
    }

    private User getSessionUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute("user");
        return (user instanceof User) ? (User) user : null;
    }

    private void denyPostAccess(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {
        AccessDeniedUtils.accessDenied(
                req,
                resp,
                "Bạn không có quyền truy cập bài viết này.",
                req.getContextPath() + "/blog?mine=1");
    }

    private boolean canViewPost(Post post, User user) {
        return PostAuthorizationPolicy.canView(post, user);
    }

    private boolean canManagePost(Post post, User user) {
        return PostAuthorizationPolicy.canManage(post, user);
    }

    private boolean isPostOwner(Post post, User user) {
        return PostAuthorizationPolicy.isOwner(post, user);
    }

    private boolean canDeleteComment(Comment comment, Post post, User user) {
        if (comment == null || post == null || user == null) {
            return false;
        }
        if (isAdmin(user)) {
            return true;
        }
        if (user.getUserId() != null && user.getUserId().equals(comment.getUserCreated())) {
            return true;
        }
        return post.getUserCreated() != null
                && user.getUserId() != null
                && user.getUserId().equals(post.getUserCreated().getUserId());
    }

    private boolean isAdmin(User user) {
        return user != null
                && user.getRole() != null
                && user.getRole().name().equals("SYSTEM_ADMIN");
    }

    private void notifyPostOwner(Post post, User sender, NotificationType type, String title,
            String message, String actionUrl) {
        if (post == null || post.getUserCreated() == null
                || post.getUserCreated().getUserId() == null || sender == null) {
            return;
        }
        if (post.getUserCreated().getUserId().equals(sender.getUserId())) {
            return;
        }
        notificationService.send(
                post.getUserCreated().getUserId(),
                sender.getUserId(),
                type,
                title,
                message,
                actionUrl
        );
    }

    private void notifyAdminsOfComment(Post post, String commenterId) {
        if (post == null || commenterId == null) {
            return;
        }
        String ownerId = post.getUserCreated() != null ? post.getUserCreated().getUserId() : null;
        for (String adminId : notificationDAO.getSystemAdminUserIds()) {
            if (adminId == null || adminId.equals(commenterId)) {
                continue;
            }
            if (adminId.equals(ownerId)) {
                continue;
            }
            notificationService.send(
                    adminId,
                    commenterId,
                    NotificationType.BLOG_COMMENT_ADMIN,
                    "Có bình luận mới",
                    "Có 1 bình luận mới trong quản lý cộng đồng.",
                    NotificationRoutes.blogDetail("SYSTEM_ADMIN", post.getPostId())
            );
        }
    }

    private void notifyAdminsPostSubmitted(User author, String postId, String postTitle,
            boolean resubmitted) {
        if (author == null || author.getUserId() == null || postId == null) {
            return;
        }
        String authorName = isBlank(author.getFullName()) ? "Một người dùng" : author.getFullName();
        String message = resubmitted
                ? authorName + " đã cập nhật và gửi duyệt lại bài viết: " + postTitle
                : authorName + " đã đăng bài viết mới: " + postTitle;
        for (String adminId : notificationDAO.getSystemAdminUserIds()) {
            notificationService.send(
                    adminId,
                    author.getUserId(),
                    NotificationType.BLOG_SUBMITTED,
                    "Bài viết chờ duyệt",
                    message,
                    NotificationRoutes.blogDetail("SYSTEM_ADMIN", postId)
            );
        }
    }

    private void deleteSubmittedNotifications(String postId) {
        notificationDAO.deleteByTypeAndActionUrl(
                NotificationType.BLOG_SUBMITTED.name(),
                NotificationRoutes.blogDetail("SYSTEM_ADMIN", postId)
        );
    }

    private String getBlogDetailUrlForUser(String userId, String postId) {
        String role = notificationDAO.getUserRoleName(userId);
        return NotificationRoutes.blogDetail(role, postId);
    }

    private String getBlogListUrlForUser(String userId) {
        String role = notificationDAO.getUserRoleName(userId);
        return NotificationRoutes.blogList(role);
    }

    private void setNotificationAttributes(HttpServletRequest req, User user) {
        if (user == null || user.getUserId() == null) {
            return;
        }
        req.setAttribute("headerNotifications",
                notificationDAO.getLatestByUserId(user.getUserId(), 5));
        req.setAttribute("headerUnreadNotifications",
                notificationDAO.countUnreadByUserId(user.getUserId()));
    }

    private void saveAttachments(HttpServletRequest req, String postId)
            throws IOException, ServletException {
        int remaining = PostAttachmentValidation.MAX_ATTACHMENTS
                - attachmentDAO.countByPostId(postId);
        if (remaining <= 0) {
            return;
        }

        String uploadPath = getServletContext().getRealPath(UPLOAD_DIR);
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        for (Part part : req.getParts()) {
            if (!part.getName().equals("attachments") || remaining <= 0
                    || !PostAttachmentValidation.isValidImage(part)) {
                continue;
            }
            String ext = PostAttachmentValidation.getAllowedExtension(part.getSubmittedFileName());
            String uniqueName = UUID.randomUUID().toString() + ext;
            part.write(uploadPath + File.separator + uniqueName);
            if (attachmentDAO.save(postId, "/" + UPLOAD_DIR + "/" + uniqueName)) {
                remaining--;
            }
        }

        for (Part part : req.getParts()) {
            if (!part.getName().equals("attachmentUrls") || remaining <= 0) {
                continue;
            }
            try (var is = part.getInputStream()) {
                String rawUrl = new String(is.readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8);
                String url = PostAttachmentValidation.normalizeRemoteImageUrl(rawUrl);
                if (url != null && attachmentDAO.save(postId, url)) {
                    remaining--;
                }
            }
        }
    }

    private String getPartAsString(HttpServletRequest req, String fieldName)
            throws IOException, ServletException {
        Part part = req.getPart(fieldName);
        if (part == null) {
            return null;
        }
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

    private int parseIntParam(String val, int defaultVal) {
        try {
            return Math.max(1, Integer.parseInt(val));
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
