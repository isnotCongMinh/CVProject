package controllers.authentication;

import dal.UserDAO;
import enums.Role;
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

        String roleString = request.getParameter("role");

        Role role = Role.valueOf(roleString);

        UserDAO userDAO = new UserDAO();

        User user = userDAO.login(email, password, role);

        // LOGIN SUCCESS
        if (user != null) {

            HttpSession session = request.getSession();

            session.setAttribute("user", user);

            if (role == Role.CANDIDATE) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/view/homepage/home-page.jsp"
                );

            } else if (role == Role.RECRUITER) {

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

            if (role == Role.CANDIDATE) {

                request.getRequestDispatcher(
                        "/view/authentication/candidate-login.jsp"
                ).forward(request, response);

            } else if (role == Role.RECRUITER) {

                request.getRequestDispatcher(
                        "/view/authentication/recruiter-login.jsp"
                ).forward(request, response);
            }
        }
    }
}