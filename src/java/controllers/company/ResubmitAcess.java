package controllers.company;

import dal.token.TokenDAO;
import dal.UserDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Token;
import java.time.LocalDateTime;
import model.User;

@WebServlet(name = "ResubmitAcess", urlPatterns = {"/company-resubmit-access"})
public class ResubmitAcess extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String tokenValue
                = request.getParameter("token");
        TokenDAO tokenDAO
                = new TokenDAO();

        Token token
                = tokenDAO.getToken(tokenValue);

        if (token == null) {

            request.setAttribute(
                    "error",
                    "Liên kết không hợp lệ."
            );

            request.getRequestDispatcher(
                    "/view/authentication/login.jsp"
            ).forward(request, response);

            return;
        }
//        if (token.isUsed()) {
//
//            request.setAttribute(
//                    "error",
//                    "Liên kết này đã được sử dụng."
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/login.jsp"
//            ).forward(request, response);
//
//            return;
//        }
        if (token.getExpiredAt()
                .isBefore(LocalDateTime.now())) {

            request.setAttribute(
                    "error",
                    "Liên kết đã hết hạn."
            );

            request.getRequestDispatcher(
                    "/view/authentication/login.jsp"
            ).forward(request, response);

            return;
        }

        UserDAO userDAO
                = new UserDAO();

        User user
                = userDAO.getUserById(
                        token.getUserId()
                );

        if (user == null) {

            request.setAttribute(
                    "error",
                    "Tài khoản không tồn tại."
            );

            request.getRequestDispatcher(
                    "/view/authentication/login.jsp"
            ).forward(request, response);

            return;
        }
        HttpSession session
                = request.getSession();

        session.setAttribute(
                "user",
                user
        );
        
//        tokenDAO.markUsed(tokenValue);
        
        response.sendRedirect(
                request.getContextPath()
                + "/resubmit-company"
        );
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
