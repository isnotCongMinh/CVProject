/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.job;

import dal.company.CompanyDAO;
import enums.NotificationType;
import dal.user.UserDAO;
import dal.job.JobDAO;
import enums.CompanyStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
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
@WebServlet(name = "ApproveJobController", urlPatterns = {"/admin/approve-job"})
public class ApproveJobController extends HttpServlet {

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
            out.println("<title>Servlet ApproveJobController</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ApproveJobController at " + request.getContextPath() + "</h1>");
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
        String jobId = request.getParameter("id");
        JobDAO dao = new JobDAO();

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
        if (job.getExpiredAt() != null
                && job.getExpiredAt().toLocalDate().isBefore(LocalDate.now())) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=error&mess=Application deadline expired"
            );

            return;
        }
        boolean success = dao.approveJob(jobId);
        if (success) {

            UserDAO userDAO = new UserDAO();

            User recruiter
                    = userDAO.getUserById(job.getUserCreated());

            MailUtil.sendEmail(
                    recruiter.getEmail(),
                    "Tin tuyển dụng đã được phê duyệt",
                    EmailTemplateUtil.jobApproved(job.getJobId(),
                            job.getTitle()
                    )
            );
            User admin = (User) request.getSession().getAttribute("user");
            notificationService.send(
                    recruiter.getUserId(),
                    admin == null ? null : admin.getUserId(),
                    NotificationType.JOB_APPROVED,
                    "Tin tuyển dụng đã được duyệt",
                    "Tin \"" + job.getTitle() + "\" đã được admin phê duyệt.",
                    NotificationRoutes.recruiterJobDetail(jobId)
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=success&mess=Approve success");

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/list-job?type=error&mess=Approve failed");
        }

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
