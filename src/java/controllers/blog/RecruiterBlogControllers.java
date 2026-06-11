package controllers.blog;

import dal.blog.PostDAO;
import model.Post;
import model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = { "/recruiter/blog" })
public class RecruiterBlogControllers extends HttpServlet {

    private final PostDAO postDAO = new PostDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User sessionUser = getSessionUser(req);
        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login"); return;
        }
        String keyword = req.getParameter("keyword");
        String sort    = req.getParameter("sort");
        String mine    = req.getParameter("mine");
        int page       = parseIntParam(req.getParameter("page"), 1);
        int pageSize   = 10;

        List<Post> posts;
        int total;

        if ("1".equals(mine)) {
            posts = postDAO.getPostsByUserId(sessionUser.getUserId(), keyword, sort);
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
        req.getRequestDispatcher("/view/recruiter/blog-management.jsp").forward(req, resp);
    }

    private User getSessionUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        Object user = session.getAttribute("user");
        return (user instanceof User) ? (User) user : null;
    }

    private int parseIntParam(String val, int defaultVal) {
        try { return Integer.parseInt(val); } catch (Exception e) { return defaultVal; }
    }
}