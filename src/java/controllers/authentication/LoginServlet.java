package controllers.authentication;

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
import model.User;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");

        String password = request.getParameter("password");

        UserDAO userDAO = new UserDAO();

        User user = userDAO.login(email, password);

        // LOGIN SUCCESS
        if (user != null) {

            Role role = user.getRole();
            UserStatus status = user.getStatus();

            if (role == Role.RECRUITER && status == status.PENDING) {
                request.setAttribute("error","Your recruiter account is waiting for admin approval!");
                request.getRequestDispatcher( "/view/authentication/login.jsp").forward(request, response);
                return;
            }

            HttpSession session = request.getSession();

            session.setAttribute("user", user);

            if (role == Role.SYSTEM_ADMIN) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/view/admin/sidebar.jsp"
                );
            } else {
                response.sendRedirect(
                        request.getContextPath()
                        + "/view/homepage/home-page.jsp"
                );
            }

        } // LOGIN FAILED
        else {

            request.setAttribute(
                    "error",
                    "Invalid email or password!"
            );

            request.getRequestDispatcher(
                    "/view/authentication/login.jsp"
            ).forward(request, response);

        }
    }
}
