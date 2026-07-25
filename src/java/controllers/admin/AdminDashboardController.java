package controllers.admin;

import dal.DashboardDAO;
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

            NumberFormat nf = NumberFormat.getInstance(Locale.US);

            /*
             * 1. Tổng quan hệ thống
             */
            int totalUsers = dashboardDAO.countAllUsers();
            int totalCandidates = dashboardDAO.countUsersByRole("CANDIDATE");
            int totalRecruiters = dashboardDAO.countUsersByRole("RECRUITER");
            int totalAdmins = dashboardDAO.countUsersByRole("SYSTEM_ADMIN");

            int totalCompanies = dashboardDAO.countAllCompanies();
            int approvedCompanies = dashboardDAO.countCompaniesByStatuses("APPROVED", "APPROVE");
            int pendingCompanies = dashboardDAO.countCompaniesByStatuses("PENDING");
            int rejectedCompanies = dashboardDAO.countCompaniesByStatuses("REJECTED", "REJECT");
            int lockedCompanies = dashboardDAO.countCompaniesByStatuses("LOCKED", "BANNED");

            int totalJobs = dashboardDAO.countAllJobs();
            int approvedJobs = dashboardDAO.countJobsByStatuses("APPROVE", "APPROVED");
            int pendingJobs = dashboardDAO.countJobsByStatuses("PENDING");
            int rejectedJobs = dashboardDAO.countJobsByStatuses("REJECT", "REJECTED");
            int expiredJobs = dashboardDAO.countJobsByStatuses("EXPIRED");
            int deletedJobs = dashboardDAO.countJobsByStatuses("DELETED");

            int totalPosts = dashboardDAO.countAllPosts();
            int approvedPosts = dashboardDAO.countPostsByStatuses("APPROVE", "APPROVED");
            int pendingPosts = dashboardDAO.countPostsByStatuses("PENDING");
            int rejectedPosts = dashboardDAO.countPostsByStatuses("REJECT", "REJECTED");

            /*
             * 2. Thời gian chờ xử lý lâu nhất
             */
            int oldestPendingCompanyDays = dashboardDAO.getOldestPendingCompanyDays();
            int oldestPendingJobDays = dashboardDAO.getOldestPendingJobDays();
            int oldestPendingPostDays = dashboardDAO.getOldestPendingPostDays();

            /*
             * 3. Trạng thái tin tuyển dụng - donut chart
             */
            int chartTotal = approvedJobs
                    + pendingJobs
                    + expiredJobs
                    + rejectedJobs
                    + deletedJobs;

            int[] jobPercents = calculatePercentDistribution(
                    approvedJobs, pendingJobs, expiredJobs,
                    rejectedJobs, deletedJobs);
            int approvedJobPercent = jobPercents[0];
            int pendingJobPercent = jobPercents[1];
            int expiredJobPercent = jobPercents[2];
            int rejectedJobPercent = jobPercents[3];
            int deletedJobPercent = jobPercents[4];

            int approvedEnd = approvedJobPercent;
            int pendingEnd = approvedEnd + pendingJobPercent;
            int expiredEnd = pendingEnd + expiredJobPercent;
            int rejectedEnd = expiredEnd + rejectedJobPercent;
            int deletedEnd = 100;

            /*
             * 4. Gói đăng ký và thanh toán
             */
            int totalPackages = dashboardDAO.countAllPackages();
            int totalPurchases = dashboardDAO.countSuccessfulPayments();
            int totalPayments = dashboardDAO.countAllPayments();
            int failedPayments = dashboardDAO.countPaymentsByStatus("FAILED");
            int pendingPayments = dashboardDAO.countPaymentsByStatus("PENDING");

            double totalRevenue = dashboardDAO.getTotalPaymentRevenue();
            double monthlyRevenue = dashboardDAO.getCurrentMonthRevenue();
            int monthlyPurchases = dashboardDAO.countCurrentMonthSuccessfulPayments();

            int paymentSuccessRate = calculatePercent(totalPurchases, totalPayments);

            List<Map<String, Object>> packageGroupStats
                    = dashboardDAO.getRevenueByPackageGroup();

            List<Map<String, Object>> topPackageStats
                    = dashboardDAO.getTopPackagePurchases(5);

            decoratePackageChartData(packageGroupStats, nf);
            decoratePackageChartData(topPackageStats, nf);

            /*
             * 5. Bảng nhỏ
             */
            List<Map<String, Object>> latestCompanies = dashboardDAO.getLatestCompanies(3);
            List<Map<String, Object>> latestPosts = dashboardDAO.getLatestPosts(3);

            /*
             * 6. Set dữ liệu lên JSP
             */
            request.setAttribute(
                    "today",
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            );

            // Tổng quan
            request.setAttribute("totalUsers", nf.format(totalUsers));
            request.setAttribute("totalCandidates", nf.format(totalCandidates));
            request.setAttribute("totalRecruiters", nf.format(totalRecruiters));
            request.setAttribute("totalAdmins", nf.format(totalAdmins));

            request.setAttribute("totalCompanies", nf.format(totalCompanies));
            request.setAttribute("approvedCompanies", nf.format(approvedCompanies));
            request.setAttribute("pendingCompanies", nf.format(pendingCompanies));
            request.setAttribute("rejectedCompanies", nf.format(rejectedCompanies));
            request.setAttribute("lockedCompanies", nf.format(lockedCompanies));

            request.setAttribute("totalJobs", nf.format(totalJobs));
            request.setAttribute("approvedJobs", nf.format(approvedJobs));
            request.setAttribute("pendingJobs", nf.format(pendingJobs));
            request.setAttribute("rejectedJobs", nf.format(rejectedJobs));
            request.setAttribute("expiredJobs", nf.format(expiredJobs));
            request.setAttribute("deletedJobs", nf.format(deletedJobs));

            request.setAttribute("totalPosts", nf.format(totalPosts));
            request.setAttribute("approvedPosts", nf.format(approvedPosts));
            request.setAttribute("pendingPosts", nf.format(pendingPosts));
            request.setAttribute("rejectedPosts", nf.format(rejectedPosts));

            // Việc cần xử lý
            request.setAttribute("oldestPendingCompanyText", buildWaitingText(oldestPendingCompanyDays));
            request.setAttribute("oldestPendingJobText", buildWaitingText(oldestPendingJobDays));
            request.setAttribute("oldestPendingPostText", buildWaitingText(oldestPendingPostDays));

            // Donut chart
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

            // Package
            request.setAttribute("totalPackages", nf.format(totalPackages));
            request.setAttribute("totalPurchases", nf.format(totalPurchases));
            request.setAttribute("totalRevenue", nf.format(Math.round(totalRevenue)) + " VNĐ");

            request.setAttribute("monthlyRevenue", nf.format(Math.round(monthlyRevenue)) + " VNĐ");
            request.setAttribute("monthlyPurchases", nf.format(monthlyPurchases));
            request.setAttribute("totalPayments", nf.format(totalPayments));
            request.setAttribute("failedPayments", nf.format(failedPayments));
            request.setAttribute("pendingPayments", nf.format(pendingPayments));
            request.setAttribute("paymentSuccessRate", paymentSuccessRate);

            request.setAttribute("packageGroupStats", packageGroupStats);
            request.setAttribute("topPackageStats", topPackageStats);

            // Bảng nhỏ
            request.setAttribute("latestCompanies", latestCompanies);
            request.setAttribute("latestPosts", latestPosts);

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

    private int[] calculatePercentDistribution(int... values) {
        int[] result = new int[values.length];
        int total = 0;
        for (int value : values) {
            total += Math.max(value, 0);
        }
        if (total == 0) {
            return result;
        }

        double[] remainders = new double[values.length];
        int assigned = 0;
        for (int i = 0; i < values.length; i++) {
            double exact = Math.max(values[i], 0) * 100.0 / total;
            result[i] = (int) Math.floor(exact);
            remainders[i] = exact - result[i];
            assigned += result[i];
        }

        while (assigned < 100) {
            int bestIndex = 0;
            for (int i = 1; i < remainders.length; i++) {
                if (remainders[i] > remainders[bestIndex]) {
                    bestIndex = i;
                }
            }
            result[bestIndex]++;
            remainders[bestIndex] = -1;
            assigned++;
        }
        return result;
    }

    private String buildWaitingText(int days) {
        if (days <= 0) {
            return "Cũ nhất: hôm nay";
        }

        return "Cũ nhất: " + days + " ngày trước";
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
