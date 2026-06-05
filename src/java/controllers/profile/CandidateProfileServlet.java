package controllers.profile;

import dal.CandidateDAO;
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
import model.Candidate;
import model.User;
import utils.TimeAgoUtil;

@WebServlet(name = "CandidateProfileServlet", urlPatterns = {"/candidate/profile", "/user-detail"})
public class CandidateProfileServlet extends HttpServlet {

    private static final String LOGIN_URL = "/view/authentication/login.jsp";
    private static final String HOME_URL = "/view/homepage/home-page.jsp";
    private static final String PROFILE_URL = "/view/candidate/candidateProfile.jsp";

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

        if (sessionUser.getRole() != Role.CANDIDATE) {
            response.sendRedirect(request.getContextPath() + HOME_URL);
            return;
        }

        String userId = sessionUser.getUserId();

        if (userId == null || userId.trim().isEmpty()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        CandidateDAO candidateDAO = new CandidateDAO();
        UserDAO userDAO = new UserDAO();

        User profileUser = userDAO.getUserById(userId);

        if (profileUser == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        Candidate candidate = candidateDAO.getCandidateByUserId(userId);

        if (candidate == null) {
            candidate = new Candidate();
            candidate.setUserId(userId);
        }

        boolean isOwnProfile = userId.equals(profileUser.getUserId())
                || (candidate.getUserId() != null && userId.equals(candidate.getUserId()));

        request.setAttribute("isOwnProfile", isOwnProfile);
        request.setAttribute("profileUser", profileUser);
        request.setAttribute("candidate", candidate);
        request.setAttribute("lastActiveText",
                TimeAgoUtil.formatLastActive(profileUser.getLastLoginAt(), isOwnProfile));
        request.setAttribute("accountStatusText", formatUserStatus(profileUser.getStatus()));

        request.getRequestDispatcher(PROFILE_URL).forward(request, response);
    }

    private String formatUserStatus(UserStatus status) {

        if (status == null) {
            return "Hoạt động";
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
}
