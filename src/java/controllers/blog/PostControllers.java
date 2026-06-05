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

    return null;
}

    private int parseIntParam(String val, int defaultVal) {
        try { return Integer.parseInt(val); }
        catch (Exception e) { return defaultVal; }
    }
}