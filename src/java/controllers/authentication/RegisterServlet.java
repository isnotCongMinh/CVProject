package controllers.authentication;

import dal.UserDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 *
 * @author ADMIN
 */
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

        UserDAO userDAO = new UserDAO();
        if (userDAO.isEmailExist(email)) {
            request.setAttribute("error", "Email already exists!");

            if(role.equals("CANDIDATE")){
                request.getRequestDispatcher("/view/authentication/candidate-register.jsp")
                    .forward(request, response);
            } else if(role.equals("RECRUITER")){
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
            if(role.equals("CANDIDATE")){
                response.sendRedirect(request.getContextPath()+ "/view/authentication/candidate-login.jsp");
            } else if(role.equals("RECRUITER")){
                response.sendRedirect(request.getContextPath()+"/view/authentication/recruiter-login.jsp");
            }
            
        } else {

            request.setAttribute("error", "Register failed!");

            if(role.equals("CANDIDATE")){
                request.getRequestDispatcher("/view/authentication/candidate-register.jsp")
                    .forward(request, response);
            } else if(role.equals("RECRUITER")){
                request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
                    .forward(request, response);
            }
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
