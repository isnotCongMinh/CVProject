package controllers.recruiter;

import dal.company.CompanyDAO;
import dal.recruiter.RecruiterDashboardDAO;
import dal.job.JobAnalyticsDAO;
import enums.ApplyStatus;
import enums.CompanyStatus;
import enums.JobStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.Company;
import model.User;

@WebServlet(urlPatterns = {"/recruiter/dashboard"})
public class RecruiterDashboardController extends HttpServlet {

    private static final String VIEW = "/view/recruiter/dashboard.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null || user.getRole() == null
                || !"recruiter".equalsIgnoreCase(user.getRole().getValue())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            CompanyDAO companyDAO = new CompanyDAO();
            Company company = companyDAO.getCompanyByUserID(user.getUserId());

            boolean companyLocked = company != null
                    && company.getStatus() == CompanyStatus.LOCKED;

            request.setAttribute("companyLocked", companyLocked);
            request.setAttribute("company", company);
            RecruiterDashboardDAO dashboardDAO = new RecruiterDashboardDAO();
            String recruiterId = user.getUserId();

            int totalJobs = dashboardDAO.countJobs(recruiterId, null);
            int activeJobs = dashboardDAO.countJobs(recruiterId, JobStatus.APPROVE.getValue());
            int pendingJobs = dashboardDAO.countJobs(recruiterId, JobStatus.PENDING.getValue());
            int rejectedJobs = dashboardDAO.countJobs(recruiterId, JobStatus.REJECT.getValue());
            int expiredJobs = dashboardDAO.countJobs(recruiterId, JobStatus.EXPIRED.getValue());

            int totalApplications = dashboardDAO.countApplications(recruiterId, null);
            int unreadApplications = dashboardDAO.countUnreadApplications(recruiterId);
            int approvedApplications = dashboardDAO.countApplications(recruiterId, ApplyStatus.APPROVE.getValue());
            int rejectedApplications = dashboardDAO.countApplications(recruiterId, ApplyStatus.REJECT.getValue());
            int pendingApplications = dashboardDAO.countApplications(recruiterId, ApplyStatus.PENDING.getValue());

            int handledApplications = approvedApplications + rejectedApplications;
            int handleRate = totalApplications == 0
                    ? 0
                    : (int) Math.round((handledApplications * 100.0) / totalApplications);
            int approveRate = totalApplications == 0
                    ? 0
                    : (int) Math.round((approvedApplications * 100.0) / totalApplications);

            List<Map<String, Object>> topJobs = dashboardDAO.getTopJobsByApplications(recruiterId, 5);
            List<Map<String, Object>> applicationTrend = dashboardDAO.getApplicationsByRecentDays(recruiterId, 7);
            List<Map<String, Object>> recentApplications = dashboardDAO.getRecentApplications(recruiterId, 5);
            List<Map<String, Object>> jobPerformance = new JobAnalyticsDAO()
                    .getJobPerformance(recruiterId);

            int maxTrendCount = 0;
            for (Map<String, Object> row : applicationTrend) {
                Object total = row.get("total");
                if (total instanceof Number) {
                    maxTrendCount = Math.max(maxTrendCount, ((Number) total).intValue());
                }
            }

            request.setAttribute("activeMenu", "recruiter-dashboard");
            request.setAttribute("totalJobs", totalJobs);
            request.setAttribute("activeJobs", activeJobs);
            request.setAttribute("pendingJobs", pendingJobs);
            request.setAttribute("rejectedJobs", rejectedJobs);
            request.setAttribute("expiredJobs", expiredJobs);
            request.setAttribute("totalApplications", totalApplications);
            request.setAttribute("unreadApplications", unreadApplications);
            request.setAttribute("approvedApplications", approvedApplications);
            request.setAttribute("rejectedApplications", rejectedApplications);
            request.setAttribute("pendingApplications", pendingApplications);
            request.setAttribute("handleRate", handleRate);
            request.setAttribute("approveRate", approveRate);
            request.setAttribute("averageScore", Math.round(dashboardDAO.averageScore(recruiterId)));
            request.setAttribute("topJobs", topJobs);
            request.setAttribute("applicationTrend", applicationTrend);
            request.setAttribute("maxTrendCount", Math.max(1, maxTrendCount));
            request.setAttribute("recentApplications", recentApplications);
            request.setAttribute("jobPerformance", jobPerformance);
        } catch (Exception e) {
            request.setAttribute("dashboardError", "Không thể tải thống kê dashboard.");
            e.printStackTrace();
        }

        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
