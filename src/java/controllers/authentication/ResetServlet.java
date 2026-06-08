/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.authentication;

import dal.UserDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.ValidationUtils;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "ResetServlet", urlPatterns = {"/reset"})
public class ResetServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session
                = request.getSession(false);

        Boolean verified
                = (Boolean) session.getAttribute(
                        "otpVerified");

        if (verified == null || !verified) {
            response.sendRedirect(
                    request.getContextPath() + "/forgot");
            return;
        }

        request.getRequestDispatcher(
                "/view/authentication/reset.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("resetEmail") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/forgot");
            return;
        }

        String email
                = (String) session.getAttribute("resetEmail");

        String newPassword
                = request.getParameter("newPassword");

        if (!ValidationUtils.isValidPassword(newPassword)) {

            request.setAttribute("error",
                    "Mật khẩu phải có ít nhất 8 ký tự, "
                    + "bao gồm chữ hoa, chữ thường và số");

            request.getRequestDispatcher(
                    "/view/authentication/reset.jsp")
                    .forward(request, response);

            return;
        }

        UserDAO dao = new UserDAO();

        dao.updatePasswordbyEmail(email, newPassword);

        session.removeAttribute("otp");
        session.removeAttribute("otpVerified");
        session.removeAttribute("resetEmail");

        response.sendRedirect(
                request.getContextPath()
                + "/view/authentication/login.jsp");
    }
}
