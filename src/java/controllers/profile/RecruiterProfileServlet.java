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
import utils.TimeAgoUtil;

@WebServlet(name = "RecruiterProfileServlet", urlPatterns = {"/recruiter/profile"})
public class RecruiterProfileServlet extends HttpServlet {

    private static final String LOGIN_URL = "/view/authentication/login.jsp";
    private static final String HOME_URL = "/view/homepage/home-page.jsp";
    private static final String PROFILE_URL = "/view/recruiter/recruiterProfile.jsp";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        Object sessionUserObject = session.getAttribute("user");

        if (!(sessionUserObject instanceof User)) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        User sessionUser = (User) sessionUserObject;

        if (sessionUser.getRole() != Role.RECRUITER) {
            response.sendRedirect(request.getContextPath() + HOME_URL);
            return;
        }

        String userId = sessionUser.getUserId();

        if (userId == null || userId.trim().isEmpty()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        UserDAO userDAO = new UserDAO();
        User profileUser = userDAO.getUserById(userId);

        if (profileUser == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        request.setAttribute("profileUser", profileUser);
        request.setAttribute("currentUser", profileUser);
        request.setAttribute("isOwnProfile", true);
        request.setAttribute("lastActiveText", TimeAgoUtil.formatLastActive(profileUser.getLastLoginAt(), true));
        request.setAttribute("accountStatusText", formatUserStatus(profileUser.getStatus()));
        request.setAttribute("accountCreatedText", formatDate(profileUser.getCreatedAt()));
        request.setAttribute("accountUpdatedText", formatDate(profileUser.getUpdatedAt()));
        request.getRequestDispatcher(PROFILE_URL).forward(request, response);
    }

    private String formatDate(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "Chưa cập nhật";
        }

        return dateTime.format(DATE_FORMATTER);
    }

    private String formatUserStatus(UserStatus status) {

        if (status == null) {
            return "--";
        }

        switch (status) {
            case ACTIVE:
                return "Hoạt động";
            case INACTIVE:
                return "Không hoạt động";
            case PENDING:
                return "Chờ kích hoạt";
            default:
                return status.name();
        }
    }

}
