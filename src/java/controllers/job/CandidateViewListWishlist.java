package controllers.job;

import dal.NotificationDAO;
import dal.job.JobDAO;
import dal.job.JobAnalyticsDAO;
import dal.wishlist.WishListDAO;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import enums.NotificationType;
import model.Job;
import model.User;
import service.NotificationService;
import utils.NotificationRoutes;
import utils.JobAnalyticsUtils;

@WebServlet(urlPatterns = {"/saved-jobs"})
public class CandidateViewListWishlist extends HttpServlet {
    
    private final String URL_FE = "/view/candidate/view-list-wishlist.jsp";
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            User user = (User) request.getSession().getAttribute("user");
            if (user == null) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Vui lòng đăng nhập vào hệ thống.");
                request.setAttribute("href", request.getContextPath() + "/login");
                request.getRequestDispatcher(URL_FE).forward(request, response);
                return;
            }
            
            int page = 1;
            int pageSize = 10;

            try {
                String pageParam = request.getParameter("page");
                if (pageParam != null) {
                    page = Integer.parseInt(pageParam);
                }
            } catch (NumberFormatException e) {
                page = 1;
            }
            
            JobDAO jobDao = new JobDAO();
            int totalJobs = jobDao.countJobsWishlist(user.getUserId());
            int totalPages = (int) Math.ceil((double) totalJobs / pageSize);
            List<Job> jobs = jobDao.getAllJobsWishlist(user.getUserId(),"created_at", page, pageSize);
            trackImpressions(request, jobs);
            notifyUnavailableSavedJobs(user);
            
            request.setAttribute("user", user);
            request.setAttribute("pagedJobs", jobs);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalJobs", totalJobs);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "The system error. Please try again!");      
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "Vui lòng đăng nhập vào hệ thống.");
            request.setAttribute("href", request.getContextPath() + "/login");
            request.getRequestDispatcher(URL_FE).forward(request, response);
            return;
        }
        String currentUrl = request.getParameter("currentUrl");
        try {
            String jobId = request.getParameter("jobId");
            String added = request.getParameter("added");
            
            if (added == null || added.isEmpty()) {
                return;
            }
            
            WishListDAO wishListDAO = new WishListDAO();
            
            if (added.equals("true")) {
                wishListDAO.removeWishList(user.getUserId(), jobId);
            } else {
                wishListDAO.addWishList(user.getUserId(), jobId);
            }
            
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            if (currentUrl == null || currentUrl.isBlank()) {
                doGet(request, response);
            }else {
                response.sendRedirect(currentUrl);
            }
        }
    }

    private void trackImpressions(HttpServletRequest request, List<Job> jobs) {
        try {
            new JobAnalyticsDAO().recordImpressions(
                    jobs, JobAnalyticsUtils.getVisitorKey(request));
        } catch (IllegalArgumentException e) {
            System.err.println("Job analytics error: " + e.getMessage());
        }
    }

    private void notifyUnavailableSavedJobs(User user) {
        WishListDAO wishListDAO = new WishListDAO();
        List<Job> unavailableJobs = wishListDAO.getUnavailableSavedJobs(user.getUserId());
        for (Job job : unavailableJobs) {
            String actionUrl = NotificationRoutes.savedJobs(job.getJobId());
            if (notificationDAO.existsByUserIdAndTypeAndActionUrl(
                    user.getUserId(), NotificationType.JOB_SAVED_EXPIRED.name(), actionUrl)) {
                continue;
            }
            notificationService.send(
                    user.getUserId(),
                    null,
                    NotificationType.JOB_SAVED_EXPIRED,
                    "Tin đã lưu không còn khả dụng",
                    "Tin \"" + job.getTitle() + "\" trong danh sách yêu thích đã hết hạn hoặc bị xóa.",
                    actionUrl
            );
        }
    }
}
