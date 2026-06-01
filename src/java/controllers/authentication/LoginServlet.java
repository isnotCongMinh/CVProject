package controllers.authentication;

import dal.CompanyDAO;
import dal.UserDAO;
import enums.CompanyStatus;
import enums.Role;
import enums.UserStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Company;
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
        CompanyDAO companyDAO = new CompanyDAO();

        User user = userDAO.login(email, password);

        // LOGIN SUCCESS
        if (user != null) {

            HttpSession session = request.getSession();

            userDAO.updateLastLogin(user.getUserId());
            user = userDAO.getUserById(user.getUserId());

            session.setAttribute("user", user);

            Role role = user.getRole();
            UserStatus status = user.getStatus();

            if (role == Role.RECRUITER) {
                Company company = companyDAO.getCompanyByUserID(user.getUserId());

                if (company == null) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/view/info/company-info.jsp"
                    );

                    return;
                }
                if (company.getStatus() == CompanyStatus.PENDING) {
                    response.sendRedirect(
                            request.getContextPath()
                            + "/view/info/waiting-approval.jsp"
                    );
                    return;
                }

                if (company.getStatus() == CompanyStatus.APPROVED) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/view/homepage/home-page.jsp"
                    );
                    return;
                }

                if (company.getStatus() == CompanyStatus.REJECTED) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/view/info/company-info.jsp"
                    );
                    return;
                }

            }

            if (role == Role.SYSTEM_ADMIN) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/view/admin/sidebar.jsp"
                );
                return;
            }
            if (user.getStatus() == UserStatus.BANNED) {

                request.setAttribute(
                        "error",
                        "Your account has been banned."
                );

                request.getRequestDispatcher(
                        "/view/authentication/login.jsp"
                ).forward(request, response);

                return;
            }
            response.sendRedirect(request.getContextPath());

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
