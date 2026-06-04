package controllers.authentication;

import dal.UserDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.ValidationUtils;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        if (!ValidationUtils.isValidFullName(fullName)) {
            request.setAttribute(
                    "error",
                    "Full name must contain at least 3 characters and no number!"
            );

            forwardToRegisterPage(role, request, response);
            return;
        };

        if (!ValidationUtils.isValidUsername(username)) {

            request.setAttribute(
                    "error",
                    "Username must be 4-20 characters and contain only letters, numbers or underscore!"
            );

            forwardToRegisterPage(role, request, response);
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {

            request.setAttribute(
                    "error",
                    "Invalid email format!"
            );

            forwardToRegisterPage(role, request, response);
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {

            request.setAttribute(
                    "error",
                    "Password must be at least 8 characters and contain uppercase, lowercase letters, numbers!"
            );

            forwardToRegisterPage(role, request, response);
            return;
        }

        UserDAO userDAO = new UserDAO();
        if (userDAO.isEmailExist(email)) {
            request.setAttribute("error", "Email already exists!");

            if (role.equals("CANDIDATE")) {
                request.getRequestDispatcher("/view/authentication/candidate-register.jsp")
                        .forward(request, response);
            } else if (role.equals("RECRUITER")) {
                request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
                        .forward(request, response);
            }

            return;
        }
        boolean success = userDAO.register(
                username,
                fullName,
                email,
                password,
                role
        );

        if (success) {

            response.sendRedirect(request.getContextPath() + "/view/authentication/login.jsp");

        } else {

            request.setAttribute("error", "Register failed!");

            if (role.equals("CANDIDATE")) {
                request.getRequestDispatcher("/view/authentication/candidate-register.jsp")
                        .forward(request, response);
            } else if (role.equals("RECRUITER")) {
                request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
                        .forward(request, response);
            }
        }
    }

    private void forwardToRegisterPage(
            String role,
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        if (role.equals("CANDIDATE")) {

            request.getRequestDispatcher(
                    "/view/authentication/candidate-register.jsp")
                    .forward(request, response);

        } else {

            request.getRequestDispatcher(
                    "/view/authentication/recruiter-register.jsp")
                    .forward(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
