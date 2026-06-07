package controllers.profile;

import dal.UserDAO;
import enums.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.User;

@WebServlet(name = "AdminChangePasswordServlet", urlPatterns = {"/admin/change-password"})
public class AdminChangePasswordServlet extends HttpServlet {

    private static final String LOGIN_URL = "/login";
    private static final String HOME_URL = "/home";
    private static final String CHANGE_PASSWORD_URL = "/view/admin/change-password.jsp";
    private static final int MIN_PASSWORD_LENGTH = 10;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User sessionUser = getAdminFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        User currentUser = userDAO.getUserById(sessionUser.getUserId());

        if (currentUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        forwardToForm(request, response, currentUser, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User sessionUser = getAdminFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        User currentUser = userDAO.getUserById(sessionUser.getUserId());

        if (currentUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        String errorMessage = validatePasswordInput(currentPassword, newPassword, confirmPassword);

        if (errorMessage != null) {
            forwardToForm(request, response, currentUser, errorMessage, null);
            return;
        }

        List<String> passwordErrors = validateNewPassword(newPassword);
        boolean passwordsMismatch = !newPassword.equals(confirmPassword);

        if (!passwordErrors.isEmpty() || passwordsMismatch) {
            forwardToForm(request, response, currentUser,
                    passwordsMismatch ? "Mật khẩu mới và xác nhận mật khẩu không khớp." : null,
                    null,
                    passwordErrors);
            return;
        }

        if (!userDAO.isCurrentPasswordCorrect(sessionUser.getUserId(), currentPassword)) {
            forwardToForm(request, response, currentUser, "Mật khẩu hiện tại không đúng.", null);
            return;
        }

        if (!userDAO.updatePassword(sessionUser.getUserId(), newPassword)) {
            forwardToForm(request, response, currentUser,
                    "Không thể cập nhật mật khẩu. Vui lòng thử lại.", null);
            return;
        }

        User refreshedUser = userDAO.getUserById(sessionUser.getUserId());
        if (refreshedUser != null) {
            request.getSession().setAttribute("user", refreshedUser);
            currentUser = refreshedUser;
        }

        forwardToForm(request, response, currentUser, null, "Đổi mật khẩu thành công.");
    }

    private User getAdminFromSession(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return null;
        }

        Object sessionUserObject = session.getAttribute("user");

        if (!(sessionUserObject instanceof User)) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return null;
        }

        User sessionUser = (User) sessionUserObject;

        if (sessionUser.getRole() != Role.SYSTEM_ADMIN) {
            response.sendRedirect(request.getContextPath() + HOME_URL);
            return null;
        }

        if (sessionUser.getUserId() == null || sessionUser.getUserId().trim().isEmpty()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return null;
        }

        return sessionUser;
    }

    private String validatePasswordInput(String currentPassword, String newPassword, String confirmPassword) {

        if (isEmpty(currentPassword) || isEmpty(newPassword) || isEmpty(confirmPassword)) {
            return "Vui lòng nhập đầy đủ thông tin.";
        }

        return null;
    }

    private List<String> validateNewPassword(String newPassword) {

        List<String> passwordErrors = new ArrayList<>();

        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            passwordErrors.add("Mật khẩu admin phải có tối thiểu " + MIN_PASSWORD_LENGTH + " ký tự.");
        }

        if (newPassword == null || !newPassword.matches(".*[A-Z].*")) {
            passwordErrors.add("Mật khẩu admin phải có ít nhất 1 chữ hoa.");
        }

        if (newPassword == null || !newPassword.matches(".*[a-z].*")) {
            passwordErrors.add("Mật khẩu admin phải có ít nhất 1 chữ thường.");
        }

        if (newPassword == null || !newPassword.matches(".*\\d.*")) {
            passwordErrors.add("Mật khẩu admin phải có ít nhất 1 số.");
        }

        if (newPassword == null || !newPassword.matches(".*[^A-Za-z0-9\\s].*")) {
            passwordErrors.add("Mật khẩu admin phải có ít nhất 1 ký tự đặc biệt.");
        }

        return passwordErrors;
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void forwardToForm(HttpServletRequest request, HttpServletResponse response, User currentUser,
            String errorMessage, String successMessage)
            throws ServletException, IOException {

        forwardToForm(request, response, currentUser, errorMessage, successMessage, null);
    }

    private void forwardToForm(HttpServletRequest request, HttpServletResponse response, User currentUser,
            String errorMessage, String successMessage, List<String> passwordErrors)
            throws ServletException, IOException {

        request.setAttribute("currentUser", currentUser);
        request.setAttribute("adminUser", currentUser);

        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
        }

        if (successMessage != null) {
            request.setAttribute("successMessage", successMessage);
        }

        if (passwordErrors != null && !passwordErrors.isEmpty()) {
            request.setAttribute("passwordErrors", passwordErrors);
        }

        request.getRequestDispatcher(CHANGE_PASSWORD_URL).forward(request, response);
    }
}
