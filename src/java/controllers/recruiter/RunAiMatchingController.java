package controllers.recruiter;

import dal.cvapply.CvApplyDAO;
import dal.job.JobDAO;
import dal.matching.CvMatchResultDAO;
import enums.ApplyType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import model.CvMatchResult;
import model.User;
import model.cvapply.CvApply;
import service.matching.CvMatchingService;
import utils.RecruiterJobAccessUtils;

@WebServlet(name = "RunAiMatchingController", urlPatterns = {
    "/recruiter/run-ai-matching"
})
public class RunAiMatchingController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        User recruiter = RecruiterJobAccessUtils
                .getAuthenticatedRecruiter(request);
        if (recruiter == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String jobId = trimToNull(request.getParameter("jobId"));
        if (jobId == null) {
            response.sendRedirect(request.getContextPath() + "/recruiter/job-list");
            return;
        }

        JobDAO jobDAO = new JobDAO();
        if (!RecruiterJobAccessUtils.canManageJob(
                request, jobDAO, jobId, recruiter)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        if (!RecruiterJobAccessUtils.hasActiveProMembership(recruiter)) {
            redirectToApplications(request, response, jobId,
                    "pro-required", 0, 0, 0);
            return;
        }

        int matchedCount = 0;
        int skippedCount = 0;
        int failedCount = 0;

        CvApplyDAO cvApplyDAO = new CvApplyDAO();
        CvMatchResultDAO matchResultDAO = new CvMatchResultDAO();
        CvMatchingService matchingService = new CvMatchingService();

        try {
            List<CvApply> applications
                    = cvApplyDAO.getCvApplicationsByJobId(jobId);
            for (CvApply application : applications) {
                if (application.getApplyType() != ApplyType.SYSTEM_CV) {
                    skippedCount++;
                    continue;
                }

                try {
                    CvMatchResult result
                            = matchingService.match(jobId, application);
                    boolean resultSaved = matchResultDAO.saveOrUpdate(result);
                    boolean scoreUpdated = resultSaved
                            && cvApplyDAO.updateScore(
                                    application.getCvId(),
                                    result.getTotalScore());
                    if (resultSaved && scoreUpdated) {
                        matchedCount++;
                    } else {
                        failedCount++;
                    }
                } catch (RuntimeException e) {
                    failedCount++;
                    saveFailureResult(matchResultDAO, jobId, application, e);
                }
            }

            String status = failedCount == 0 ? "success" : "partial";
            redirectToApplications(request, response, jobId, status,
                    matchedCount, skippedCount, failedCount);
        } catch (RuntimeException e) {
            redirectToApplications(request, response, jobId, "error",
                    matchedCount, skippedCount, failedCount);
        }
    }

    private void saveFailureResult(CvMatchResultDAO matchResultDAO,
            String jobId, CvApply application, RuntimeException exception) {
        try {
            CvMatchResult failure = new CvMatchResult();
            failure.setMatchResultId(UUID.randomUUID().toString());
            failure.setCvApplyId(application.getCvId());
            failure.setJobId(jobId);
            failure.setMatchedSkills("");
            failure.setMissingSkills("");
            failure.setStrengths("");
            failure.setWeaknesses("");
            failure.setAiSummary("");
            failure.setRecommendation("");
            failure.setStatus("ERROR");
            failure.setErrorMessage(limitMessage(exception.getMessage()));
            matchResultDAO.saveOrUpdate(failure);
        } catch (RuntimeException ignored) {
            // Continue matching the remaining applications in the batch.
        }
    }

    private void redirectToApplications(HttpServletRequest request,
            HttpServletResponse response, String jobId, String status,
            int matched, int skipped, int failed) throws IOException {
        String encodedJobId = URLEncoder.encode(
                jobId, StandardCharsets.UTF_8);
        String url = request.getContextPath()
                + "/recruiter/job-applications?jobId=" + encodedJobId
                + "&matchingStatus=" + status
                + "&matched=" + matched
                + "&skipped=" + skipped
                + "&failed=" + failed;
        response.sendRedirect(url);
    }

    private String limitMessage(String value) {
        if (value == null || value.isBlank()) {
            return "Không thể phân tích CV bằng bộ quy tắc.";
        }
        String trimmed = value.trim();
        return trimmed.length() <= 1000
                ? trimmed : trimmed.substring(0, 1000);
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
