package controllers.authentication;

import dal.company.CompanyDAO;

import dal.LoginHistoryDAO;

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

        HttpSession session = request.getSession(false);

        if (session != null) {

            String error = (String) session.getAttribute("error");

            if (error != null) {
                request.setAttribute("error", error);
                session.removeAttribute("error");
            }

            String success = (String) session.getAttribute("success");

            if (success != null) {
                request.setAttribute("success", success);
                session.removeAttribute("success");
            }
        }

        if ("apply".equals(request.getParameter("required"))) {
            request.setAttribute("type", "error");
            request.setAttribute(
                    "mess",
                    "Bạn phải đăng nhập để ứng tuyển."
            );
        }

        request.getRequestDispatcher(
                "/view/authentication/login.jsp"
        ).forward(request, response);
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
            LoginHistoryDAO loginHistoryDAO = new LoginHistoryDAO();

            loginHistoryDAO.insertLoginHistory(
                    user.getUserId(),
                    user.getEmail(),
                    user.getRole().toString(),
                    request.getRemoteAddr(),
                    request.getHeader("User-Agent"),
                    "SUCCESS"
            );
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

            HttpSession oldSession
                    = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session
                    = request.getSession(true);
            userDAO.updateLastLogin(user.getUserId());
            user = userDAO.getUserById(user.getUserId());

            session.setAttribute("user", user);

            role = user.getRole();

            if (role == Role.RECRUITER) {

                // User bị khóa
                if (user.getStatus() == UserStatus.BANNED) {

                    request.setAttribute(
                            "error",
                            "Tài khoản của bạn đã bị khóa."
                    );

                    request.getRequestDispatcher(
                            "/view/authentication/login.jsp"
                    ).forward(request, response);

                    return;
                }

                Company company = companyDAO.getCompanyByUserID(
                        user.getUserId()
                );

                if (company == null) {

                    request.setAttribute("type", "error");

                    request.setAttribute(
                            "mess",
                            "Bạn chưa đăng ký thông tin công ty. Vui lòng hoàn tất hồ sơ doanh nghiệp."
                    );

                    request.setAttribute(
                            "href",
                            request.getContextPath() + "/company-register"
                    );

                    request.getRequestDispatcher(
                            "/view/public/notify.jsp"
                    ).forward(request, response);

                    return;
                }

                session.setAttribute(
                        "company",
                        company
                );

                // Công ty đang chờ duyệt
                if (company.getStatus() == CompanyStatus.PENDING) {

                    session.invalidate();

                    HttpSession newSession
                            = request.getSession(true);

                    newSession.setAttribute(
                            "error",
                            "Công ty của bạn đang chờ quản trị viên phê duyệt."
                    );

                    response.sendRedirect(
                            request.getContextPath() + "/login"
                    );

                    return;
                }

                // Công ty bị từ chối -> cho sửa lại
                if (company.getStatus() == CompanyStatus.REJECTED) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/resubmit-company"
                    );

                    return;
                }

                // Công ty bị khóa
//                if (company != null
//                        && company.getStatus()
//                        == CompanyStatus.LOCKED) {
//
//                    request.setAttribute(
//                            "company",
//                            company);
//
//                    request.getRequestDispatcher(
//                            "/view/admin/company-banned.jsp")
//                            .forward(
//                                    request,
//                                    response);
//
//                    return;
//                }               
                // APPROVED
                response.sendRedirect(
                        request.getContextPath()
                        + "/recruiter/dashboard"
                );

                return;
            }
            if (role == Role.SYSTEM_ADMIN) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/dashboard"
                );
                return;
            }

            response.sendRedirect(request.getContextPath());

        } // LOGIN FAILED
        else {
            LoginHistoryDAO loginHistoryDAO = new LoginHistoryDAO();

            loginHistoryDAO.insertLoginHistory(
                    null,
                    email,
                    null,
                    request.getRemoteAddr(),
                    request.getHeader("User-Agent"),
                    "FAILED"
            );
            request.setAttribute(
                    "error",
                    "Sai tài khoản hoặc mật khẩu!"
            );

            request.getRequestDispatcher(
                    "/view/authentication/login.jsp"
            ).forward(request, response);

        }

    }
}
