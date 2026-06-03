/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.company;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import dal.CompanyDAO;
import enums.CompanyStatus;
import model.Company;
import utils.ValidationUtils;
import jakarta.servlet.annotation.MultipartConfig;
/**
 *
 * @author ADMIN
 */
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
@WebServlet(name = "CompanyRegisterServlet", urlPatterns = {"/company-register"})
public class CompanyRegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/login"
            );
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/login"
            );
            return;
        }

        String companyName = request.getParameter("companyName");
        String taxCode = request.getParameter("taxCode");
        String companySize = request.getParameter("companySize");
        String address = request.getParameter("address");
        String email = request.getParameter("email");
        String phoneNumber = request.getParameter("phoneNumber");
        String websiteUrl = request.getParameter("websiteUrl");
        String description = request.getParameter("description");

        if (!ValidationUtils.isValidCompanyName(companyName)) {

            System.out.println("[" + companyName + "]");
            System.out.println(
                    ValidationUtils.isValidCompanyName(companyName)
            );

            request.setAttribute("error",
                    "Company name must be between 3 and 100 characters!");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        if (!ValidationUtils.isValidTaxCode(taxCode)) {
            request.setAttribute("error",
                    "Invalid tax code!");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            request.setAttribute("error",
                    "Invalid email format!");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        if (!ValidationUtils.isValidAddress(address)) {
            request.setAttribute("error",
                    "Address must be between 5 and 255 characters!");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        CompanyDAO companyDAO = new CompanyDAO();

        Company company = companyDAO.getCompanyByUserID(user.getUserId());

        boolean success = false;

        if (company == null) {

            // lần đầu tạo company
            success = companyDAO.insertCompany(
                    user.getUserId(),
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );

        } else if (company.getStatus() == CompanyStatus.REJECTED) {

            // bị reject -> sửa rồi gửi lại
            success = companyDAO.updateCompany(
                    company.getCompanyId(),
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/view/info/waiting-approval.jsp"
            );

            return;
        }
        if (success) {
            session.invalidate();
            response.sendRedirect(
                    request.getContextPath()
                    + "/view/info/waiting-approval.jsp"
            );

            return;
        }

        request.setAttribute(
                "error",
                "Cannot save company information."
        );

        request.getRequestDispatcher(
                "/view/info/company-info.jsp"
        ).forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
