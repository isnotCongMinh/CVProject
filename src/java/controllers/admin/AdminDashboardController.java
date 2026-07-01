/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.admin;

import dal.DashboardDAO;
import dal.LoginHistoryDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "AdminDashboardController", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardController extends HttpServlet {

    private final String URL_FE = "/view/admin/admin-dashboard.jsp";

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
        try {
            request.setAttribute("activeMenu", "dashboard");
            DashboardDAO dashboardDAO = new DashboardDAO();

            NumberFormat nf = NumberFormat.getInstance(Locale.US);

            int totalUsers = dashboardDAO.countAllUsers();
            int totalRecruiters = dashboardDAO.countUsersByRole("RECRUITER");
            int totalCandidates = dashboardDAO.countUsersByRole("CANDIDATE");
            int totalBannedUsers = dashboardDAO.countBannedUsers();

            int totalCompanies = dashboardDAO.countAllCompanies();
            int pendingCompanies = dashboardDAO.countCompaniesByStatus("PENDING");

            int totalJobs = dashboardDAO.countAllJobs();
            int pendingJobs = dashboardDAO.countJobsByStatus("PENDING");
            int approvedJobs = dashboardDAO.countJobsByStatus("APPROVE");
            int rejectedJobs = dashboardDAO.countJobsByStatus("REJECT");
            int expiredJobs = dashboardDAO.countJobsByStatus("EXPIRED");
            int deletedJobs = dashboardDAO.countJobsByStatus("DELETED");
            int activeTotalForChart = approvedJobs + pendingJobs + expiredJobs + rejectedJobs + deletedJobs;

            int approvedJobPercent = calculatePercent(approvedJobs, activeTotalForChart);
            int pendingJobPercent = calculatePercent(pendingJobs, activeTotalForChart);
            int expiredJobPercent = calculatePercent(expiredJobs, activeTotalForChart);
            int rejectedJobPercent = calculatePercent(rejectedJobs, activeTotalForChart);
            int deletedJobPercent = calculatePercent(deletedJobs, activeTotalForChart);

            int approvedEnd = approvedJobPercent;
            int pendingEnd = approvedEnd + pendingJobPercent;
            int expiredEnd = pendingEnd + expiredJobPercent;
            int rejectedEnd = expiredEnd + rejectedJobPercent;
            int deletedEnd = 100;
            List<Map<String, Object>> latestJobs = dashboardDAO.getLatestJobs(6);
            List<Map<String, Object>> latestCompanies = dashboardDAO.getLatestCompanies(3);
            List<Map<String, Object>> latestPosts = dashboardDAO.getLatestPosts(3);
            LoginHistoryDAO loginHistoryDAO = new LoginHistoryDAO();
            request.setAttribute("today",
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

            request.setAttribute("totalUsers", nf.format(totalUsers));
            request.setAttribute("totalRecruiters", nf.format(totalRecruiters));
            request.setAttribute("totalCandidates", nf.format(totalCandidates));
            request.setAttribute("totalBannedUsers", nf.format(totalBannedUsers));

            request.setAttribute("totalCompanies", nf.format(totalCompanies));
            request.setAttribute("pendingCompanies", nf.format(pendingCompanies));

            request.setAttribute("totalJobs", nf.format(totalJobs));
            request.setAttribute("pendingJobs", nf.format(pendingJobs));

            request.setAttribute("approvedJobs", nf.format(approvedJobs));
            request.setAttribute("rejectedJobs", nf.format(rejectedJobs));
            request.setAttribute("expiredJobs", nf.format(expiredJobs));
            request.setAttribute("deletedJobs", nf.format(deletedJobs));
            request.setAttribute("totalJobsRaw", totalJobs);
            request.setAttribute("latestJobs", latestJobs);
            request.setAttribute("latestCompanies", latestCompanies);
            request.setAttribute("latestPosts", latestPosts);
            request.setAttribute("approvedJobPercent", approvedJobPercent);
            request.setAttribute("pendingJobPercent", pendingJobPercent);
            request.setAttribute("expiredJobPercent", expiredJobPercent);
            request.setAttribute("rejectedJobPercent", rejectedJobPercent);
            request.setAttribute("deletedJobPercent", deletedJobPercent);

            request.setAttribute("approvedEnd", approvedEnd);
            request.setAttribute("pendingEnd", pendingEnd);
            request.setAttribute("expiredEnd", expiredEnd);
            request.setAttribute("rejectedEnd", rejectedEnd);
            request.setAttribute("deletedEnd", deletedEnd);
            request.setAttribute("latestLoginHistories",loginHistoryDAO.getLatestLoginHistories(5)
);
            request.getRequestDispatcher(URL_FE).forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();

            request.setAttribute("type", "error");
            request.setAttribute("mess", "Hệ thống lỗi. Vui lòng thử lại sau.");
            request.setAttribute("href", request.getContextPath() + "/admin/dashboard");

            request.getRequestDispatcher("/view/admin/admin-dashboard.jsp")
                    .forward(request, response);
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

    private int calculatePercent(int value, int total) {

        if (total <= 0) {
            return 0;
        }

        return Math.round((value * 100.0f) / total);
    }
}
