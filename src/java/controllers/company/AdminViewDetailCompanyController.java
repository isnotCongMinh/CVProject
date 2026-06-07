package controllers.company;

import dal.company.CompanyDAO;
import dal.user.UserDAO;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Company;
import model.User;

@WebServlet(urlPatterns = {"/admin/company"})
public class AdminViewDetailCompanyController extends HttpServlet {
    
    private final String URL_FE = "/view/admin/company-detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            if (id == null || id.trim().isEmpty()) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Không tìm thấy công ty cần xem.");
                return;
            }

            CompanyDAO companyDAO = new CompanyDAO();
            Company company = companyDAO.getDetailCompany(id.trim());
            if (company == null || company.getCompanyId() == null) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Công ty không tồn tại.");
                return;
            }
            
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserById(company.getUserCreated());
            if (user == null) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Không tìm thấy người đại diện của công ty.");
                return;
            }

            request.setAttribute("company", company);
            request.setAttribute("user", user);
            
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "The system error. Please try again!");      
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
