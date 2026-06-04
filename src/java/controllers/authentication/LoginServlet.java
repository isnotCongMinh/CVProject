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
import utils.ValidationUtils;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/view/authentication/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");

        String password = request.getParameter("password");

        if (!ValidationUtils.isValidEmail(email)) {

            request.setAttribute(
                    "error",
                    "Sai định dạng email!"
            );

            request.getRequestDispatcher(
                    "/view/authentication/login.jsp")
                    .forward(request, response);

            return;
        }

//        if (!ValidationUtils.isValidPassword(password)) {
//
//            request.setAttribute(
//                    "error",
//                    "Mật khẩu phải dài 8 kí tự, ít nhất 1 chữ!"
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/login.jsp")
//                    .forward(request, response);
//
//            return;
//        }

        UserDAO userDAO = new UserDAO();
        CompanyDAO companyDAO = new CompanyDAO();

        User user = userDAO.login(email, password);

        // LOGIN SUCCESS
        if (user != null) {

            Role role = user.getRole();

            // Admin không bị kiểm tra trạng thái BANNED
            if (role != Role.SYSTEM_ADMIN
                    && user.getStatus() == UserStatus.BANNED) {

                request.setAttribute(
                        "error",
                        "Your account has been banned."
                );

                request.getRequestDispatcher(
                        "/view/authentication/login.jsp"
                ).forward(request, response);

                return;
            }

            HttpSession session = request.getSession();

            userDAO.updateLastLogin(user.getUserId());
            user = userDAO.getUserById(user.getUserId());

            session.setAttribute("user", user);

            role = user.getRole();

            if (role == Role.RECRUITER) {

                Company company = companyDAO.getCompanyByUserID(user.getUserId());
                session.setAttribute("company", company);
                if (company == null) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/view/info/company-info.jsp"
                    );
                    
                    return;
                }
   
                if (company.getStatus() == CompanyStatus.PENDING) {

                    session.setAttribute(
                            "rejectedMessage",
                            "Your company information was rejected. Please update and resubmit."
                    );

                    response.sendRedirect(
                            request.getContextPath()
                            + "/view/info/company-info.jsp"
                    );

                    return;
                }

                if (company.getStatus() == CompanyStatus.APPROVED) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/recruiter/job-list"
                    );

                    return;
                }

                if (company.getStatus() == CompanyStatus.REJECTED) {

                    session.setAttribute(
                            "rejectedMessage",
                            "Your company information was rejected. Please update and resubmit."
                    );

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
                        + "/view/admin/view-list-job.jsp"
                );

                return;
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/view/homepage/home-page.jsp"
            );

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
