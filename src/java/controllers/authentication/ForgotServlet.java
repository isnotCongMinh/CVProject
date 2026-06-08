/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.authentication;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import dal.UserDAO;
import jakarta.servlet.http.HttpSession;
import utils.EmailTemplateUtil;
import utils.MailUtil;

@WebServlet(name = "ForgotServlet", urlPatterns = {"/forgot"})
public class ForgotServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(
                "/view/authentication/forgot.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserDAO userDAO = new UserDAO();
        String email = request.getParameter("email");

        if (!userDAO.isEmailExist(email)) {
            request.setAttribute("error", "Email không tồn tại");
            request.getRequestDispatcher("/view/authentication/forgot.jsp")
                    .forward(request, response);
            return;
        }
        String otp = String.valueOf(
                (int) (Math.random() * 900000) + 100000);
        // lưu email để reset
        HttpSession session = request.getSession();
        session.setAttribute("resetEmail", email);
        session.setAttribute("otp", otp);
        session.setAttribute(
                "otpTime",
                System.currentTimeMillis());
        session.setAttribute(
                "lastResendTime",
                System.currentTimeMillis());
        String subject = "Password Reset Verification";

        String content
                = "Hãy nhập mã xác minh: "
                + otp;

        MailUtil.sendEmail(email, "Xác minh đặt lại mật khẩu", EmailTemplateUtil.forgotPasswordOtp(otp));
        response.sendRedirect(
                request.getContextPath() + "/VerifyOTPServlet");
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
