package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostAttachmentDAO;
import dal.blog.PostDAO;
import dal.NotificationDAO;
import dal.company.CompanyDAO;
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
import model.Company;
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
    "/recruiter/blog",
    "/recruiter/blog/detail",
    "/recruiter/blog/form"
})
public class RecruiterBlogControllers extends HttpServlet {

    private final PostDAO postDAO = new PostDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final PostAttachmentDAO attachmentDAO = new PostAttachmentDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();
    private static final String UPLOAD_DIR = "uploads/posts";
    private final CompanyDAO companyDAO = new CompanyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User sessionUser = getSessionUser(req);
        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String uri = req.getRequestURI();
        if (uri.endsWith("/recruiter/blog")) {
            handleList(req, resp, sessionUser);
        } else if (uri.endsWith("/recruiter/blog/detail")) {
            handleDetail(req, resp, sessionUser);
        } else if (uri.endsWith("/recruiter/blog/form")) {
            handleForm(req, resp, sessionUser);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User sessionUser = getSessionUser(req);
        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (!req.getRequestURI().endsWith("/recruiter/blog/form")) {
            return;
        }

        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            handleDelete(req, resp, sessionUser);
            return;
        }

        handleSave(req, resp, sessionUser);
    }

    private void handleList(HttpServletRequest req, HttpServletResponse resp, User sessionUser)
            throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        String sort = req.getParameter("sort");
        String mine = req.getParameter("mine");
        int page = parseIntParam(req.getParameter("page"), 1);
        int pageSize = 10;
        setNotificationAttributes(req, sessionUser);
        setCompanyLockAttributes(req, sessionUser);
        List<Post> posts;
        int total;
        if ("1".equals(mine)) {
            posts = postDAO.getPostsByUserIdWithPage(sessionUser.getUserId(), page, pageSize, keyword, sort);
            total = postDAO.countPostsByUserId(sessionUser.getUserId(), keyword);
        } else {
            posts = postDAO.getPublicPostsWithPage(page, pageSize, keyword, sort);
            total = postDAO.getTotalPublicPostCount(keyword);
        }

        int totalPages = (int) Math.ceil((double) total / pageSize);
        req.setAttribute("posts", posts);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("mine", mine);
        req.getRequestDispatcher("/view/recruiter/blog-list.jsp").forward(req, resp);
    }

    private void handleDetail(HttpServletRequest req, HttpServletResponse resp, User sessionUser)
            throws ServletException, IOException {
        setNotificationAttributes(req, sessionUser);
        setCompanyLockAttributes(req, sessionUser);
        String postId = req.getParameter("postId");
        if (postId == null) {
            resp.sendRedirect(req.getContextPath() + "/recruiter/blog");
            return;
        }

        Post post = postDAO.getPostById(postId);
        if (!canViewPost(post, sessionUser)) {
            denyPostAccess(req, resp);
            return;
        }

        List<Comment> comments = commentDAO.getCommentsByPostId(postId);
        int commentCount = commentDAO.countByPostId(postId);
        req.setAttribute("post", post);
        req.setAttribute("comments", comments);
        req.setAttribute("commentCount", commentCount);
        req.getRequestDispatcher("/view/recruiter/blog-detail.jsp").forward(req, resp);
    }

    private void handleForm(HttpServletRequest req, HttpServletResponse resp, User sessionUser)
            throws ServletException, IOException {
        setNotificationAttributes(req, sessionUser);
        setCompanyLockAttributes(req, sessionUser);

        if (isCompanyLocked(sessionUser)) {
            req.setAttribute("type", "error");
            req.setAttribute("mess", "Công ty của bạn đã bị khóa, không thể đăng bài.");
            req.setAttribute("href", req.getContextPath() + "/recruiter/blog");
            req.getRequestDispatcher("/view/common/notify.jsp").forward(req, resp);
            return;
        }
        String postId = req.getParameter("postId");
        if (postId != null) {
            Post post = postDAO.getPostById(postId);
            if (!isOwner(post, sessionUser)) {
                denyPostAccess(req, resp);
                return;
            }
            List<PostAttachment> attachments = attachmentDAO.getByPostId(postId);
            req.setAttribute("post", post);
            req.setAttribute("existingAttachments", attachments);
        }
        req.getRequestDispatcher("/view/recruiter/blog-form.jsp").forward(req, resp);
    }

    private void handleSave(HttpServletRequest req, HttpServletResponse resp, User sessionUser)
            throws ServletException, IOException {
        if (isCompanyLocked(sessionUser)) {
            req.setAttribute("type", "error");
            req.setAttribute("mess", "Công ty của bạn đã bị khóa, không thể đăng bài.");
            req.setAttribute("href", req.getContextPath() + "/recruiter/blog");
            req.getRequestDispatcher("/view/common/notify.jsp").forward(req, resp);
            return;
        }
        String postId = getPartAsString(req, "postId");
        String title = getPartAsString(req, "title");
        String content = getPartAsString(req, "content");
        String validationError = BlogPackageValidation.getPostError(title, content);
        if (validationError != null) {
            req.setAttribute("error", validationError);
            req.setAttribute("formTitle", title);
            req.setAttribute("formContent", content);
            if (!isBlank(postId)) {
                Post existing = postDAO.getPostById(postId);
                if (isOwner(existing, sessionUser)) {
                    req.setAttribute("post", existing);
                    req.setAttribute("existingAttachments",
                            attachmentDAO.getByPostId(postId));
                }
            }
            setNotificationAttributes(req, sessionUser);
            setCompanyLockAttributes(req, sessionUser);
            req.getRequestDispatcher("/view/recruiter/blog-form.jsp").forward(req, resp);
            return;
        }

        String normalizedTitle = BlogPackageValidation.normalize(title);
        String normalizedContent = BlogPackageValidation.normalize(content);
        boolean ok;
        String redirectPostId;
        if (!isBlank(postId)) {
            Post existing = postDAO.getPostById(postId);
            if (!isOwner(existing, sessionUser)) {
                denyPostAccess(req, resp);
                return;
            }

            redirectPostId = postId;
            ok = postDAO.updatePost(postId, normalizedTitle,
                    normalizedContent, sessionUser.getUserId());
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
                notifyAdminsPostSubmitted(sessionUser, postId, normalizedTitle, true);
            }
        } else {
            redirectPostId = UUID.randomUUID().toString();
            ok = postDAO.createPost(redirectPostId, sessionUser.getUserId(),
                    normalizedTitle, normalizedContent);
            if (ok) {
                saveAttachments(req, redirectPostId);
                notifyAdminsPostSubmitted(sessionUser, redirectPostId, normalizedTitle, false);
            }
        }

        if (ok) {
            resp.sendRedirect(req.getContextPath() + "/recruiter/blog/detail?postId=" + redirectPostId);
        } else {
            resp.sendRedirect(req.getContextPath() + "/recruiter/blog?error=failed");
        }
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp, User sessionUser)
            throws IOException, ServletException {
        if (isCompanyLocked(sessionUser)) {
            req.setAttribute("type", "error");
            req.setAttribute("mess", "Công ty của bạn đã bị khóa, bạn không thể chỉnh sửa hoặc xóa bài đăng.");
            req.setAttribute("href", req.getContextPath() + "/recruiter/blog?mine=1");
            req.getRequestDispatcher("/view/public/notify.jsp").forward(req, resp);
            return;
        }
        String postId = req.getParameter("postId");
        Post post = postDAO.getPostById(postId);
        if (!isOwner(post, sessionUser)) {
            denyPostAccess(req, resp);
            return;
        }
        boolean deleted = postDAO.deletePost(postId);
        if (deleted) {
            deleteSubmittedNotifications(postId);
        }
        resp.sendRedirect(req.getContextPath() + "/recruiter/blog?mine=1"
                + (deleted ? "" : "&error=failed"));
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
                req.getContextPath() + "/recruiter/blog?mine=1");
    }

    private boolean canViewPost(Post post, User user) {
        if (post == null) {
            return false;
        }
        if (post.getStatus() == PostStatus.APPROVE) {
            return true;
        }
        return isOwner(post, user);
    }

    private boolean isOwner(Post post, User user) {
        return post != null
                && user != null
                && post.getUserCreated() != null
                && user.getUserId() != null
                && user.getUserId().equals(post.getUserCreated().getUserId());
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

    private void notifyAdminsPostSubmitted(User author, String postId, String postTitle,
            boolean resubmitted) {
        if (author == null || author.getUserId() == null || postId == null) {
            return;
        }
        String authorName = author.getFullName() == null || author.getFullName().isBlank()
                ? "Một nhà tuyển dụng" : author.getFullName();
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

    private void saveAttachments(HttpServletRequest req, String postId)
            throws IOException, ServletException {
        int remaining = PostAttachmentValidation.MAX_ATTACHMENTS
                - attachmentDAO.countByPostId(postId);
        if (remaining <= 0) return;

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
            if (attachmentDAO.save(postId, "/" + UPLOAD_DIR + "/" + uniqueName)) remaining--;
        }

        for (Part part : req.getParts()) {
            if (!part.getName().equals("attachmentUrls") || remaining <= 0) {
                continue;
            }
            try (var is = part.getInputStream()) {
                String rawUrl = new String(is.readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8);
                String url = PostAttachmentValidation.normalizeRemoteImageUrl(rawUrl);
                if (url != null && attachmentDAO.save(postId, url)) remaining--;
            }
        }
    }

    private Company getRecruiterCompany(User user) {
        if (user == null || user.getUserId() == null) {
            return null;
        }

        return companyDAO.getDetailCompanyByUserId(user.getUserId());
    }

    private boolean isCompanyLocked(User user) {
        Company company = getRecruiterCompany(user);

        if (company == null || company.getStatus() == null) {
            return false;
        }

        return company.getStatus().toString().equalsIgnoreCase("LOCKED");
    }

    private void setCompanyLockAttributes(HttpServletRequest req, User user) {
        Company company = getRecruiterCompany(user);

        boolean locked = false;

        if (company != null && company.getStatus() != null) {
            locked = company.getStatus().toString().equalsIgnoreCase("LOCKED");
        }

        req.setAttribute("company", company);
        req.setAttribute("locked", locked);
    }

    private boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }

    private int parseIntParam(String val, int defaultVal) {
        try {
            return Math.max(1, Integer.parseInt(val));
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
