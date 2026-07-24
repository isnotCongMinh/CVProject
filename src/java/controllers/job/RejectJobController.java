/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.job;

import dal.company.CompanyDAO;
import enums.NotificationType;
import dal.job.JobDAO;
import dal.user.UserDAO;
import enums.CompanyStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Company;
import model.Job;
import model.User;
import utils.EmailTemplateUtil;
import utils.MailUtil;
import service.NotificationService;
import utils.NotificationRoutes;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "RejectJobController", urlPatterns = {"/admin/reject-job"})
public class RejectJobController extends HttpServlet {

    private final NotificationService notificationService = new NotificationService();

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
            out.println("<title>Servlet RejectJobController</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet RejectJobController at " + request.getContextPath() + "</h1>");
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
        String jobId = request.getParameter("jobId");
        String reason = request.getParameter("reason");

        JobDAO dao = new JobDAO();

        // lấy job trước khi update
        Job job = dao.getJobById(jobId);
        if (job == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=error&mess=Job not found"
            );
            return;
        }
        CompanyDAO companyDAO = new CompanyDAO();
        Company company = companyDAO.getDetailCompany(job.getCompanyId());

        if (company == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=error&mess=Company not found"
            );
            return;
        }

        if (company.getStatus() == CompanyStatus.LOCKED) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=error"
                    + "&mess=Company is locked. Please unlock the company before approving this job"
            );
            return;
        }
        if (!job.getStatus().getValue().equalsIgnoreCase("PENDING")) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=error&mess=This job has already been processed"
            );
            return;
        }
        boolean success = dao.rejectJob(jobId, reason);

        if (success) {

            UserDAO userDAO = new UserDAO();

            User recruiter
                    = userDAO.getUserById(
                            job.getUserCreated()
                    );

            MailUtil.sendEmail(
                    recruiter.getEmail(),
                    "Tin tuyển dụng bị từ chối",
                    EmailTemplateUtil.jobRejected(
                            job.getJobId(),
                            job.getTitle(),
                            reason
                    )
            );
            User admin = (User) request.getSession().getAttribute("user");
            notificationService.send(
                    recruiter.getUserId(),
                    admin == null ? null : admin.getUserId(),
                    NotificationType.JOB_REJECTED,
                    "Tin tuyển dụng bị từ chối",
                    "Tin \"" + job.getTitle() + "\" bị từ chối. Lý do: " + reason,
                    NotificationRoutes.recruiterJobDetail(jobId)
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=success&mess=Reject success");

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=error&mess=Reject failed");
        }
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
