package controllers.job;

import dal.cvapply.CvApplyDAO;
import dal.job.JobDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.Job;
import model.User;
import model.cvapply.CvApply;
import model.cvapply.CvApplySummary;
import utils.RecruiterJobAccessUtils;

@WebServlet(urlPatterns = {"/recruiter/job-applications"})
public class RecruiterJobApplicationsController extends HttpServlet {

    private static final String VIEW
            = "/view/recruiter/job-applications.jsp";

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        User recruiter = RecruiterJobAccessUtils
                .getCurrentAuthenticatedRecruiter(request);
        if (recruiter == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String jobId = trimToNull(request.getParameter("jobId"));
        if (jobId == null) {
            redirectToJobList(request, response);
            return;
        }
        String scoreSort = normalizeScoreSort(
                request.getParameter("scoreSort"));
        String keyword = trimToNull(request.getParameter("keyword"));
        String viewStatus = normalizeViewStatus(
                request.getParameter("viewStatus"));

        try {
            JobDAO jobDAO = new JobDAO();
            if (!RecruiterJobAccessUtils.canManageJob(
                    request, jobDAO, jobId, recruiter)) {
                redirectToJobList(request, response);
                return;
            }

            Job job = jobDAO.getJobDetail(jobId);
            if (job == null) {
                redirectToJobList(request, response);
                return;
            }

            CvApplyDAO cvApplyDAO = new CvApplyDAO();
            List<CvApply> applications
                    = cvApplyDAO.getCvApplicationsByJobId(
                            jobId, scoreSort, keyword, viewStatus);
            CvApplySummary summary = cvApplyDAO.getSummaryByJobId(jobId);

            request.setAttribute("job", job);
            request.setAttribute("applications", applications);
            request.setAttribute("applicationSummary", summary);
            request.setAttribute("scoreSort", scoreSort);
            request.setAttribute("keyword", keyword == null ? "" : keyword);
            request.setAttribute("viewStatus", viewStatus);
            request.setAttribute("hasApplicationFilters",
                    keyword != null || !"all".equals(viewStatus));
            request.setAttribute("recruiterHasAiMatchingAccess",
                    RecruiterJobAccessUtils.hasAiMatchingAccess(recruiter));
            request.getRequestDispatcher(VIEW).forward(request, response);
        } catch (RuntimeException e) {
            redirectToJobList(request, response);
        }
    }

    private void redirectToJobList(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/recruiter/job-list");
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeScoreSort(String value) {
        if ("desc".equals(value) || "asc".equals(value)) {
            return value;
        }
        return "newest";
    }

    private String normalizeViewStatus(String value) {
        if ("read".equals(value) || "unread".equals(value)) {
            return value;
        }
        return "all";
    }
}
