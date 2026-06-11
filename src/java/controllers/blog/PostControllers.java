package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostAttachmentDAO;
import dal.blog.PostDAO;
import model.Comment;
import model.Post;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import model.PostAttachment;

@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 25 * 1024 * 1024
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
    private static final String UPLOAD_DIR = "uploads/posts";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();

        if (uri.endsWith("/blog")) {
    int page     = parseIntParam(req.getParameter("page"), 1);
    int pageSize = 10;
    String keyword = req.getParameter("keyword");
    String sort    = req.getParameter("sort");
    List<Post> posts = postDAO.getPublicPostsWithPage(page, pageSize, keyword, sort);
    int total        = postDAO.getTotalPublicPostCount(keyword);
    int totalPages   = (int) Math.ceil((double) total / pageSize);
    req.setAttribute("posts", posts);
    req.setAttribute("currentPage", page);
    req.setAttribute("totalPages", totalPages);
    req.getRequestDispatcher("/view/Blogs/blog.jsp").forward(req, resp);
} else if (uri.endsWith("/blog/detail")) {
            String postId = req.getParameter("postId");
            if (postId == null) { resp.sendRedirect(req.getContextPath() + "/blog"); return; }
            Post post = postDAO.getPostById(postId);
            List<Comment> comments = commentDAO.getCommentsByPostId(postId);
            int commentCount = commentDAO.countByPostId(postId);
            req.setAttribute("post", post);
            req.setAttribute("comments", comments);
            req.setAttribute("commentCount", commentCount);
            req.getRequestDispatcher("/view/Blogs/post-detail.jsp").forward(req, resp);

        } else if (uri.endsWith("/blog/edit")) {
            String postId = req.getParameter("postId");
            if (postId == null) { resp.sendRedirect(req.getContextPath() + "/blog"); return; }
            Post post = postDAO.getPostById(postId);
            if (post == null) { resp.sendRedirect(req.getContextPath() + "/blog"); return; }
            String userId = getSessionUserId(req);
            User sessionUser = getSessionUser(req);
            if (userId == null || (!post.getUserCreated().getUserId().equals(userId)
                    && !sessionUser.getRole().name().equals("SYSTEM_ADMIN"))) {
                resp.sendRedirect(req.getContextPath() + "/blog"); return;
            }
            List<PostAttachment> attachments = attachmentDAO.getByPostId(postId);
            req.setAttribute("post", post);
            req.setAttribute("existingAttachments", attachments);
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);

        } else if (uri.endsWith("/blog/new") || uri.endsWith("/blog/create")) {
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String uri = req.getRequestURI();
        String userId = getSessionUserId(req);
        if (userId == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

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

    // ===== HANDLERS =====

   private void handleCreatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
        throws IOException, ServletException {
    String title   = getPartAsString(req, "title");
    String content = getPartAsString(req, "content");
    String back    = getPartAsString(req, "back"); // ← thêm dòng này
    // ... validate ...
    String postId = UUID.randomUUID().toString();
    boolean ok = postDAO.createPost(postId, userId, title.trim(), content.trim());
    if (ok) {
        saveFileAttachments(req, postId);
        saveUrlAttachments(req, postId);
    }
    // ← sửa redirect
    String redirectUrl = (back != null && !back.isBlank()) ? back : "/blog";
    resp.sendRedirect(req.getContextPath() + redirectUrl + (ok ? "" : "?error=create_failed"));
}

    private void handleUpdatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException, ServletException {
        String postId  = getPartAsString(req, "postId");
        String title   = getPartAsString(req, "title");
        String content = getPartAsString(req, "content");
        String back    = getPartAsString(req, "back");
        if (postId == null || title == null || title.trim().isEmpty()
                || content == null || content.trim().isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ thông tin!");
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp); return;
        }
        boolean ok = postDAO.updatePost(postId, title.trim(), content.trim(), userId);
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
            attachmentDAO.deleteExcept(postId, keepIds);
            saveFileAttachments(req, postId);
            saveUrlAttachments(req, postId);
        }
        String redirectUrl = (back != null && !back.isBlank()) ? back : "/blog";
        resp.sendRedirect(req.getContextPath() + redirectUrl);
    }

    private void handleDeletePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String postId = req.getParameter("postId");
        String back   = req.getParameter("back");
        if (postId == null) { resp.sendRedirect(req.getContextPath() + "/blog?error=invalid"); return; }
        commentDAO.deleteAllByPostId(postId);
        boolean ok = postDAO.deletePost(postId);
        String redirectUrl = (back != null && !back.isBlank()) ? back : "/blog";
        resp.sendRedirect(req.getContextPath() + redirectUrl + (ok ? "" : "?error=unauthorized"));
    }

    private void handleCreateComment(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String postId  = req.getParameter("postId");
        String content = req.getParameter("content");
        if (postId == null || content == null || content.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/blog?error=invalid"); return;
        }
        String commentId = UUID.randomUUID().toString();
        boolean ok = commentDAO.createComment(commentId, postId, userId, content.trim());
        resp.sendRedirect(req.getContextPath() + "/blog/detail?postId=" + postId
                + (ok ? "" : "&error=comment_failed"));
    }

    private void handleDeleteComment(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String commentId = req.getParameter("commentId");
        String postId    = req.getParameter("postId");
        if (commentId == null || postId == null) {
            resp.sendRedirect(req.getContextPath() + "/blog?error=invalid"); return;
        }
        boolean ok = commentDAO.deleteComment(commentId, userId);
        resp.sendRedirect(req.getContextPath() + "/blog/detail?postId=" + postId
                + (ok ? "" : "&error=unauthorized"));
    }

    // ===== HELPERS =====

    private String getSessionUserId(HttpServletRequest req) {
        User u = getSessionUser(req);
        return u != null ? u.getUserId() : null;
    }

    private User getSessionUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        Object user = session.getAttribute("user");
        return (user instanceof User) ? (User) user : null;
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

    private int parseIntParam(String val, int defaultVal) {
        try { return Integer.parseInt(val); } catch (Exception e) { return defaultVal; }
    }
}