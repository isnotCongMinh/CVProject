package controllers.user;

import dal.user.UserDAO;
import enums.Role;
import enums.UserStatus;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.User;

@WebServlet(name = "UnbanUserController", urlPatterns = {"/admin/unbanUser"})
public class UnbanUserController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        UserDAO dao = new UserDAO();
        User target = id == null || id.isBlank() ? null : dao.getUserById(id);
        if (target == null || target.getRole() == Role.SYSTEM_ADMIN) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Account cannot be unbanned");
            return;
        }

        if (!dao.updateUserStatus(id, UserStatus.ACTIVE)) {
            response.sendError(HttpServletResponse.SC_CONFLICT,
                    "Account status was not updated");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/admin/account");
    }
}
