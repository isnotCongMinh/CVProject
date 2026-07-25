package service.matching;

import dal.candidate.CandidateDAO;
import dal.cv.CertificateDAO;
import dal.cv.CvAttachmentDAO;
import dal.cv.CvDAO;
import dal.cv.EducationDAO;
import dal.cv.ProjectDAO;
import dal.cv.WorkExperienceDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import jakarta.servlet.ServletContext;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Candidate;
import model.CvExtractedData;
import model.CvMatchResult;
import model.Job;
import model.Skill;
import model.cv.Cv;
import model.cv.CvAttachment;
import model.cvapply.CvApply;
import service.matching.extraction.AiCvExtractionService;
import service.matching.semantic.SemanticSkillMatchingException;
import utils.AiMatchingDisplayTextFormatter;
import utils.CandidateAiMatchingDisplayTextFormatter;
import utils.CvFileResourceResolver;
import utils.CvFileResourceResolver.CvFileTooLargeException;
import utils.CvFileResourceResolver.ResolvedCvFile;
import utils.CvFileResourceResolver.UnsupportedCvFileException;
import utils.CvFileTextExtractor;

/**
 * Read-only candidate preview adapter around the shared recruiter extraction
 * and rule-based matching pipeline.
 */
public class CandidateAiMatchingPreviewService {

    public static final String SOURCE_SYSTEM_CV = "system_cv";
    public static final String SOURCE_EXISTING_UPLOAD
            = "existing_uploaded_cv";
    public static final String SOURCE_NEW_UPLOAD = "new_uploaded_file";

    private static final Logger LOGGER = Logger.getLogger(
            CandidateAiMatchingPreviewService.class.getName());
    private static final int MIN_EXTRACTED_CV_TEXT_LENGTH = 30;
    private static final String SUPPORTED_FILE_MESSAGE
            = "Hiện tại hệ thống chỉ hỗ trợ AI Matching cho file PDF và DOCX.";
    private static final String UNREADABLE_FILE_MESSAGE
            = "Không thể đọc nội dung CV. Vui lòng kiểm tra lại file.";
    private static final String INSUFFICIENT_CV_DATA_MESSAGE
            = "Tài liệu không chứa đủ thông tin CV để thực hiện AI Matching.";
    private static final String CV_SCORING_FAILED_MESSAGE
            = "Không thể chấm điểm dữ liệu CV đã trích xuất.";
    private static final String AI_BUSY_MESSAGE
            = "Dịch vụ AI đang bận. Vui lòng thử lại sau.";
    private static final String AI_TIMEOUT_MESSAGE
            = "Quá trình phân tích mất nhiều thời gian hơn dự kiến. Vui lòng thử lại.";
    private static final String JOB_CONFIGURATION_MESSAGE
            = "Tin tuyển dụng chưa có tiêu chí đánh giá cho AI Matching.";

    private static final String TECHNICAL_MATCHED_PREFIX
            = "Technical matched skills:";
    private static final String LANGUAGE_MATCHED_PREFIX
            = "Language matched skills:";
    private static final String TECHNICAL_MISSING_PREFIX
            = "Technical missing skills:";
    private static final String LANGUAGE_MISSING_PREFIX
            = "Language missing skills:";

    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final CvDAO cvDAO = new CvDAO();
    private final CvAttachmentDAO cvAttachmentDAO = new CvAttachmentDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final WorkExperienceDAO workExperienceDAO
            = new WorkExperienceDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final EducationDAO educationDAO = new EducationDAO();
    private final CertificateDAO certificateDAO = new CertificateDAO();
    private final AiCvExtractionService extractionService
            = new AiCvExtractionService();

    /**
     * Keeps the Case 2 method signature for system CV callers.
     */
    public PreviewResult preview(String userId, String jobId, String cvId) {
        return previewSystemCv(userId, jobId, cvId);
    }

    public PreviewResult previewSystemCv(String userId, String jobId,
            String cvId) {
        PreviewContext context = loadContext(userId, jobId);
        Cv cv = cvDAO.getDetailCv(cvId);
        if (cv == null) {
            throw new PreviewNotFoundException("Không tìm thấy CV đã chọn.");
        }
        if (!Objects.equals(
                context.candidate.getCandidateId(), cv.getCandidateId())) {
            throw new PreviewAccessDeniedException(
                    "Bạn không có quyền phân tích CV này.");
        }

        List<Skill> jobSkills = skillDAO.getJobSkills(jobId);
        List<Skill> cvSkills = skillDAO.getListSkillByCvId(cvId);
        final CvMatchResult matchResult;
        try {
            matchResult = CvMatchingService.matchSystemCv(
                    context.job, cv, jobSkills, cvSkills,
                    workExperienceDAO.getListWorkExperienceByCvId(cvId),
                    projectDAO.getListProjectByCvId(cvId),
                    educationDAO.getListEducationByCvId(cvId),
                    certificateDAO.getListCertificateByCvId(cvId));
        } catch (SemanticSkillMatchingException e) {
            throw mapAiFailure(e);
        }

        return new PreviewResult(SOURCE_SYSTEM_CV, cv.getCvId(),
                cv.getFullName(), context.job, matchResult);
    }

    public PreviewResult previewExistingUploadedCv(String userId,
            String jobId, String attachmentId, ServletContext servletContext,
            String contextPath) {
        PreviewContext context = loadContext(userId, jobId);
        CvAttachment attachment = cvAttachmentDAO.getByIdAndCandidateId(
                attachmentId, context.candidate.getCandidateId());
        if (attachment == null) {
            throw new PreviewAccessDeniedException(
                    "Bạn không có quyền phân tích CV upload này.");
        }

        try (ResolvedCvFile resolvedFile
                = CvFileResourceResolver.resolveStoredFile(
                        servletContext, contextPath,
                        attachment.getUrl(), true)) {
            return previewUploadedFile(context, SOURCE_EXISTING_UPLOAD,
                    attachment.getCvAttachmentsId(),
                    resolvedFile.getFileName(), resolvedFile.getFile());
        } catch (UnsupportedCvFileException e) {
            throw fileError("unsupported_file", SUPPORTED_FILE_MESSAGE, e);
        } catch (CvFileTooLargeException e) {
            throw fileError("file_too_large", e.getMessage(), e);
        } catch (PreviewOperationException e) {
            throw e;
        } catch (IOException | IllegalArgumentException e) {
            throw fileError("unreadable_file", UNREADABLE_FILE_MESSAGE, e);
        }
    }

    public PreviewResult previewNewUploadedFile(String userId, String jobId,
            File temporaryFile, String originalFileName) {
        PreviewContext context = loadContext(userId, jobId);
        return previewUploadedFile(context, SOURCE_NEW_UPLOAD, null,
                originalFileName, temporaryFile);
    }

    private PreviewResult previewUploadedFile(PreviewContext context,
            String sourceType, String responseCvId, String fileName,
            File file) {
        final String extension;
        try {
            extension = CvFileResourceResolver
                    .requireSupportedExtension(fileName);
        } catch (UnsupportedCvFileException e) {
            throw fileError("unsupported_file", SUPPORTED_FILE_MESSAGE, e);
        }

        String rawText = extractReadableText(file, extension);
        CvExtractedData extractedData;
        String previewReference = "candidate-preview-" + UUID.randomUUID();
        try {
            extractedData = extractionService.extractCvData(rawText,
                    "jobId=" + context.job.getJobId(), previewReference);
        } catch (Exception e) {
            throw mapAiFailure(e);
        }

        CvApply transientCv = new CvApply();
        transientCv.setCvId(previewReference);
        transientCv.setJobId(context.job.getJobId());
        transientCv.setCandidateId(context.candidate.getCandidateId());
        transientCv.setFullName(fileName);

        try {
            List<Skill> jobSkills = skillDAO.getJobSkills(
                    context.job.getJobId());
            CvMatchResult result = CvMatchingService.matchExtractedCv(
                    context.job, transientCv, jobSkills, extractedData);
            return new PreviewResult(sourceType, responseCvId,
                    fileName, context.job, result);
        } catch (SemanticSkillMatchingException e) {
            throw mapAiFailure(e);
        } catch (IllegalArgumentException e) {
            throw mapScoringFailure(e);
        }
    }

    private String extractReadableText(File file, String extension) {
        try {
            CvFileTextExtractor extractor = new CvFileTextExtractor();
            String actualExtension = extractor.getFileExtension(file);
            if (!extension.equals(actualExtension)) {
                throw new UnsupportedCvFileException(
                        SUPPORTED_FILE_MESSAGE);
            }
            String text = extractor.extractText(file);
            if (text == null
                    || text.trim().length() < MIN_EXTRACTED_CV_TEXT_LENGTH) {
                throw new IllegalArgumentException(UNREADABLE_FILE_MESSAGE);
            }
            return text.trim();
        } catch (UnsupportedCvFileException e) {
            throw fileError("unsupported_file", SUPPORTED_FILE_MESSAGE, e);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING,
                    "Candidate preview CV text extraction failed. "
                    + "extension={0}, errorType={1}",
                    new Object[]{extension,
                        e.getClass().getSimpleName()});
            throw fileError("unreadable_file", UNREADABLE_FILE_MESSAGE, e);
        }
    }

    private PreviewOperationException mapAiFailure(Exception exception) {
        String details = collectExceptionText(exception)
                .toLowerCase(Locale.ROOT);
        if (exception instanceof SemanticSkillMatchingException
                || details.contains("semantic skill")) {
            return new PreviewOperationException(503,
                    "semantic_skill_unavailable",
                    SemanticSkillMatchingException.PUBLIC_MESSAGE,
                    exception);
        }
        if (details.contains("timeout")
                || details.contains("timed out")) {
            return new PreviewOperationException(504, "ai_timeout",
                    AI_TIMEOUT_MESSAGE, exception);
        }
        if (details.contains("http 429")
                || details.contains("http 500")
                || details.contains("http 502")
                || details.contains("http 503")
                || details.contains("high demand")
                || details.contains("overloaded")
                || details.contains("resource exhausted")) {
            return new PreviewOperationException(503, "ai_busy",
                    AI_BUSY_MESSAGE, exception);
        }
        return new PreviewOperationException(503, "ai_unavailable",
                AI_BUSY_MESSAGE, exception);
    }

    private PreviewOperationException mapScoringFailure(
            IllegalArgumentException exception) {
        String details = collectExceptionText(exception)
                .toLowerCase(Locale.ROOT);
        LOGGER.log(Level.WARNING,
                "Candidate preview scoring failed. errorType={0}, message={1}",
                new Object[]{exception.getClass().getSimpleName(),
                    exception.getMessage()});
        if (details.contains("did not return enough cv data for scoring")) {
            return new PreviewOperationException(422,
                    "insufficient_cv_data",
                    INSUFFICIENT_CV_DATA_MESSAGE, exception);
        }
        return new PreviewOperationException(422,
                "cv_scoring_failed",
                CV_SCORING_FAILED_MESSAGE, exception);
    }

    private String collectExceptionText(Throwable throwable) {
        StringBuilder details = new StringBuilder();
        Throwable current = throwable;
        for (int depth = 0; current != null && depth < 5; depth++) {
            if (current.getMessage() != null) {
                details.append(' ').append(current.getMessage());
            }
            current = current.getCause();
        }
        return details.toString();
    }

    private PreviewOperationException fileError(String code, String message,
            Throwable cause) {
        return new PreviewOperationException(400, code, message, cause);
    }

    private PreviewContext loadContext(String userId, String jobId) {
        Candidate candidate = candidateDAO.getCandidateDetailByUserId(userId);
        if (candidate == null || candidate.getCandidateId() == null) {
            throw new PreviewAccessDeniedException(
                    "Không tìm thấy hồ sơ ứng viên của tài khoản hiện tại.");
        }
        Job job = jobDAO.getJobDetail(jobId);
        if (job == null) {
            throw new PreviewNotFoundException(
                    "Không tìm thấy tin tuyển dụng.");
        }
        try {
            JobMatchingCriteria.requireAnyActive(job,
                    skillDAO.getJobSkills(jobId));
        } catch (IllegalArgumentException e) {
            throw new PreviewOperationException(400,
                    "job_matching_not_configured",
                    JOB_CONFIGURATION_MESSAGE, e);
        }
        return new PreviewContext(candidate, job);
    }

    private static List<String> extractSkillGroup(String text,
            String prefix) {
        List<String> values = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return values;
        }
        for (String line : text.split("\\R")) {
            String normalizedLine = line == null ? "" : line.trim();
            if (!normalizedLine.startsWith(prefix)) {
                continue;
            }
            String skillText = normalizedLine.substring(prefix.length()).trim();
            if (skillText.isEmpty()) {
                return values;
            }
            for (String skill : skillText.split(",")) {
                if (skill != null && !skill.isBlank()) {
                    values.add(skill.trim());
                }
            }
            return values;
        }
        return values;
    }

    private static final class PreviewContext {

        private final Candidate candidate;
        private final Job job;

        private PreviewContext(Candidate candidate, Job job) {
            this.candidate = candidate;
            this.job = job;
        }
    }

    public static final class PreviewResult {

        private final boolean success = true;
        private final String cvSourceType;
        private final String cvId;
        private final String cvName;
        private final String jobId;
        private final String jobTitle;
        private final Double totalScore;
        private final Double skillScore;
        private final Double experienceScore;
        private final Double projectScore;
        private final Double educationScore;
        private final Double languageScore;
        private final double technicalWeight;
        private final double experienceWeight;
        private final double projectWeight;
        private final double educationWeight;
        private final double languageWeight;
        private final boolean technicalActive;
        private final boolean experienceActive;
        private final boolean projectActive;
        private final boolean educationActive;
        private final boolean languageActive;
        private final List<String> matchedTechnicalSkills;
        private final List<String> matchedLanguageSkills;
        private final List<String> missingTechnicalSkills;
        private final List<String> missingLanguageSkills;
        private final List<String> missingSkillItems;
        private final List<String> relatedSkillItems;
        private final List<String> evidenceItems;
        private final List<String> optimizationSteps;
        private final List<String> strengths;
        private final List<String> weaknesses;
        private final String comment;
        private final String overview;

        private PreviewResult(String cvSourceType, String cvId,
                String cvName, Job job, CvMatchResult result) {
            this.cvSourceType = cvSourceType;
            this.cvId = cvId;
            this.cvName = cvName;
            jobId = job.getJobId();
            jobTitle = job.getTitle();
            totalScore = result.getTotalScore();
            skillScore = result.getSkillScore();
            experienceScore = result.getExperienceScore();
            projectScore = result.getProjectScore();
            educationScore = result.getEducationScore();
            languageScore = result.getLanguageScore();
            technicalWeight = result.getTechnicalWeight();
            experienceWeight = result.getExperienceWeight();
            projectWeight = result.getProjectWeight();
            educationWeight = result.getEducationWeight();
            languageWeight = result.getLanguageWeight();
            technicalActive = result.isTechnicalActive();
            experienceActive = result.isExperienceActive();
            projectActive = result.isProjectActive();
            educationActive = result.isEducationActive();
            languageActive = result.isLanguageActive();
            matchedTechnicalSkills = extractSkillGroup(
                    result.getMatchedSkills(), TECHNICAL_MATCHED_PREFIX);
            matchedLanguageSkills = extractSkillGroup(
                    result.getMatchedSkills(), LANGUAGE_MATCHED_PREFIX);
            missingTechnicalSkills = extractSkillGroup(
                    result.getMissingSkills(), TECHNICAL_MISSING_PREFIX);
            missingLanguageSkills = extractSkillGroup(
                    result.getMissingSkills(), LANGUAGE_MISSING_PREFIX);
            missingSkillItems = CandidateAiMatchingDisplayTextFormatter
                    .formatMissingSkillItems(missingTechnicalSkills,
                            missingLanguageSkills);
            relatedSkillItems = CandidateAiMatchingDisplayTextFormatter
                    .formatRelatedSkillItems(result);
            evidenceItems = AiMatchingDisplayTextFormatter
                    .formatEvidenceItems(result);
            optimizationSteps = CandidateAiMatchingDisplayTextFormatter
                    .formatOptimizationSteps(result, missingTechnicalSkills,
                            missingLanguageSkills);
            strengths = CandidateAiMatchingDisplayTextFormatter
                    .formatStrengthItems(result, matchedTechnicalSkills,
                            matchedLanguageSkills);
            weaknesses = CandidateAiMatchingDisplayTextFormatter
                    .formatImprovementItems(result, missingTechnicalSkills,
                            missingLanguageSkills);
            comment = CandidateAiMatchingDisplayTextFormatter
                    .formatComment(job, result, missingTechnicalSkills,
                            missingLanguageSkills);
            overview = AiMatchingDisplayTextFormatter.formatOverview(result);
        }
    }

    public static class PreviewNotFoundException extends RuntimeException {

        public PreviewNotFoundException(String message) {
            super(message);
        }
    }

    public static class PreviewAccessDeniedException extends RuntimeException {

        public PreviewAccessDeniedException(String message) {
            super(message);
        }
    }

    public static class PreviewOperationException extends RuntimeException {

        private final int httpStatus;
        private final String code;
        private final String publicMessage;

        public PreviewOperationException(int httpStatus, String code,
                String publicMessage, Throwable cause) {
            super(publicMessage, cause);
            this.httpStatus = httpStatus;
            this.code = code;
            this.publicMessage = publicMessage;
        }

        public int getHttpStatus() {
            return httpStatus;
        }

        public String getCode() {
            return code;
        }

        public String getPublicMessage() {
            return publicMessage;
        }
    }
}
