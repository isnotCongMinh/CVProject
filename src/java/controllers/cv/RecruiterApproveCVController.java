/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.cv;

import dal.cvapply.CvApplyDAO;
import enums.ApplyStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.cvapply.CvApply;
import utils.EmailTemplateUtil;
import utils.MailUtil;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "RecruiterApproveCVController", urlPatterns = {"/recruiter/approve-application"})
public class RecruiterApproveCVController extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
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
            out.println("<title>Servlet RecruiterApproveCVController</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet RecruiterApproveCVController at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //processRequest(request, response);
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
        //processRequest(request, response);
        request.setCharacterEncoding("UTF-8");

    String cvId = request.getParameter("cvId");
    String jobId = request.getParameter("jobId");

    CvApplyDAO dao = new CvApplyDAO();

    CvApply apply = dao.getById(cvId);
    System.out.println("===== APPROVE APPLICATION DEBUG =====");
System.out.println("cvId = " + cvId);
System.out.println("jobId = " + jobId);
System.out.println("apply = " + apply);

if (apply != null) {
    System.out.println("email = " + apply.getEmail());
    System.out.println("fullName = " + apply.getFullName());
    System.out.println("expectedJobTitle = " + apply.getExpectedJobTitle());
}
    if (apply == null) {
        response.sendRedirect(
                request.getContextPath()
                + "/recruiter/job-applications?jobId="
                + jobId
        );
        return;
    }

    dao.updateStatus(
            cvId,
            ApplyStatus.APPROVE,
            null
    );

    if (apply.getEmail() != null && !apply.getEmail().isBlank()) {
        MailUtil.sendEmail(
                apply.getEmail(),
                "Hồ sơ ứng tuyển đã được phê duyệt",
                EmailTemplateUtil.candidateApproved(
                        apply.getFullName(),
                        apply.getExpectedJobTitle()
                )
        );
    }

    response.sendRedirect(
            request.getContextPath()
            + "/recruiter/job-applications?jobId="
            + jobId
    );
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
    