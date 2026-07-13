package controllers.admin;

import dal.DashboardDAO;
import dal.LoginHistoryDAO;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "AdminDashboardController", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardController extends HttpServlet {

    private final String URL_FE = "/view/admin/admin-dashboard.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            request.setAttribute("activeMenu", "dashboard");

            DashboardDAO dashboardDAO = new DashboardDAO();
            LoginHistoryDAO loginHistoryDAO = new LoginHistoryDAO();

            NumberFormat nf = NumberFormat.getInstance(Locale.US);

            /*
             * 1. Tổng quan
             */
            int totalUsers = dashboardDAO.countAllUsers();
            int totalCompanies = dashboardDAO.countAllCompanies();
            int totalJobs = dashboardDAO.countAllJobs();
            int totalPosts = dashboardDAO.countAllPosts();

            /*
             * 2. Việc cần xử lý
             */
            int pendingCompanies = dashboardDAO.countCompaniesByStatus("PENDING");
            int pendingJobs = dashboardDAO.countJobsByStatus("PENDING");
            int pendingPosts = dashboardDAO.countPostsByStatus("PENDING");

            /*
             * 3. Trạng thái tin tuyển dụng - donut chart
             */
            int approvedJobs = dashboardDAO.countJobsByStatus("APPROVE");
            int rejectedJobs = dashboardDAO.countJobsByStatus("REJECT");
            int expiredJobs = dashboardDAO.countJobsByStatus("EXPIRED");
            int deletedJobs = dashboardDAO.countJobsByStatus("DELETED");

            int chartTotal = approvedJobs
                    + pendingJobs
                    + expiredJobs
                    + rejectedJobs
                    + deletedJobs;

            int approvedJobPercent = calculatePercent(approvedJobs, chartTotal);
            int pendingJobPercent = calculatePercent(pendingJobs, chartTotal);
            int expiredJobPercent = calculatePercent(expiredJobs, chartTotal);
            int rejectedJobPercent = calculatePercent(rejectedJobs, chartTotal);
            int deletedJobPercent = calculatePercent(deletedJobs, chartTotal);

            int approvedEnd = approvedJobPercent;
            int pendingEnd = approvedEnd + pendingJobPercent;
            int expiredEnd = pendingEnd + expiredJobPercent;
            int rejectedEnd = expiredEnd + rejectedJobPercent;
            int deletedEnd = 100;

            /*
             * 4. Bảng nhỏ còn giữ lại
             */
            List<Map<String, Object>> latestCompanies = dashboardDAO.getLatestCompanies(3);
            List<Map<String, Object>> latestPosts = dashboardDAO.getLatestPosts(3);
            int totalPackages = dashboardDAO.countAllPackages();
            int totalPurchases = dashboardDAO.countSuccessfulPayments();
            double totalRevenue = dashboardDAO.getTotalPaymentRevenue();

            List<Map<String, Object>> packageGroupStats
                    = dashboardDAO.getRevenueByPackageGroup();

            List<Map<String, Object>> topPackageStats
                    = dashboardDAO.getTopPackagePurchases(5);

            decoratePackageChartData(packageGroupStats, nf);
            decoratePackageChartData(topPackageStats, nf);
            /*
             * 5. Set dữ liệu lên JSP
             */
            request.setAttribute(
                    "today",
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            );

            // Tổng quan
            request.setAttribute("totalUsers", nf.format(totalUsers));
            request.setAttribute("totalCompanies", nf.format(totalCompanies));
            request.setAttribute("totalJobs", nf.format(totalJobs));
            request.setAttribute("totalPosts", nf.format(totalPosts));

            // Việc cần xử lý
            request.setAttribute("pendingCompanies", nf.format(pendingCompanies));
            request.setAttribute("pendingJobs", nf.format(pendingJobs));
            request.setAttribute("pendingPosts", nf.format(pendingPosts));

            // Donut chart
            request.setAttribute("approvedJobs", nf.format(approvedJobs));
            request.setAttribute("rejectedJobs", nf.format(rejectedJobs));
            request.setAttribute("expiredJobs", nf.format(expiredJobs));
            request.setAttribute("deletedJobs", nf.format(deletedJobs));

            request.setAttribute("totalJobsRaw", chartTotal);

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

            // Bảng nhỏ
            request.setAttribute("latestCompanies", latestCompanies);
            request.setAttribute("latestPosts", latestPosts);

            request.setAttribute("totalPackages", nf.format(totalPackages));
            request.setAttribute("totalPurchases", nf.format(totalPurchases));
            request.setAttribute("totalRevenue", nf.format(Math.round(totalRevenue)) + " VNĐ");

            request.setAttribute("packageGroupStats", packageGroupStats);
            request.setAttribute("topPackageStats", topPackageStats);
            // Chuông lịch sử đăng nhập
            request.setAttribute(
                    "latestLoginHistories",
                    loginHistoryDAO.getLatestLoginHistories(5)
            );

            request.getRequestDispatcher(URL_FE).forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();

            request.setAttribute("type", "error");
            request.setAttribute("mess", "Hệ thống lỗi. Vui lòng thử lại sau.");
            request.setAttribute("href", request.getContextPath() + "/admin/dashboard");

            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
    }

    private int calculatePercent(int value, int total) {

        if (total <= 0) {
            return 0;
        }

        return Math.round((value * 100.0f) / total);
    }

    private void decoratePackageChartData(List<Map<String, Object>> stats, NumberFormat nf) {
        double maxRevenue = 0;

        for (Map<String, Object> item : stats) {
            Object revenueObj = item.get("revenue");

            double revenue = 0;

            if (revenueObj instanceof Number) {
                revenue = ((Number) revenueObj).doubleValue();
            }

            if (revenue > maxRevenue) {
                maxRevenue = revenue;
            }
        }

        for (Map<String, Object> item : stats) {
            Object revenueObj = item.get("revenue");

            double revenue = 0;

            if (revenueObj instanceof Number) {
                revenue = ((Number) revenueObj).doubleValue();
            }

            int percent = 0;

            if (maxRevenue > 0) {
                percent = Math.round((float) ((revenue * 100) / maxRevenue));
            }

            item.put("barPercent", percent);
            item.put("revenueFormatted", nf.format(Math.round(revenue)) + " VNĐ");
        }
    }

    @Override
    public String getServletInfo() {
        return "Admin Dashboard Controller";
    }
}
