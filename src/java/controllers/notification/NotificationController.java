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
import utils.NotificationRoutes;

@WebServlet(urlPatterns = {
    "/notification/read",
    "/notification/read-all",
    "/admin/noti-list",
    "/recruiter/noti-list",
    "/candidate/noti-list"
})
public class NotificationController extends HttpServlet {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getSessionUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String path = req.getServletPath();
        if (isNotificationListPath(path)) {
            int totalNotifications = notificationDAO.countByUserId(user.getUserId());
            int totalPages = Math.max(1,
                    (int) Math.ceil((double) totalNotifications / PAGE_SIZE));
            int currentPage = Math.min(parseInt(req.getParameter("page"), 1), totalPages);

            req.setAttribute("notifications", notificationDAO.getByUserId(
                    user.getUserId(), currentPage, PAGE_SIZE));
            int unreadNotifications = notificationDAO.countUnreadByUserId(user.getUserId());
            req.setAttribute("unreadNotifications", unreadNotifications);
            req.setAttribute("sidebarUnreadNotifications", unreadNotifications);
            req.setAttribute("activeMenu", "notifications");
            req.setAttribute("currentPage", currentPage);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("totalNotifications", totalNotifications);
            req.setAttribute("notificationListUrl", getNotificationListUrl(user));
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
        actionUrl = normalizeActionUrl(actionUrl, user);
        resp.sendRedirect(req.getContextPath() + actionUrl);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        User user = getSessionUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if ("/notification/read-all".equals(req.getServletPath())) {
            notificationDAO.markAllAsRead(user.getUserId());
        }
        resp.sendRedirect(req.getContextPath() + getNotificationListUrl(user));
    }

    private String getDefaultUrl(User user) {
        if (user != null && user.getRole() != null) {
            String role = user.getRole().name();
            if ("SYSTEM_ADMIN".equals(role)) return "/admin/blog";
            if ("RECRUITER".equals(role)) return "/recruiter/blog";
        }
        return "/blog";
    }

    private String getNotificationListUrl(User user) {
        String role = user != null && user.getRole() != null
                ? user.getRole().name() : null;
        return NotificationRoutes.notificationList(role);
    }

    private boolean isNotificationListPath(String path) {
        return "/admin/noti-list".equals(path)
                || "/recruiter/noti-list".equals(path)
                || "/candidate/noti-list".equals(path);
    }

    private String normalizeActionUrl(String actionUrl, User user) {
        if (actionUrl == null || user == null || user.getRole() == null) {
            return actionUrl;
        }

        String role = user.getRole().name();
        if ("RECRUITER".equals(role)
                && ("/packagesRecruiter".equals(actionUrl)
                || actionUrl.startsWith("/packagesRecruiter?"))) {
            return NotificationRoutes.packagePage(role);
        }

        // Legacy blog notifications stored public URLs. Route those URLs to
        // the matching blog area without changing job/company/CV/payment URLs.
        boolean isPublicBlogList = "/blog".equals(actionUrl)
                || actionUrl.startsWith("/blog?");
        boolean isPublicBlogDetail = "/blog/detail".equals(actionUrl)
                || actionUrl.startsWith("/blog/detail?");
        if (!isPublicBlogList && !isPublicBlogDetail) {
            return actionUrl;
        }

        if ("SYSTEM_ADMIN".equals(role)) {
            return "/admin" + actionUrl;
        }
        if ("RECRUITER".equals(role)) {
            return "/recruiter" + actionUrl;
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

    private int parseInt(String value, int defaultValue) {
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
