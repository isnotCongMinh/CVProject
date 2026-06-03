

package controllers.company;

import dal.company.CompanyDAO;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Company;
import model.User;

@WebServlet(urlPatterns = {"/recruiter/detail-companies"})
public class RecruiterCompanyDetailController extends HttpServlet {
    
    private final String URL_FE = "/view/company/RecruiterCompanyDetail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            
            String userId = "";
            User user = (User)request.getSession().getAttribute("user");
            if (user == null || !user.getRole().getValue().equalsIgnoreCase("recruiter")) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này"); 
                request.setAttribute("href", request.getContextPath() + "/logout");
            } else {
                userId = user.getUserId();
            }
            
            CompanyDAO companyDAO = new CompanyDAO();
            Company company = companyDAO.getDetailCompanyByUserId(userId);
            request.setAttribute("company", company);
            


        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "Hệ thống lỗi. Vui lòng thử lại sau.");      
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }
}

