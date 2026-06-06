package controllers.profile;

import dal.UserDAO;
import enums.Role;
import enums.UserStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import model.User;

@WebServlet(name = "AdminProfileServlet", urlPatterns = {"/admin/profile"})
public class AdminProfileServlet extends HttpServlet {

    private static final DateTimeFormatter DATE_TIME_FORMATTER
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || !(session.getAttribute("user") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User sessionUser = (User) session.getAttribute("user");

        if (sessionUser.getRole() != Role.SYSTEM_ADMIN) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User adminUser = userDAO.getUserById(sessionUser.getUserId());

        if (adminUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (adminUser.getRole() != Role.SYSTEM_ADMIN) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        request.setAttribute("adminUser", adminUser);
        request.setAttribute("profileUser", adminUser);
        request.setAttribute("roleText", formatRole(adminUser.getRole()));
        request.setAttribute("statusText", formatStatus(adminUser.getStatus()));
        request.setAttribute("statusClass", getStatusClass(adminUser.getStatus()));
        request.setAttribute("createdAtText", formatDateTime(adminUser.getCreatedAt()));
        request.setAttribute("updatedAtText", formatDateTime(adminUser.getUpdatedAt()));
        request.setAttribute("securePasswordText", "Đã được bảo mật");

        request.getRequestDispatcher("/view/admin/adminProfile.jsp")
                .forward(request, response);
    }

    private String formatRole(Role role) {
        if (role == Role.SYSTEM_ADMIN) {
            return "Quản trị viên hệ thống";
        }

        if (role == null) {
            return "Chưa cập nhật";
        }

        return role.name();
    }

    private String formatStatus(UserStatus status) {
        if (status == null) {
            return "Chưa cập nhật";
        }

        switch (status) {
            case ACTIVE:
                return "Hoạt động";
            case INACTIVE:
                return "Không hoạt động";
            case PENDING:
                return "Chờ kích hoạt";
            case BANNED:
                return "Bị khóa";
            default:
                return status.name();
        }
    }

    private String getStatusClass(UserStatus status) {
        if (status == UserStatus.ACTIVE) {
            return "admin-status-active";
        }

        if (status == UserStatus.BANNED) {
            return "admin-status-danger";
        }

        return "admin-status-neutral";
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "Chưa cập nhật";
        }

        return dateTime.format(DATE_TIME_FORMATTER);
    }
}
