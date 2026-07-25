/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.cv;

import dal.CandidateDAO;
import enums.NotificationType;
import dal.cvapply.CvApplyDAO;
import enums.ApplyStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Candidate;
import model.User;
import service.NotificationService;
import utils.NotificationRoutes;
import model.cvapply.CvApply;
import utils.EmailTemplateUtil;
import utils.MailUtil;
import dal.job.JobDAO;
import utils.RecruiterJobAccessUtils;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "RecruiterApproveCVController", urlPatterns = {"/recruiter/approve-application"})
public class RecruiterApproveCVController extends HttpServlet {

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
    
    if (apply == null) {
        response.sendRedirect(request.getContextPath()+ "/recruiter/job-applications?jobId="+ jobId);
        return;
    }

    boolean updated = dao.updateStatus(
            cvId, ApplyStatus.APPROVE, null);
    if (!updated) {
        response.sendRedirect(request.getContextPath()
                + "/recruiter/job-applications?jobId=" + jobId);
        return;
    }
    User recruiter = RecruiterJobAccessUtils.getAuthenticatedRecruiter(request);
    if (recruiter == null || !RecruiterJobAccessUtils.canManageJob(
            request, new JobDAO(), apply.getJobId(), recruiter)) {
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return;
    }

    if (apply.getEmail() != null && !apply.getEmail().isBlank()) {
        MailUtil.sendEmail(apply.getEmail(),"Hồ sơ ứng tuyển đã được phê duyệt",
  EmailTemplateUtil.candidateApproved( apply.getFullName(), apply.getExpectedJobTitle()));
    }
    notifyCandidateOfStatus(request, apply, NotificationType.CV_APPROVED, "CV đã được duyệt",
            "Hồ sơ ứng tuyển của bạn đã được nhà tuyển dụng duyệt.");

    response.sendRedirect(request.getContextPath() + "/recruiter/job-applications?jobId="+ jobId);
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

    private void notifyCandidateOfStatus(HttpServletRequest request, CvApply apply,
            NotificationType type, String title, String message) {
        if (apply == null || apply.getCandidateId() == null
                || apply.getCandidateId().isBlank()) {
            return;
        }

        Candidate candidate = new CandidateDAO().getCandidateById(apply.getCandidateId());
        if (candidate == null || candidate.getUserId() == null
                || candidate.getUserId().isBlank()) {
            return;
        }

        String senderId = null;
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") instanceof User) {
            senderId = ((User) session.getAttribute("user")).getUserId();
        }

        notificationService.send(
                candidate.getUserId(),
                senderId,
                type,
                title,
                message,
                NotificationRoutes.candidateJobDetail(apply.getJobId()));
    }

}
    
