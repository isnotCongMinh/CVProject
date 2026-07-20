/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controllers.job;

import dal.job.JobDAO;
import enums.CompanyStatus;
import filters.AccessDeniedUtils;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Company;
import model.User;
import utils.RecruiterJobAccessUtils;

/**
 *
 * @author THIS PC
 */
@WebServlet(name="DeleteJobController", urlPatterns={"/recruiter/delete-job"})
public class DeleteJobController extends HttpServlet {
   
    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet DeleteJobController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet DeleteJobController at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    } 

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** 
     * Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        //processRequest(request, response);
         String jobId =
                request.getParameter("id");

        JobDAO dao =
                new JobDAO();
        User recruiter = RecruiterJobAccessUtils
        .getAuthenticatedRecruiter(request);

JobDAO jobDao = new JobDAO();

if (!RecruiterJobAccessUtils.canManageJob(
        request, jobDao, jobId, recruiter)) {

    AccessDeniedUtils.accessDenied(request, response);
    return;
}
Company company =
        (Company) request.getSession()
                .getAttribute("company");

if(company.getStatus() == CompanyStatus.LOCKED){

    request.setAttribute(
            "type",
            "error");

    request.setAttribute(
            "mess",
            "Công ty của bạn đang bị khóa. Bạn không thể xóa tuyển dụng.");

    request.getRequestDispatcher(
            "/view/public/notify.jsp")
            .forward(request,response);

    return;
}
        boolean success =
                dao.deleteJob(jobId);

        if (success) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/recruiter/job-list"
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/recruiter/job-list?error=delete"
            );

        }
    } 

    /** 
     * Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        //processRequest(request, response);
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
