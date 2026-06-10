package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostDAO;
import model.Post;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {
    "/admin/blog",
    "/blog/approve",
    "/blog/reject"
})
public class AdminBlogControllers extends HttpServlet {

    private final PostDAO postDAO = new PostDAO();
    private final CommentDAO commentDAO = new CommentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login"); return;
        }
        String statusFilter = req.getParameter("status");
        String keyword      = req.getParameter("keyword");
        String sort         = req.getParameter("sort");
        List<Post> posts = postDAO.getAllPostsWithFilter(statusFilter, keyword, sort);
        req.setAttribute("posts", posts);
        req.getRequestDispatcher("/view/admin/blog-management.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/login"); return;
        }
        String uri    = req.getRequestURI();
        String postId = req.getParameter("postId");
        String back   = req.getParameter("back");
        String redirectUrl = (back != null && !back.isBlank()) ? back : "/admin/blog";

        if (postId == null) {
            resp.sendRedirect(req.getContextPath() + redirectUrl); return;
        }

        if (uri.endsWith("/blog/approve")) {
            postDAO.approvePost(postId);
        } else if (uri.endsWith("/blog/reject")) {
            postDAO.rejectPost(postId);
        } else if (uri.endsWith("/admin/blog")) {
            // delete từ trang admin
            commentDAO.deleteAllByPostId(postId);
            postDAO.deletePost(postId);
        }

        resp.sendRedirect(req.getContextPath() + redirectUrl);
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return false;
        Object user = session.getAttribute("user");
        if (!(user instanceof User)) return false;
        return ((User) user).getRole().name().equals("SYSTEM_ADMIN");
    }
}