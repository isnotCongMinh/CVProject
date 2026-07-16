package controllers.recruiter;

import dal.cvapply.CvApplyDAO;
import dal.job.JobDAO;
import dal.matching.CvMatchResultDAO;
import dal.skill.SkillDAO;
import enums.ApplyType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.CvExtractedData;
import model.CvMatchResult;
import model.Job;
import model.User;
import model.cvapply.CvApply;
import service.matching.CvMatchingService;
import service.matching.JobMatchingCriteria;
import service.matching.extraction.AiCvExtractionService;
import utils.CvFileTextExtractor;
import utils.CvFileResourceResolver;
import utils.CvFileResourceResolver.ResolvedCvFile;
import utils.RecruiterJobAccessUtils;

@WebServlet(name = "RunAiMatchingController", urlPatterns = {
    "/recruiter/run-ai-matching"
})
public class RunAiMatchingController extends HttpServlet {

    private static final Logger LOGGER
            = Logger.getLogger(RunAiMatchingController.class.getName());
    private static final int MIN_EXTRACTED_CV_TEXT_LENGTH = 30;
    private static final String UNREADABLE_CV_MESSAGE
            = "Không thể đọc nội dung CV đính kèm. "
            + "Vui lòng kiểm tra lại file CV.";

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        User recruiter = RecruiterJobAccessUtils
                .getCurrentAuthenticatedRecruiter(request);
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

        if (!RecruiterJobAccessUtils.hasAiMatchingAccess(recruiter)) {
            redirectToApplications(request, response, jobId,
                    "upgrade-required", 0, 0, 0, 0);
            return;
        }

        Job configuredJob = jobDAO.getJobById(jobId);
        try {
            JobMatchingCriteria.requireAnyActive(configuredJob,
                    new SkillDAO().getJobSkills(jobId));
        } catch (IllegalArgumentException e) {
            redirectToApplications(request, response, jobId,
                    "configuration-error", 0, 0, 0, 0);
            return;
        }

        int systemMatchedCount = 0;
        int attachedMatchedCount = 0;
        int skippedCount = 0;
        int failedCount = 0;

        CvApplyDAO cvApplyDAO = new CvApplyDAO();
        CvMatchResultDAO matchResultDAO = new CvMatchResultDAO();
        CvMatchingService matchingService = new CvMatchingService();
        AiCvExtractionService extractionService = new AiCvExtractionService();
        long batchStartedAt = System.nanoTime();

        try {
            LOGGER.log(Level.INFO,
                    "AI Matching UI batch started. jobId={0}",
                    safeLogValue(jobId));
            long applicationLoadStartedAt = System.nanoTime();
            List<CvApply> applications
                    = cvApplyDAO.getCvApplicationsByJobId(jobId);
            LOGGER.log(Level.INFO,
                    "AI Matching applications loaded. jobId={0}, count={1}, durationMs={2}",
                    new Object[]{safeLogValue(jobId), applications.size(),
                        elapsedMillis(applicationLoadStartedAt)});
            for (CvApply application : applications) {
                String cvApplyId = safeLogValue(application.getCvId());
                String applyType = String.valueOf(application.getApplyType());
                long applicationStartedAt = System.nanoTime();
                String finalStatus = "FAILED";
                LOGGER.log(Level.INFO,
                        "AI Matching application processing started. cvApplyId={0}, applyType={1}",
                        new Object[]{cvApplyId, applyType});
                try {
                    if (application.getApplyType() == ApplyType.SYSTEM_CV) {
                        if (handleSystemCvMatching(cvApplyDAO, matchResultDAO,
                                matchingService, jobId, application)) {
                            systemMatchedCount++;
                            finalStatus = "SUCCESS";
                        } else {
                            failedCount++;
                        }
                    } else if (application.getApplyType()
                            == ApplyType.ATTACHED_CV) {
                        if (handleAttachedCvMatching(request, cvApplyDAO,
                                matchResultDAO, matchingService,
                                extractionService, jobId, application)) {
                            attachedMatchedCount++;
                            finalStatus = "SUCCESS";
                        } else {
                            failedCount++;
                        }
                    } else {
                        skippedCount++;
                        finalStatus = "SKIPPED";
                    }
                } catch (Exception e) {
                    failedCount++;
                    LOGGER.log(Level.WARNING,
                            "AI Matching application failed. cvApplyId={0}, applyType={1}, exceptionClass={2}, message={3}",
                            new Object[]{
                                cvApplyId,
                                applyType,
                                e.getClass().getName(),
                                safeLogValue(e.getMessage())
                            });
                    LOGGER.log(Level.WARNING,
                            "AI Matching root-cause stack trace for cvApplyId="
                            + cvApplyId, e);
                }
                LOGGER.log(Level.INFO,
                        "AI Matching application final status. cvApplyId={0}, applyType={1}, status={2}, totalDurationMs={3}",
                        new Object[]{cvApplyId, applyType, finalStatus,
                            elapsedMillis(applicationStartedAt)});
            }

            int totalMatched = systemMatchedCount + attachedMatchedCount;
            String status = failedCount == 0 && skippedCount == 0
                    ? "success"
                    : totalMatched > 0 ? "partial" : "error";
            LOGGER.log(Level.INFO,
                    "AI Matching UI batch completed. jobId={0}, status={1}, systemMatched={2}, attachedMatched={3}, skipped={4}, failed={5}, totalDurationMs={6}",
                    new Object[]{safeLogValue(jobId), status,
                        systemMatchedCount, attachedMatchedCount,
                        skippedCount, failedCount,
                        elapsedMillis(batchStartedAt)});
            redirectToApplications(request, response, jobId, status,
                    systemMatchedCount, attachedMatchedCount,
                    skippedCount, failedCount);
        } catch (RuntimeException e) {
            LOGGER.log(Level.WARNING,
                    "AI Matching UI batch failed before redirect. jobId={0}, durationMs={1}, exceptionClass={2}, message={3}",
                    new Object[]{safeLogValue(jobId),
                        elapsedMillis(batchStartedAt),
                        e.getClass().getName(), safeLogValue(e.getMessage())});
            LOGGER.log(Level.WARNING,
                    "AI Matching UI batch root-cause stack trace for jobId="
                    + safeLogValue(jobId), e);
            redirectToApplications(request, response, jobId, "error",
                    systemMatchedCount, attachedMatchedCount,
                    skippedCount, failedCount);
        }
    }

    /**
     * Keeps the existing matching path for CVs created inside the system.
     */
    private boolean handleSystemCvMatching(CvApplyDAO cvApplyDAO,
            CvMatchResultDAO matchResultDAO,
            CvMatchingService matchingService,
            String jobId, CvApply application) {
        long scoringStartedAt = System.nanoTime();
        String cvApplyId = safeLogValue(application.getCvId());
        LOGGER.log(Level.INFO,
                "Semantic/scoring stage started. cvApplyId={0}", cvApplyId);
        CvMatchResult result;
        try {
            result = matchingService.match(jobId, application);
            LOGGER.log(Level.INFO,
                    "Semantic/scoring stage succeeded. cvApplyId={0}, durationMs={1}",
                    new Object[]{cvApplyId,
                        elapsedMillis(scoringStartedAt)});
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING,
                    "Semantic/scoring stage failed. cvApplyId={0}, durationMs={1}, exceptionClass={2}, message={3}",
                    new Object[]{cvApplyId,
                        elapsedMillis(scoringStartedAt),
                        ex.getClass().getName(), safeLogValue(ex.getMessage())});
            throw ex;
        }
        logScoreCalculated(application, result,
                elapsedMillis(scoringStartedAt));
        return saveSuccessfulResult(cvApplyDAO, matchResultDAO,
                application, result);
    }

    /**
     * Handles attached PDF/DOCX CVs by extracting text, running Gemini
     * extraction layer, and then sending normalized data to rule-based scoring.
     */
    private boolean handleAttachedCvMatching(HttpServletRequest request,
            CvApplyDAO cvApplyDAO,
            CvMatchResultDAO matchResultDAO,
            CvMatchingService matchingService,
            AiCvExtractionService extractionService,
            String jobId, CvApply application) throws Exception {
        String cvApplyId = safeLogValue(application.getCvId());
        long cvReadStartedAt = System.nanoTime();
        String rawText = extractAttachedCvText(request, application);
        LOGGER.log(Level.INFO,
                "Attached CV read completed. cvApplyId={0}, durationMs={1}",
                new Object[]{cvApplyId, elapsedMillis(cvReadStartedAt)});

        long extractionStartedAt = System.nanoTime();
        LOGGER.log(Level.INFO,
                "Gemini extraction started. cvApplyId={0}", cvApplyId);
        final CvExtractedData extractedData;
        try {
            extractedData = extractionService.extractCvData(
                    rawText, "jobId=" + jobId, application.getCvId());
            LOGGER.log(Level.INFO,
                    "Gemini extraction succeeded. cvApplyId={0}, durationMs={1}",
                    new Object[]{cvApplyId,
                        elapsedMillis(extractionStartedAt)});
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING,
                    "Gemini extraction failed. cvApplyId={0}, durationMs={1}, exceptionClass={2}, message={3}",
                    new Object[]{cvApplyId,
                        elapsedMillis(extractionStartedAt),
                        ex.getClass().getName(), safeLogValue(ex.getMessage())});
            throw ex;
        }

        long scoringStartedAt = System.nanoTime();
        LOGGER.log(Level.INFO,
                "Semantic/scoring stage started. cvApplyId={0}", cvApplyId);
        final CvMatchResult result;
        try {
            result = matchingService.matchExtractedCv(
                    jobId, application, extractedData);
            LOGGER.log(Level.INFO,
                    "Semantic/scoring stage succeeded. cvApplyId={0}, durationMs={1}",
                    new Object[]{cvApplyId,
                        elapsedMillis(scoringStartedAt)});
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING,
                    "Semantic/scoring stage failed. cvApplyId={0}, durationMs={1}, exceptionClass={2}, message={3}",
                    new Object[]{cvApplyId,
                        elapsedMillis(scoringStartedAt),
                        ex.getClass().getName(), safeLogValue(ex.getMessage())});
            throw ex;
        }
        logScoreCalculated(application, result,
                elapsedMillis(scoringStartedAt));
        return saveSuccessfulResult(cvApplyDAO, matchResultDAO,
                application, result);
    }

    /**
     * Resolves the uploaded attached CV path and extracts raw text from PDF
     * or DOCX. DOC and other file types are rejected before Gemini is called.
     */
    private String extractAttachedCvText(HttpServletRequest request,
            CvApply application) throws Exception {
        try (ResolvedCvFile resolvedFile
                = CvFileResourceResolver.resolveStoredFile(
                        getServletContext(), request.getContextPath(),
                        application.getAttachmentUrl(), false)) {
            File file = resolvedFile.getFile();
            CvFileTextExtractor extractor = new CvFileTextExtractor();
            String extension = extractor.getFileExtension(file);
            String extractionMethod = extractor.getExtractionMethod(file);
            String cvApplyId = application.getCvId();
            String fileName = resolvedFile.getFileName();

            logCvFileExtractionStart(cvApplyId, fileName,
                    extension, extractionMethod);
            try {
                String text = extractor.extractText(file);
                int textLength = text == null ? 0 : text.trim().length();
                logCvFileExtractionSuccess(cvApplyId, fileName,
                        extension, extractionMethod, textLength);
                if (textLength < MIN_EXTRACTED_CV_TEXT_LENGTH) {
                    LOGGER.log(Level.WARNING,
                            "CV text extraction rejected because text is too short. "
                            + "cvApplyId={0}, fileName={1}, extension={2}, "
                            + "method={3}, extractedTextLength={4}",
                            new Object[]{
                                safeLogValue(cvApplyId),
                                safeLogValue(fileName),
                                safeLogValue(extension),
                                safeLogValue(extractionMethod),
                                textLength
                            });
                    throw new IllegalArgumentException(UNREADABLE_CV_MESSAGE);
                }
                return text.trim();
            } catch (Exception ex) {
                logCvFileExtractionFailure(cvApplyId, fileName,
                        extension, extractionMethod, ex);
                throw ex;
            }
        }
    }

    private boolean saveSuccessfulResult(CvApplyDAO cvApplyDAO,
            CvMatchResultDAO matchResultDAO, CvApply application,
            CvMatchResult result) {
        String cvApplyId = safeLogValue(application.getCvId());
        long saveStartedAt = System.nanoTime();
        boolean resultSaved = matchResultDAO.saveOrUpdate(result);
        LOGGER.log(Level.INFO,
                "AI Matching saveOrUpdate result. cvApplyId={0}, success={1}, durationMs={2}",
                new Object[]{cvApplyId, resultSaved,
                    elapsedMillis(saveStartedAt)});
        long scoreUpdateStartedAt = System.nanoTime();
        boolean scoreUpdated = resultSaved
                && cvApplyDAO.updateScore(
                        application.getCvId(),
                        result.getTotalScore());
        LOGGER.log(Level.INFO,
                "AI Matching score update result. cvApplyId={0}, attempted={1}, success={2}, durationMs={3}",
                new Object[]{cvApplyId, resultSaved, scoreUpdated,
                    elapsedMillis(scoreUpdateStartedAt)});
        return resultSaved && scoreUpdated;
    }

    private void logScoreCalculated(CvApply application,
            CvMatchResult result, long durationMs) {
        LOGGER.log(Level.INFO,
                "AI Matching score calculated. cvApplyId={0}, totalScore={1}, skillScore={2}, durationMs={3}",
                new Object[]{safeLogValue(application.getCvId()),
                    result == null ? null : result.getTotalScore(),
                    result == null ? null : result.getSkillScore(),
                    durationMs});
    }

    private void redirectToApplications(HttpServletRequest request,
            HttpServletResponse response, String jobId, String status,
            int systemMatched, int attachedMatched,
            int skipped, int failed) throws IOException {
        String encodedJobId = URLEncoder.encode(
                jobId, StandardCharsets.UTF_8);
        int totalMatched = systemMatched + attachedMatched;
        int unprocessed = skipped + failed;
        String url = request.getContextPath()
                + "/recruiter/job-applications?jobId=" + encodedJobId
                + "&matchingStatus=" + status
                + "&matched=" + totalMatched
                + "&systemMatched=" + systemMatched
                + "&attachedMatched=" + attachedMatched
                + "&skipped=" + skipped
                + "&failed=" + failed
                + "&unprocessed=" + unprocessed;
        LOGGER.log(Level.INFO,
                "AI Matching redirect. status={0}, matched={1}, systemMatched={2}, attachedMatched={3}, skipped={4}, failed={5}, url={6}",
                new Object[]{status, totalMatched, systemMatched,
                    attachedMatched, skipped, failed, url});
        response.sendRedirect(url);
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private void logCvFileExtractionStart(String cvApplyId, String fileName,
            String extension, String extractionMethod) {
        LOGGER.log(Level.INFO,
                "CV text extraction started. cvApplyId={0}, fileName={1}, "
                + "extension={2}, method={3}",
                new Object[]{
                    safeLogValue(cvApplyId),
                    safeLogValue(fileName),
                    safeLogValue(extension),
                    safeLogValue(extractionMethod)
                });
    }

    private void logCvFileExtractionSuccess(String cvApplyId, String fileName,
            String extension, String extractionMethod, int extractedTextLength) {
        LOGGER.log(Level.INFO,
                "CV text extraction completed. cvApplyId={0}, fileName={1}, "
                + "extension={2}, method={3}, extractedTextLength={4}",
                new Object[]{
                    safeLogValue(cvApplyId),
                    safeLogValue(fileName),
                    safeLogValue(extension),
                    safeLogValue(extractionMethod),
                    extractedTextLength
                });
    }

    private void logCvFileExtractionFailure(String cvApplyId, String fileName,
            String extension, String extractionMethod, Exception exception) {
        LOGGER.log(Level.WARNING,
                "CV text extraction failed. cvApplyId={0}, fileName={1}, "
                + "extension={2}, method={3}, error={4}",
                new Object[]{
                    safeLogValue(cvApplyId),
                    safeLogValue(fileName),
                    safeLogValue(extension),
                    safeLogValue(extractionMethod),
                    safeLogValue(exception == null
                            ? null : exception.getMessage())
                });
    }

    private static String safeLogValue(String value) {
        if (value == null || value.isBlank()) {
            return "UNKNOWN";
        }
        return value.replaceAll("\\s+", " ").trim();
    }

    private static long elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000L;
    }
}
