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
        maxFileSize = 5 * 1024 * 1024, // 5MB mỗi file
        maxRequestSize = 25 * 1024 * 1024 // 25MB toàn request
)
@WebServlet(urlPatterns = {
    "/blog",
    "/blog/detail", // → forward post-detail.jsp
    "/blog/new", // → forward post-form.jsp (tạo mới)
    "/blog/edit", // → forward post-form.jsp (sửa)
    "/blog/create",
    "/blog/update",
    "/blog/delete",
    "/blog/comment/create",
    "/blog/comment/delete",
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
    req.setAttribute("currentURI", "/blog");
    int page = parseIntParam(req.getParameter("page"), 1);
    int pageSize = 10;
    String keyword = req.getParameter("keyword");
    String sort = req.getParameter("sort");

    List<Post> posts = postDAO.getPublicPostsWithPage(page, pageSize, keyword, sort);
    int total = postDAO.getTotalPublicPostCount(keyword);
    int totalPages = (int) Math.ceil((double) total / pageSize);

    req.setAttribute("posts", posts);
    req.setAttribute("currentPage", page);
    req.setAttribute("totalPages", totalPages);
    req.getRequestDispatcher("/view/Blogs/blog.jsp").forward(req, resp);
} else if (uri.endsWith("/blog/create")) {
    req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);

        } else if (uri.endsWith("/blog/detail")) {
            String postId = req.getParameter("postId");
            if (postId == null) {
                resp.sendRedirect(req.getContextPath() + "/blog");
                return;
            }
            Post post = postDAO.getPostById(postId);
            List<Comment> comments = commentDAO.getCommentsByPostId(postId);
            int commentCount = commentDAO.countByPostId(postId);

            req.setAttribute("post", post);
            req.setAttribute("comments", comments);
            req.setAttribute("commentCount", commentCount);
            req.getRequestDispatcher("/view/Blogs/post-detail.jsp").forward(req, resp);
        } else if (uri.endsWith("/blog/edit")) {
    String postId = req.getParameter("postId");
    System.out.println("DEBUG edit - postId: " + postId);
    
    if (postId == null) {
        resp.sendRedirect(req.getContextPath() + "/blog");
        return;
    }
    Post post = postDAO.getPostById(postId);
    System.out.println("DEBUG edit - post: " + post);
    
    if (post == null) {
        resp.sendRedirect(req.getContextPath() + "/blog");
        return;
    }

    String userId = getSessionUserId(req);
    User sessionUser = (User) req.getSession(false).getAttribute("user");
    System.out.println("DEBUG edit - userId: " + userId);
    System.out.println("DEBUG edit - sessionUser: " + sessionUser);

    if (userId == null
            || (!post.getUserCreated().getUserId().equals(userId)
            && !sessionUser.getRole().name().equals("SYSTEM_ADMIN"))) {
        System.out.println("DEBUG edit - redirect vì không có quyền");
        resp.sendRedirect(req.getContextPath() + "/blog");
        return;
    }

    List<PostAttachment> attachments = attachmentDAO.getByPostId(postId);
    req.setAttribute("post", post);
    req.setAttribute("existingAttachments", attachments);
    System.out.println("DEBUG edit - forwarding to post-form.jsp");
    req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
       } else if (uri.endsWith("/blog/new")) {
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
            handleDeletePost(req, resp, userId);
        } else if (uri.endsWith("/blog/comment/create")) {
            handleCreateComment(req, resp, userId);
        } else if (uri.endsWith("/blog/comment/delete")) {
            handleDeleteComment(req, resp, userId);
        } else if (uri.endsWith("/blog/approve")) {
    handleApprovePost(req, resp, userId);
} else if (uri.endsWith("/blog/reject")) {
    handleRejectPost(req, resp, userId);
    }
    }
    // ===== POST HANDLERS =====
    private void handleCreatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException, ServletException {
        String title = getPartAsString(req, "title");
        String content = getPartAsString(req, "content");

        if (title == null || title.trim().isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập tiêu đề!");
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
            return;
        }
        if (content == null || content.trim().isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập nội dung bài đăng!");
            req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
            return;
        }

        String postId = UUID.randomUUID().toString();
        boolean ok = postDAO.createPost(postId, userId, title.trim(), content.trim());

        if (ok) {
            saveFileAttachments(req, resp, postId);
            saveUrlAttachments(req, postId);
        }
        resp.sendRedirect(req.getContextPath() + "/blog" + (ok ? "" : "?error=create_failed"));
    }

    private void handleUpdatePost(HttpServletRequest req, HttpServletResponse resp, String userId)
        throws IOException, ServletException {
    String postId  = getPartAsString(req, "postId");
    String title   = getPartAsString(req, "title");
    String content = getPartAsString(req, "content");

    if (postId == null || title == null || title.trim().isEmpty()
            || content == null || content.trim().isEmpty()) {
        req.setAttribute("error", "Vui lòng nhập đầy đủ thông tin!");
        req.getRequestDispatcher("/view/Blogs/post-form.jsp").forward(req, resp);
        return;
    }

    boolean ok = postDAO.updatePost(postId, title.trim(), content.trim(), userId);

    if (ok) {
        // Lấy danh sách ID ảnh cũ được giữ lại
        List<String> keepIds = new ArrayList<>();
        Collection<Part> parts = req.getParts();
        for (Part part : parts) {
            if (part.getName().equals("keepAttachmentIds")) {
                try (var is = part.getInputStream()) {
                    String id = new String(is.readAllBytes(),
                            java.nio.charset.StandardCharsets.UTF_8).trim();
                    if (!id.isEmpty()) keepIds.add(id);
                }
            }
        }
        // Xoá những ảnh không nằm trong keepIds
        attachmentDAO.deleteExcept(postId, keepIds);

        // Lưu ảnh mới
        saveFileAttachments(req, resp, postId);
        saveUrlAttachments(req, postId);
    }
    resp.sendRedirect(req.getContextPath() + "/blog" + (ok ? "" : "?error=unauthorized"));
}

// Helper: đọc text field từ multipart request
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

    private void handleDeletePost(HttpServletRequest req, HttpServletResponse resp, String userId)
            throws IOException {
        String postId = req.getParameter("postId");
        if (postId == null) {
            resp.sendRedirect(req.getContextPath() + "/blogs?error=invalid");
            return;
        }
        // Xóa hết comment trước rồi mới xóa post
        commentDAO.deleteAllByPostId(postId);
        boolean ok = postDAO.deletePost(postId);
        resp.sendRedirect(req.getContextPath() + "/blog" + (ok ? "" : "?error=unauthorized"));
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

        return null;
    }

    private int parseIntParam(String val, int defaultVal) {
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return defaultVal;
        }

    }
    // Lưu file upload vào disk và DB

    private void saveFileAttachments(HttpServletRequest req, HttpServletResponse resp, String postId)
            throws IOException, ServletException {

        String uploadPath = getServletContext().getRealPath(UPLOAD_DIR);
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        Collection<Part> parts = req.getParts();
        int count = 0;
        for (Part part : parts) {
            if (!part.getName().equals("attachments")) {
                continue;
            }
            if (part.getSize() == 0) {
                continue;
            }
            if (count >= 5) {
                break;
            }

            // Lấy tên file gốc
            String fileName = part.getSubmittedFileName();
            if (fileName == null || fileName.isEmpty()) {
                continue;
            }

            // Tạo tên file unique tránh trùng
            String ext = fileName.contains(".")
                    ? fileName.substring(fileName.lastIndexOf('.'))
                    : "";
            String uniqueName = UUID.randomUUID().toString() + ext;

            // Lưu file vào disk
            part.write(uploadPath + File.separator + uniqueName);

            // Lưu URL vào DB
            String url = "/" + UPLOAD_DIR + "/" + uniqueName;
            attachmentDAO.save(postId, url);
            count++;
        }
    }

// Lưu URL attachment vào DB
    private void saveUrlAttachments(HttpServletRequest req, String postId)
            throws IOException, ServletException {

        Collection<Part> parts = req.getParts();
        int count = 0;
        for (Part part : parts) {
            if (!part.getName().equals("attachmentUrls")) {
                continue;
            }
            try (var is = part.getInputStream()) {
                String url = new String(is.readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8).trim();
                if (url.isEmpty()) {
                    continue;
                }
                if (count >= 5) {
                    break;
                }
                attachmentDAO.save(postId, url);
                count++;
            }
        }
    }
    private void handleApprovePost(HttpServletRequest req, HttpServletResponse resp, String userId)
        throws IOException {
    User sessionUser = (User) req.getSession(false).getAttribute("user");
    if (sessionUser == null || !sessionUser.getRole().name().equals("SYSTEM_ADMIN")) {
        resp.sendRedirect(req.getContextPath() + "/blog"); return;
    }
    String postId = req.getParameter("postId");
    String back   = req.getParameter("back");
    postDAO.approvePost(postId);
    resp.sendRedirect(req.getContextPath() + (back != null ? back : "/admin/blog"));
}

private void handleRejectPost(HttpServletRequest req, HttpServletResponse resp, String userId)
        throws IOException {
    User sessionUser = (User) req.getSession(false).getAttribute("user");
    if (sessionUser == null || !sessionUser.getRole().name().equals("SYSTEM_ADMIN")) {
        resp.sendRedirect(req.getContextPath() + "/blog"); return;
    }
    String postId = req.getParameter("postId");
    String back   = req.getParameter("back");
    postDAO.rejectPost(postId);
    resp.sendRedirect(req.getContextPath() + (back != null ? back : "/admin/blog"));
}
}
