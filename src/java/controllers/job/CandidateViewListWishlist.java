package controllers.job;

import dal.job.JobDAO;
import dal.wishlist.WishListDAO;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Job;
import model.User;

@WebServlet(urlPatterns = {"/saved-jobs"})
public class CandidateViewListWishlist extends HttpServlet {
    
    private final String URL_FE = "/view/candidate/view-list-wishlist.jsp";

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
}
