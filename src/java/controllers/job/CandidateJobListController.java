package controllers.job;

import dal.company.CompanyDAO;
import dal.job.JobDAO;
import dal.job.JobAnalyticsDAO;
import dal.jobcategory.JobCategoryDAO;
import dal.wishlist.WishListDAO;
import enums.JobExperience;
import enums.JobLevel;
import enums.JobSalary;
import enums.JobStatus;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import model.Job;
import model.JobCategory;
import model.User;
import utils.JobAnalyticsUtils;

@WebServlet(urlPatterns = {"/jobs"})
public class CandidateJobListController extends HttpServlet {
    private final String URL_FE = "/view/job/CandidateViewList.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            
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
            String location = request.getParameter("location");
            String experience = request.getParameter("experience");
            String level = request.getParameter("level");
            String salary = request.getParameter("salary");
            String category = request.getParameter("category");
            
            if (keyword == null) keyword = "";
            if (location == null) location = "";
            if (experience == null) experience = "";
            if (level == null) level = "";
            if (salary == null) salary = "";
            if (category == null) category = "";
            
            
            JobDAO jobDao = new JobDAO();
            
            
            // total records
            int totalJobs = jobDao.countJobs(keyword, category, location, experience, level, salary, JobStatus.APPROVE.getValue(), "");
            // total pages
            int totalPages = (int) Math.ceil((double) totalJobs / pageSize);
            
            // query có phân trang
            List<Job> jobs = jobDao.getAllJobs( keyword, category, location, experience, level, salary, JobStatus.APPROVE.getValue(), "created_at", page, pageSize, "" );
            trackImpressions(request, jobs);
            
            
            CompanyDAO companyDAO = new CompanyDAO();
            
            List<JobExperience> jobExperience = Arrays.asList(JobExperience.values());
            List<JobLevel> jobLevel = Arrays.asList(JobLevel.values());
            List<JobSalary> jobSalary = Arrays.asList(JobSalary.values());
            
            JobCategoryDAO jobCategoryDAO = new JobCategoryDAO();
            List<JobCategory> categorys = jobCategoryDAO.getListJobCategory();
            request.setAttribute("categorys", categorys);
            
            
            
            WishListDAO wishListDao = new WishListDAO();
            User user = (User) request.getSession().getAttribute("user");
            
            request.setAttribute("wishListDao", wishListDao);
            request.setAttribute("user", user);
            request.setAttribute("category", category);
            request.setAttribute("jobExperience", jobExperience);
            request.setAttribute("jobLevel", jobLevel);
            request.setAttribute("jobSalary", jobSalary);
            request.setAttribute("companyDAO", companyDAO);
            request.setAttribute("pagedJobs", jobs);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalJobs", totalJobs);
            
            request.setAttribute("searchQuery", keyword);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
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
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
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
}
