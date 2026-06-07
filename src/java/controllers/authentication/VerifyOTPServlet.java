package controllers.authentication;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "VerifyOTPServlet", urlPatterns = {"/VerifyOTPServlet"})
public class VerifyOTPServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(
                "/view/authentication/verifyOTP.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String inputOTP
                = request.getParameter("otp");

        HttpSession session
                = request.getSession(false);

        Long otpTime
                = (Long) session.getAttribute("otpTime");

        if (otpTime == null
                || System.currentTimeMillis() - otpTime > 5 * 60 * 1000) {

            request.setAttribute(
                    "error",
                    "Mã xác thực đã hết hạn");

            request.getRequestDispatcher(
                    "/view/authentication/verifyOTP.jsp")
                    .forward(request, response);

            return;
        }

        String sessionOTP
                = (String) session.getAttribute("otp");

        if (sessionOTP != null
                && sessionOTP.equals(inputOTP)) {

            session.setAttribute(
                    "otpVerified", true);

            response.sendRedirect(
                    request.getContextPath() + "/reset");

        } else {

            request.setAttribute(
                    "error",
                    "Mã xác nhận không đúng");

            request.getRequestDispatcher(
                    "/view/authentication/verifyOTP.jsp")
                    .forward(request, response);
        }

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
