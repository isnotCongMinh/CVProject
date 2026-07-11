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
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.CvExtractedData;
import model.CvMatchResult;
import model.User;
import model.cvapply.CvApply;
import service.matching.CvMatchingService;
import service.matching.extraction.AiCvExtractionService;
import utils.CvFileTextExtractor;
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
                    "pro-required", 0, 0, 0, 0);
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

        try {
            List<CvApply> applications
                    = cvApplyDAO.getCvApplicationsByJobId(jobId);
            for (CvApply application : applications) {
                try {
                    if (application.getApplyType() == ApplyType.SYSTEM_CV) {
                        if (handleSystemCvMatching(cvApplyDAO, matchResultDAO,
                                matchingService, jobId, application)) {
                            systemMatchedCount++;
                        } else {
                            failedCount++;
                        }
                    } else if (application.getApplyType()
                            == ApplyType.ATTACHED_CV) {
                        if (handleAttachedCvMatching(request, cvApplyDAO,
                                matchResultDAO, matchingService,
                                extractionService, jobId, application)) {
                            attachedMatchedCount++;
                        } else {
                            failedCount++;
                        }
                    } else {
                        skippedCount++;
                    }
                } catch (Exception e) {
                    failedCount++;
                    LOGGER.log(Level.WARNING,
                            "AI Matching failed for cvApplyId={0}. Error: {1}",
                            new Object[]{
                                safeLogValue(application.getCvId()),
                                safeLogValue(e.getMessage())
                            });
                }
            }

            int totalMatched = systemMatchedCount + attachedMatchedCount;
            String status = failedCount == 0 && skippedCount == 0
                    ? "success"
                    : totalMatched > 0 ? "partial" : "error";
            redirectToApplications(request, response, jobId, status,
                    systemMatchedCount, attachedMatchedCount,
                    skippedCount, failedCount);
        } catch (RuntimeException e) {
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
        CvMatchResult result = matchingService.match(jobId, application);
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
        String rawText = extractAttachedCvText(request, application);

        CvExtractedData extractedData = extractionService.extractCvData(
                rawText, "jobId=" + jobId, application.getCvId());
        CvMatchResult result = matchingService.matchExtractedCv(
                jobId, application, extractedData);
        return saveSuccessfulResult(cvApplyDAO, matchResultDAO,
                application, result);
    }

    /**
     * Resolves the uploaded attached CV path and extracts raw text from PDF
     * or DOCX. DOC and other file types are rejected before Gemini is called.
     */
    private String extractAttachedCvText(HttpServletRequest request,
            CvApply application) throws Exception {
        File file = resolveAttachedCvFile(request,
                application.getAttachmentUrl());
        CvFileTextExtractor extractor = new CvFileTextExtractor();
        String extension = extractor.getFileExtension(file);
        String extractionMethod = extractor.getExtractionMethod(file);
        String cvApplyId = application.getCvId();
        String fileName = file.getName();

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

    private boolean saveSuccessfulResult(CvApplyDAO cvApplyDAO,
            CvMatchResultDAO matchResultDAO, CvApply application,
            CvMatchResult result) {
        boolean resultSaved = matchResultDAO.saveOrUpdate(result);
        boolean scoreUpdated = resultSaved
                && cvApplyDAO.updateScore(
                        application.getCvId(),
                        result.getTotalScore());
        return resultSaved && scoreUpdated;
    }

    private File resolveAttachedCvFile(HttpServletRequest request,
            String attachmentUrl) {
        String resourcePath = toResourcePath(request, attachmentUrl);
        if (resourcePath == null) {
            throw new IllegalArgumentException("Attached CV file is missing.");
        }

        String relativePath = resourcePath.startsWith("/")
                ? resourcePath.substring(1)
                : resourcePath;
        Path normalizedRelativePath = Path.of(relativePath).normalize();
        if (normalizedRelativePath.isAbsolute()
                || normalizedRelativePath.startsWith("..")) {
            throw new IllegalArgumentException("Attached CV file path is invalid.");
        }

        List<Path> roots = new ArrayList<>();
        String realRoot = getServletContext().getRealPath("/");
        if (realRoot != null) {
            roots.add(Path.of(realRoot));
        }
        roots.add(resolveSourceWebRoot(Path.of(System.getProperty("user.dir"))));
        try {
            roots.add(resolveSourceWebRoot(Path.of(
                    RunAiMatchingController.class
                            .getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI())));
        } catch (Exception ignored) {
        }

        for (Path root : roots) {
            if (root == null) {
                continue;
            }
            Path normalizedRoot = root.toAbsolutePath().normalize();
            Path candidate = normalizedRoot
                    .resolve(normalizedRelativePath)
                    .normalize();
            if (candidate.startsWith(normalizedRoot)
                    && Files.isRegularFile(candidate)) {
                return candidate.toFile();
            }
        }
        throw new IllegalArgumentException("Attached CV file does not exist.");
    }

    private String toResourcePath(HttpServletRequest request, String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return null;
        }
        String lowerValue = normalized.toLowerCase();
        if (lowerValue.startsWith("http://")
                || lowerValue.startsWith("https://")) {
            throw new IllegalArgumentException(
                    "Attached CV file must be a local PDF or DOCX file.");
        }

        normalized = normalized.replace("\\", "/");
        String contextPath = request.getContextPath();
        if (!contextPath.isBlank()
                && (normalized.equals(contextPath)
                || normalized.startsWith(contextPath + "/"))) {
            normalized = normalized.substring(contextPath.length());
        } else {
            String contextName = contextPath.startsWith("/")
                    ? contextPath.substring(1)
                    : contextPath;
            if (!contextName.isBlank()
                    && normalized.startsWith(contextName + "/")) {
                normalized = normalized.substring(contextName.length());
            }
        }
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }

        Path resourcePath = Path.of(normalized.substring(1)).normalize();
        if (resourcePath.isAbsolute() || resourcePath.startsWith("..")) {
            return null;
        }
        return "/" + resourcePath.toString().replace("\\", "/");
    }

    private Path resolveSourceWebRoot(Path start) {
        Path projectRoot = findProjectRoot(start);
        return projectRoot == null ? null : projectRoot.resolve("web");
    }

    private Path findProjectRoot(Path start) {
        Path current = start.toAbsolutePath().normalize();
        if (!Files.isDirectory(current)) {
            current = current.getParent();
        }
        for (int i = 0; current != null && i < 10; i++) {
            if (Files.isDirectory(current.resolve("web"))
                    && Files.isDirectory(current.resolve("src"))) {
                return current;
            }
            current = current.getParent();
        }
        return null;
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
}
