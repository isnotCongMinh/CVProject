package controllers.blog;

import dal.blog.CommentDAO;
import dal.blog.PostDAO;
import dal.NotificationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.Comment;
import model.Post;
import model.User;

@MultipartConfig(
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 25 * 1024 * 1024
)
@WebServlet(urlPatterns = {
    "/admin/blog",
    "/admin/blog/detail",
    "/blog/approve",
    "/blog/reject"
})
public class AdminBlogControllers extends HttpServlet {

    private final PostDAO postDAO = new PostDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        String uri = req.getRequestURI();

        if (uri.endsWith("/admin/blog")) {
            String statusFilter = req.getParameter("status");
            String keyword      = req.getParameter("keyword");
            String sort         = req.getParameter("sort");
            List<Post> posts = postDAO.getAllPostsWithFilter(statusFilter, keyword, sort);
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
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User admin = getSessionUser(req);
        if (!isAdmin(admin)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        String uri    = req.getRequestURI();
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
}
