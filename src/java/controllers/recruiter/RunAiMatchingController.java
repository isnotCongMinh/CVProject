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
import service.matching.RecruiterAiMatchingBatchExecutor;
import service.matching.RecruiterAiMatchingBatchExecutor.BatchPlan;
import service.matching.RecruiterAiMatchingBatchExecutor.BatchSummary;
import service.matching.RecruiterAiMatchingBatchExecutor.ProcessingOutcome;
import service.matching.extraction.AiCvExtractionService;
import utils.CvFileTextExtractor;
import utils.CvFileResourceResolver;
import utils.CvFileResourceResolver.ResolvedCvFile;
import utils.RecruiterJobAccessUtils;

@WebServlet(name = "RunAiMatchingController", urlPatterns = {
    "/recruiter/run-ai-matching"
})
public class RunAiMatchingController extends HttpServlet {

    private static final int MATCH_LOCK_COUNT = 64;
    private static final Object[] MATCH_LOCKS = createMatchLocks();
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
                    "upgrade-required", BatchSummary.empty());
            return;
        }

        CvApplyDAO cvApplyDAO = new CvApplyDAO();
        RecruiterAiMatchingBatchExecutor batchExecutor
                = new RecruiterAiMatchingBatchExecutor();
        BatchSummary summary = BatchSummary.empty();
        long batchStartedAt = System.nanoTime();

        try {
            LOGGER.log(Level.INFO,
                    "AI Matching UI batch started. jobId={0}",
                    safeLogValue(jobId));
            long applicationLoadStartedAt = System.nanoTime();
            List<CvApply> allApplications
                    = cvApplyDAO.getCvApplicationsByJobId(jobId);
            List<CvApply> applications
                    = cvApplyDAO.getPendingApplicationsWithoutCompletedMatch(
                            jobId);
            int pendingApplicationCount = (int) allApplications.stream()
                    .filter(RecruiterAiMatchingBatchExecutor::isPending)
                    .count();
            LOGGER.log(Level.INFO,
                    "AI Matching applications loaded. jobId={0}, total={1}, pending={2}, unmatchedPending={3}, durationMs={4}",
                    new Object[]{safeLogValue(jobId), allApplications.size(),
                        pendingApplicationCount, applications.size(),
                        elapsedMillis(applicationLoadStartedAt)});
            BatchPlan batchPlan = batchExecutor.prepare(applications);
            summary = BatchSummary.fromPlan(batchPlan);
            LOGGER.log(Level.INFO,
                    "AI Matching eligibility prepared. jobId={0}, totalApplications={1}, pendingEligible={2}, skippedNonPending={3}",
                    new Object[]{safeLogValue(jobId),
                        batchPlan.getTotalApplications(),
                        batchPlan.getPendingEligibleCount(),
                        batchPlan.getSkippedNonPendingCount()});

            if (batchPlan.getPendingEligibleCount() == 0) {
                LOGGER.log(Level.INFO,
                        "AI Matching batch skipped because no unmatched pending application exists. jobId={0}",
                        safeLogValue(jobId));
                redirectToApplications(request, response, jobId,
                        pendingApplicationCount > 0
                                ? "already-matched" : "no-pending",
                        summary);
                return;
            }

            Job configuredJob = jobDAO.getJobById(jobId);
            try {
                JobMatchingCriteria.requireAnyActive(configuredJob,
                        new SkillDAO().getJobSkills(jobId));
            } catch (IllegalArgumentException e) {
                redirectToApplications(request, response, jobId,
                        "configuration-error", summary);
                return;
            }

            CvMatchResultDAO matchResultDAO = new CvMatchResultDAO();
            CvMatchingService matchingService = new CvMatchingService();
            AiCvExtractionService extractionService
                    = new AiCvExtractionService();

            summary = batchExecutor.execute(batchPlan,
                    application -> processApplication(request, cvApplyDAO,
                            matchResultDAO, matchingService,
                            extractionService, jobId, application));

            String status = resolveBatchStatus(summary);
            LOGGER.log(Level.INFO,
                    "AI Matching UI batch completed. jobId={0}, status={1}, totalApplications={2}, pendingEligible={3}, success={4}, failed={5}, skippedNonPending={6}, skippedStatusChanged={7}, skippedUnsupported={8}, totalDurationMs={9}",
                    new Object[]{safeLogValue(jobId), status,
                        summary.getTotalApplications(),
                        summary.getPendingEligibleCount(),
                        summary.getSuccessCount(),
                        summary.getFailedCount(),
                        summary.getSkippedNonPendingCount(),
                        summary.getSkippedStatusChangedCount(),
                        summary.getSkippedUnsupportedCount(),
                        elapsedMillis(batchStartedAt)});
            redirectToApplications(request, response, jobId, status, summary);
        } catch (RuntimeException e) {
            LOGGER.log(Level.WARNING,
                    "AI Matching UI batch failed before redirect. jobId={0}, durationMs={1}, exceptionClass={2}, message={3}",
                    new Object[]{safeLogValue(jobId),
                        elapsedMillis(batchStartedAt),
                        e.getClass().getName(), safeLogValue(e.getMessage())});
            LOGGER.log(Level.WARNING,
                    "AI Matching UI batch root-cause stack trace for jobId="
                    + safeLogValue(jobId), e);
            redirectToApplications(request, response, jobId, "error", summary);
        }
    }

    private ProcessingOutcome processApplication(HttpServletRequest request,
            CvApplyDAO cvApplyDAO, CvMatchResultDAO matchResultDAO,
            CvMatchingService matchingService,
            AiCvExtractionService extractionService,
            String jobId, CvApply application) throws Exception {
        int lockIndex = Math.floorMod(
                (jobId + '\u0000' + application.getCvId()).hashCode(),
                MATCH_LOCKS.length);
        synchronized (MATCH_LOCKS[lockIndex]) {
            return processApplicationWithLock(request, cvApplyDAO,
                    matchResultDAO, matchingService, extractionService,
                    jobId, application);
        }
    }

    private ProcessingOutcome processApplicationWithLock(
            HttpServletRequest request,
            CvApplyDAO cvApplyDAO, CvMatchResultDAO matchResultDAO,
            CvMatchingService matchingService,
            AiCvExtractionService extractionService,
            String jobId, CvApply application) throws Exception {
        String cvApplyId = safeLogValue(application.getCvId());
        String applyType = String.valueOf(application.getApplyType());
        long applicationStartedAt = System.nanoTime();
        ProcessingOutcome outcome = ProcessingOutcome.FAILED;
        LOGGER.log(Level.INFO,
                "AI Matching application processing started. cvApplyId={0}, applyType={1}, status={2}",
                new Object[]{cvApplyId, applyType,
                    String.valueOf(application.getStatus())});
        try {
            // A second defensive gate before any file read, Gemini call or
            // scoring. Re-read the row because the status may have changed
            // after the initial batch list was loaded.
            if (!RecruiterAiMatchingBatchExecutor.isPending(application)) {
                outcome = ProcessingOutcome.STATUS_CHANGED;
                return outcome;
            }
            CvApply currentApplication = cvApplyDAO.getById(
                    application.getCvId());
            if (!RecruiterAiMatchingBatchExecutor.isPending(
                    currentApplication)) {
                LOGGER.log(Level.INFO,
                        "AI Matching application skipped before processing because status changed. cvApplyId={0}, currentStatus={1}",
                        new Object[]{cvApplyId,
                            currentApplication == null
                                    ? "NOT_FOUND"
                                    : String.valueOf(
                                            currentApplication.getStatus())});
                outcome = ProcessingOutcome.STATUS_CHANGED;
                return outcome;
            }
            if (matchResultDAO.hasCompletedResult(
                    application.getCvId(), jobId)) {
                LOGGER.log(Level.INFO,
                        "AI Matching application skipped because a completed result already exists. cvApplyId={0}",
                        cvApplyId);
                outcome = ProcessingOutcome.ALREADY_MATCHED;
                return outcome;
            }
            if (application.getApplyType() == ApplyType.SYSTEM_CV) {
                outcome = handleSystemCvMatching(cvApplyDAO, matchResultDAO,
                        matchingService, jobId, application);
            } else if (application.getApplyType() == ApplyType.ATTACHED_CV) {
                outcome = handleAttachedCvMatching(request, cvApplyDAO,
                        matchResultDAO, matchingService,
                        extractionService, jobId, application);
            } else {
                outcome = ProcessingOutcome.SKIPPED_UNSUPPORTED;
            }
            return outcome;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING,
                    "AI Matching application failed. cvApplyId={0}, applyType={1}, exceptionClass={2}, message={3}",
                    new Object[]{cvApplyId, applyType,
                        e.getClass().getName(), safeLogValue(e.getMessage())});
            LOGGER.log(Level.WARNING,
                    "AI Matching root-cause stack trace for cvApplyId="
                    + cvApplyId, e);
            throw e;
        } finally {
            LOGGER.log(Level.INFO,
                    "AI Matching application final status. cvApplyId={0}, applyType={1}, status={2}, totalDurationMs={3}",
                    new Object[]{cvApplyId, applyType, outcome,
                        elapsedMillis(applicationStartedAt)});
        }
    }

    /**
     * Keeps the existing matching path for CVs created inside the system.
     */
    private ProcessingOutcome handleSystemCvMatching(CvApplyDAO cvApplyDAO,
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
                application, result, ProcessingOutcome.SYSTEM_MATCHED);
    }

    /**
     * Handles attached PDF/DOCX CVs by extracting text, running Gemini
     * extraction layer, and then sending normalized data to rule-based scoring.
     */
    private ProcessingOutcome handleAttachedCvMatching(
            HttpServletRequest request,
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
                application, result, ProcessingOutcome.ATTACHED_MATCHED);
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

    private ProcessingOutcome saveSuccessfulResult(CvApplyDAO cvApplyDAO,
            CvMatchResultDAO matchResultDAO, CvApply application,
            CvMatchResult result, ProcessingOutcome successOutcome) {
        String cvApplyId = safeLogValue(application.getCvId());

        // Re-read the current row immediately before persistence. A recruiter
        // may approve/reject the application while the matching work is still
        // running; in that case the calculated result must not be written.
        CvApply currentApplication = cvApplyDAO.getById(application.getCvId());
        if (!RecruiterAiMatchingBatchExecutor.isPending(currentApplication)) {
            LOGGER.log(Level.INFO,
                    "AI Matching persistence skipped because application status changed. cvApplyId={0}, currentStatus={1}",
                    new Object[]{cvApplyId,
                        currentApplication == null
                                ? "NOT_FOUND"
                                : String.valueOf(currentApplication.getStatus())});
            return ProcessingOutcome.STATUS_CHANGED;
        }

        long saveStartedAt = System.nanoTime();
        boolean committed
                = matchResultDAO.saveOrUpdateAndUpdateApplicationScore(
                        cvApplyDAO, result);
        LOGGER.log(Level.INFO,
                "AI Matching persistence transaction committed. cvApplyId={0}, success={1}, durationMs={2}",
                new Object[]{cvApplyId, committed,
                    elapsedMillis(saveStartedAt)});
        if (committed) {
            return successOutcome;
        }

        CvApply latestApplication = cvApplyDAO.getById(application.getCvId());
        if (!RecruiterAiMatchingBatchExecutor.isPending(latestApplication)) {
            LOGGER.log(Level.INFO,
                    "AI Matching persistence transaction rolled back because application status changed. cvApplyId={0}, currentStatus={1}",
                    new Object[]{cvApplyId,
                        latestApplication == null
                                ? "NOT_FOUND"
                                : String.valueOf(latestApplication.getStatus())});
            return ProcessingOutcome.STATUS_CHANGED;
        }
        return ProcessingOutcome.FAILED;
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
            BatchSummary summary) throws IOException {
        String encodedJobId = URLEncoder.encode(
                jobId, StandardCharsets.UTF_8);
        int totalMatched = summary.getSuccessCount();
        int unprocessed = summary.getSkippedCount()
                + summary.getFailedCount();
        String url = request.getContextPath()
                + "/recruiter/job-applications?jobId=" + encodedJobId
                + "&matchingStatus=" + status
                + "&matched=" + totalMatched
                + "&systemMatched=" + summary.getSystemMatchedCount()
                + "&attachedMatched=" + summary.getAttachedMatchedCount()
                + "&failed=" + summary.getFailedCount()
                + "&skipped=" + summary.getSkippedCount()
                + "&skippedNonPending="
                + summary.getSkippedNonPendingCount()
                + "&skippedStatusChanged="
                + summary.getSkippedStatusChangedCount()
                + "&skippedUnsupported="
                + summary.getSkippedUnsupportedCount()
                + "&alreadyMatched=" + summary.getAlreadyMatchedCount()
                + "&totalApplications=" + summary.getTotalApplications()
                + "&pendingEligible=" + summary.getPendingEligibleCount()
                + "&unprocessed=" + unprocessed;
        LOGGER.log(Level.INFO,
                "AI Matching redirect. status={0}, matched={1}, pendingEligible={2}, skippedNonPending={3}, skippedStatusChanged={4}, failed={5}, url={6}",
                new Object[]{status, totalMatched,
                    summary.getPendingEligibleCount(),
                    summary.getSkippedNonPendingCount(),
                    summary.getSkippedStatusChangedCount(),
                    summary.getFailedCount(), url});
        response.sendRedirect(url);
    }

    private String resolveBatchStatus(BatchSummary summary) {
        if (summary.getPendingEligibleCount() == 0) {
            return "no-pending";
        }
        if (summary.getFailedCount() > 0
                && summary.getSuccessCount() == 0) {
            return "error";
        }
        if (summary.getFailedCount() > 0
                || summary.getSkippedUnsupportedCount() > 0) {
            return "partial";
        }
        return "success";
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static Object[] createMatchLocks() {
        Object[] locks = new Object[MATCH_LOCK_COUNT];
        for (int index = 0; index < locks.length; index++) {
            locks[index] = new Object();
        }
        return locks;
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
