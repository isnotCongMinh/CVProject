package service.matching.extraction;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.CvExtractedData;
import model.ProjectExperienceData;
import model.WorkExperienceData;
import service.matching.education.EducationDocumentEvidenceExtractor;
import service.matching.language.LanguageEvidenceNormalizer;

public class AiCvExtractionService {

    public static final String SOURCE_MOCK_KEYWORD = "MOCK_KEYWORD";
    public static final String SOURCE_GEMINI_API = "GEMINI_API";

    private static final Logger LOGGER
            = Logger.getLogger(AiCvExtractionService.class.getName());
    private static final int LOG_PREVIEW_LIMIT = 500;

    private final AiCvExtractionClient client;
    private final LanguageEvidenceNormalizer languageEvidenceNormalizer
            = new LanguageEvidenceNormalizer();
    private final EducationDocumentEvidenceExtractor educationEvidenceExtractor
            = new EducationDocumentEvidenceExtractor();

    public AiCvExtractionService() {
        this(createDefaultClient());
    }

    public AiCvExtractionService(AiCvExtractionClient client) {
        this.client = client == null ? createDefaultClient() : client;
    }

    /**
     * Calls the configured AI extraction layer and normalizes its result.
     * The default client uses Gemini. If Gemini fails for one CV, the caller
     * handles that CV as failed and leaves any previous matching result intact.
     * Passing MockAiCvExtractionClient explicitly still keeps pure mock mode
     * for local tests.
     */
    public CvExtractedData extractCvData(String rawCvText, String jobContext)
            throws Exception {
        return extractCvData(rawCvText, jobContext, null);
    }

    public CvExtractedData extractCvData(
            String rawCvText, String jobContext, String cvApplyId)
            throws Exception {
        if (rawCvText == null || rawCvText.isBlank()) {
            return createEmptyExtractedData();
        }

        CvExtractedData data;
        String extractionSource = getSuccessfulExtractionSource(client);
        try {
            data = client.extractCvData(rawCvText, jobContext);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING,
                    "AI CV extraction failed with {0} for cvApplyId={1}. "
                    + "No matching result will be saved for this CV. Error: {2}",
                    new Object[]{
                        client.getClass().getSimpleName(),
                        cvApplyId == null || cvApplyId.isBlank()
                                ? "UNKNOWN" : cvApplyId,
                        preview(buildErrorReason(ex), LOG_PREVIEW_LIMIT)
                    });
            throw ex;
        }
        if (data == null) {
            data = createEmptyExtractedData();
        }
        data.setExtractionSource(extractionSource);
        data.setExtractionErrorMessage(null);
        normalizeLists(data);
        data.setLanguages(languageEvidenceNormalizer.normalizeDocument(
                rawCvText, data.getLanguages()));
        data.setEducations(educationEvidenceExtractor.merge(
                rawCvText, data.getEducations()));
        logExtractionSource(cvApplyId, extractionSource);
        return data;
    }

    private static AiCvExtractionClient createDefaultClient() {
        return new GeminiAiCvExtractionClient();
    }

    private CvExtractedData createEmptyExtractedData() {
        CvExtractedData data = new CvExtractedData();
        normalizeLists(data);
        return data;
    }

    private void normalizeLists(CvExtractedData data) {
        data.setGeneralSkills(emptyIfNull(data.getGeneralSkills()));
        data.setWorkExperiences(emptyIfNull(data.getWorkExperiences()));
        data.setEducations(emptyIfNull(data.getEducations()));
        data.setProjects(emptyIfNull(data.getProjects()));
        data.setLanguages(emptyIfNull(data.getLanguages()));
        data.setSoftSkills(emptyIfNull(data.getSoftSkills()));
        data.setCertificates(emptyIfNull(data.getCertificates()));
        normalizeNestedEvidence(data);
    }

    private void normalizeNestedEvidence(CvExtractedData data) {
        for (WorkExperienceData experience : data.getWorkExperiences()) {
            if (experience != null) {
                experience.setResponsibilities(emptyIfNull(
                        experience.getResponsibilities()));
            }
        }
        for (ProjectExperienceData project : data.getProjects()) {
            if (project != null) {
                project.setTechnologies(emptyIfNull(project.getTechnologies()));
                project.setResponsibilities(emptyIfNull(
                        project.getResponsibilities()));
            }
        }
    }

    private <T> List<T> emptyIfNull(List<T> values) {
        return values == null ? Collections.emptyList() : values;
    }

    private String getSuccessfulExtractionSource(AiCvExtractionClient client) {
        if (client instanceof GeminiAiCvExtractionClient) {
            return SOURCE_GEMINI_API;
        }
        return SOURCE_MOCK_KEYWORD;
    }

    private String buildErrorReason(Exception exception) {
        String className = exception == null
                ? "Exception" : exception.getClass().getSimpleName();
        String message = exception == null ? null : exception.getMessage();
        String normalizedMessage = trimToNull(message);
        if (normalizedMessage == null) {
            return className;
        }
        if ("Exception".equals(className)
                || "IllegalArgumentException".equals(className)) {
            return normalizedMessage;
        }
        return className + " - " + normalizedMessage;
    }

    private void logExtractionSource(
            String cvApplyId, String source) {
        String safeCvApplyId = cvApplyId == null || cvApplyId.isBlank()
                ? "UNKNOWN" : cvApplyId;
        String message = "AI extraction source for cvApplyId="
                + safeCvApplyId + ": " + source;
        LOGGER.info(message);
    }

    private String preview(String value) {
        return preview(value, LOG_PREVIEW_LIMIT);
    }

    private String preview(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replaceAll("\\s+", " ").trim();
        return sanitized.length() <= maxLength
                ? sanitized
                : sanitized.substring(0, maxLength) + "...";
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
