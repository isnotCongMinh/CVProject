package controllers.user;

import dal.user.UserDAO;
import enums.Role;
import enums.UserStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;

@WebServlet(name = "BanUserController", urlPatterns = {"/admin/banUser"})
public class BanUserController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = session != null
                && session.getAttribute("user") instanceof User
                ? (User) session.getAttribute("user") : null;
        String id = request.getParameter("id");
        UserDAO dao = new UserDAO();
        User target = id == null || id.isBlank() ? null : dao.getUserById(id);

        if (currentUser == null || target == null
                || id.equals(currentUser.getUserId())
                || target.getRole() == Role.SYSTEM_ADMIN) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Account cannot be banned");
            return;
        }

        if (!dao.updateUserStatus(id, UserStatus.BANNED)) {
            response.sendError(HttpServletResponse.SC_CONFLICT,
                    "Account status was not updated");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/admin/account");
    }
}
