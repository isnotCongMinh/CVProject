/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.company;

import dal.CompanyDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Company;
import model.User;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "ResubmitCompany", urlPatterns = {"/resubmit-company"})
public class ResubmitCompany extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet ResubmitCompany</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ResubmitCompany at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        User user = (User) session.getAttribute("user");

        CompanyDAO companyDAO = new CompanyDAO();

        Company company
                = companyDAO.getCompanyByUserID(user.getUserId());

        request.setAttribute(
                "company",
                company
        );

        request.getRequestDispatcher(
                "/view/info/resubmit-company-info.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String companyId
                = request.getParameter("companyId");

        String companyName
                = request.getParameter("companyName");

        String taxCode
                = request.getParameter("taxCode");

        String companyEmail
                = request.getParameter("companyEmail");

        String phoneNumber
                = request.getParameter("phoneNumber");

        String companySize
                = request.getParameter("companySize");

        String websiteUrl
                = request.getParameter("websiteUrl");

        String address
                = request.getParameter("address");

        String description
                = request.getParameter("description");

        Company company = new Company();

        company.setCompanyId(companyId);
        company.setCompanyName(companyName);
        company.setTaxCode(taxCode);
        company.setEmail(companyEmail);
        company.setPhoneNumber(phoneNumber);
        company.setCompanySize(companySize);
        company.setWebsiteUrl(websiteUrl);
        company.setAddress(address);
        company.setDescription(description);

        CompanyDAO companyDAO = new CompanyDAO();

        boolean success
                = companyDAO.resubmitCompany(company);

        if (success) {

            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            request.setAttribute("type", "success");

            request.setAttribute(
                    "mess",
                    "Thông tin công ty đã được gửi lại thành công và đang chờ xét duyệt."
            );

            request.setAttribute(
                    "href",
                    request.getContextPath() + "/login"
            );

            request.getRequestDispatcher(
                    "/view/public/notify.jsp"
            ).forward(request, response);

            return;

        } else {

            request.setAttribute(
                    "error",
                    "Gửi lại thông tin thất bại!"
            );

            request.setAttribute(
                    "company",
                    company
            );

            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);

        }
    }

}
