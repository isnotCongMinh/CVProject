package controllers.homepage;

import dal.company.CompanyDAO;
import dal.job.JobDAO;
import dal.job.JobAnalyticsDAO;
import dal.jobcategory.JobCategoryDAO;
import enums.JobStatus;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Job;
import model.JobCategory;
import utils.JobAnalyticsUtils;

@WebServlet(urlPatterns = {"/home"})
public class HomeController extends HttpServlet {
    
    private final String URL_FE = "view/homepage/home-page.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            JobCategoryDAO jobCategoryDAO = new JobCategoryDAO();
            List<JobCategory> categorys = jobCategoryDAO.getListJobCategory();
            request.setAttribute("categorys", categorys);
            JobDAO jobDao = new JobDAO();
            CompanyDAO companyDAO = new CompanyDAO();
            
            List<Job> jobs = jobDao.getAllJobs("", JobStatus.APPROVE.getValue(), "created_at", 1, 9, "");
            trackImpressions(request, jobs);
            request.setAttribute("jobs", jobs);
            request.setAttribute("companyDAO", companyDAO);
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
            request.setAttribute("mess", "Hệ thống lỗi, vui lòng thử lại sau.");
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
