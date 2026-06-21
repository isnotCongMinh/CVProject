package controllers.job;

import dal.job.JobDAO;
import enums.JobStatus;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import model.Job;
import model.User;

@WebServlet(urlPatterns = {"/recruiter/job-list"})
public class RecruiterListJobController extends HttpServlet {

    private final String URL_FE = "/view/recruiter/view-list-job.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String userId = "";
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !user.getRole().getValue().equalsIgnoreCase("recruiter")) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này");
                request.setAttribute("href", request.getContextPath() + "/logout");
            } else {
                userId = user.getUserId();
                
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

            // lấy filter
            String keyword = request.getParameter("keyword");
            String statusFilter = request.getParameter("statusFilter");
            String sortBy = request.getParameter("sortBy");

            if (keyword == null) {
                keyword = "";
            }
            if (statusFilter == null) {
                statusFilter = "";
            }
            if (sortBy == null || sortBy.isEmpty()) {
                sortBy = "created_at";
            }

            JobDAO jobDao = new JobDAO();
            jobDao.updateExpiredJobs();
            
            // total records
            int totalJobs = jobDao.countJobs(keyword, statusFilter, userId);
            // total pages
            int totalPages = (int) Math.ceil((double) totalJobs / pageSize);

            // query có phân trang
            List<Job> jobs = jobDao.getAllJobs(
                    keyword,
                    statusFilter,
                    sortBy,
                    page,
                    pageSize,
                    userId
            );

            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            
            request.setAttribute("jobDao", jobDao);
            request.setAttribute("formatter", formatter);
            request.setAttribute("jobs", jobs);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            List<JobStatus> jobStatusList = Arrays.asList(JobStatus.values());

            request.setAttribute("searchQuery", keyword);
            request.setAttribute("statusFilter", statusFilter);
            request.setAttribute("sortBy", sortBy);
            request.setAttribute("jobStatusList", jobStatusList);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Hệ thống lỗi, vui lòng thử lại sau.");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }
}
