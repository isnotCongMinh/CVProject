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

@WebServlet(urlPatterns = {"/notification/read"})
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

        long notificationId = parseLong(req.getParameter("id"), -1);
        String actionUrl = notificationDAO.markAsReadAndGetActionUrl(notificationId, user.getUserId());
        if (actionUrl == null || actionUrl.isBlank() || !actionUrl.startsWith("/")) {
            actionUrl = "/blog";
        }
        resp.sendRedirect(req.getContextPath() + actionUrl);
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
