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
import jakarta.servlet.http.HttpSession;
import utils.EmailTemplateUtil;
import utils.MailUtil;

@WebServlet(name = "ResendOTP", urlPatterns = {"/resend-otp"})
public class ResendOTP extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session
                = request.getSession(false);

        Long lastResend
                = (Long) session.getAttribute("lastResendTime");

        if (lastResend != null
                && System.currentTimeMillis() - lastResend < 30000) {

            request.setAttribute(
                    "error",
                    "Vui lòng đợi 30 giây trước khi gửi lại mã");

            request.getRequestDispatcher(
                    "/view/authentication/verifyOTP.jsp")
                    .forward(request, response);

            return;
        }

        // Sinh OTP mới
        String otp = String.valueOf(
                (int) (Math.random() * 900000) + 100000);

        session.setAttribute("otp", otp);
        session.setAttribute(
                "otpTime",
                System.currentTimeMillis());

        session.setAttribute(
                "lastResendTime",
                System.currentTimeMillis());

        String email
                = (String) session.getAttribute("resetEmail");

        MailUtil.sendEmail(
                email,
                "Xác minh đặt lại mật khẩu",
                EmailTemplateUtil.forgotPasswordOtp(otp));

        request.setAttribute(
                "success",
                "Đã gửi mã OTP mới");

        request.getRequestDispatcher(
                "/view/authentication/verifyOTP.jsp")
                .forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
