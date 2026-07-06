package controllers.notification;

import dal.NotificationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;

@WebServlet(urlPatterns = {"/notification/read", "/admin/noti-list", "/recruiter/noti-list"})
public class NotificationController extends HttpServlet {

    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getSessionUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String path = req.getServletPath();
        if ("/admin/noti-list".equals(path) || "/recruiter/noti-list".equals(path)) {
            req.setAttribute("notifications", notificationDAO.getByUserId(user.getUserId()));
            int unreadNotifications = notificationDAO.countUnreadByUserId(user.getUserId());
            req.setAttribute("unreadNotifications", unreadNotifications);
            req.setAttribute("sidebarUnreadNotifications", unreadNotifications);
            req.setAttribute("activeMenu", "notifications");
            req.getRequestDispatcher("/view/notification/noti-list.jsp").forward(req, resp);
            return;
        }

        long notificationId = parseLong(req.getParameter("id"), -1);
        String actionUrl = notificationId > 0
                ? notificationDAO.markAsReadAndGetActionUrl(notificationId, user.getUserId())
                : null;
        if (actionUrl == null || actionUrl.isBlank() || !actionUrl.startsWith("/")) {
            actionUrl = getDefaultUrl(user);
        }
        actionUrl = normalizeBlogActionUrl(actionUrl, user);
        resp.sendRedirect(req.getContextPath() + actionUrl);
    }

    private String getDefaultUrl(User user) {
        if (user != null && user.getRole() != null) {
            String role = user.getRole().name();
            if ("SYSTEM_ADMIN".equals(role)) return "/admin/blog";
            if ("RECRUITER".equals(role)) return "/recruiter/blog";
        }
        return "/blog";
    }

    private String normalizeBlogActionUrl(String actionUrl, User user) {
        if (actionUrl == null || user == null || user.getRole() == null) {
            return actionUrl;
        }
        if (!actionUrl.startsWith("/blog/detail")) {
            return actionUrl;
        }

        String suffix = actionUrl.substring("/blog/detail".length());
        String role = user.getRole().name();
        if ("SYSTEM_ADMIN".equals(role)) {
            return "/admin/blog/detail" + suffix;
        }
        if ("RECRUITER".equals(role)) {
            return "/recruiter/blog/detail" + suffix;
        }
        return actionUrl;
    }

    private User getSessionUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        Object user = session.getAttribute("user");
        return (user instanceof User) ? (User) user : null;
    }

    private long parseLong(String value, long defaultValue) {
        try {
            return Long.parseLong(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
