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

/**
 *
 * @author THIS PC
 */
@WebServlet(name="RecruiterRejectCVController", urlPatterns={"/recruiter/reject-application"})
public class RecruiterRejectCVController extends HttpServlet {

    private final NotificationService notificationService = new NotificationService();
   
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
            out.println("<title>Servlet RecruiterRejectCVController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet RecruiterRejectCVController at " + request.getContextPath () + "</h1>");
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
    request.setCharacterEncoding("UTF-8");

    String cvId = request.getParameter("cvId");
    String jobId = request.getParameter("jobId");
    String reason = request.getParameter("reason");
    CvApplyDAO dao = new CvApplyDAO();
    CvApply apply = dao.getById(cvId);
    if (apply == null) {response.sendRedirect(request.getContextPath()+ "/recruiter/job-applications?jobId="+ jobId);
        return;
    }
    boolean updated = dao.updateStatus(
            cvId, ApplyStatus.REJECT, reason);
    if (!updated) {
        response.sendRedirect(request.getContextPath()
                + "/recruiter/job-applications?jobId=" + jobId);
        return;
    }

    if (apply.getEmail() != null && !apply.getEmail().isBlank()) {
            MailUtil.sendEmail(apply.getEmail(),"Hồ sơ ứng tuyển chưa phù hợp",
                    EmailTemplateUtil.candidateRejected(apply.getFullName(),
                            apply.getExpectedJobTitle(), reason)
            );
        }

    notifyCandidateOfStatus(request, apply, NotificationType.CV_REJECTED, "CV bị từ chối",
            reason == null || reason.isBlank()
                    ? "Hồ sơ ứng tuyển của bạn chưa phù hợp."
                    : "Hồ sơ ứng tuyển của bạn chưa phù hợp. Lý do: " + reason);

    response.sendRedirect(request.getContextPath() + "/recruiter/job-applications?jobId=" + jobId);
}

    /** 
     * Returns a short description of the servlet.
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
