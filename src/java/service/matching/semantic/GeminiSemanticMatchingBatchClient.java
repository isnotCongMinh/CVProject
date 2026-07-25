package service.matching.semantic;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import service.matching.extraction.GeminiAiCvExtractionClient;
import service.matching.semantic.SemanticMatchingBatchRequest.ExperienceEvidence;
import service.matching.semantic.SemanticMatchingBatchRequest.PairSection;
import service.matching.semantic.SemanticMatchingBatchResponse.EducationMatchItem;
import service.matching.semantic.SemanticMatchingBatchResponse.ExperienceMatchItem;
import service.matching.semantic.SemanticMatchingBatchResponse.MajorRequirement;
import service.matching.semantic.SemanticMatchingBatchResponse.MatchItem;

/** Gemini adapter for one source-separated semantic batch per CV. */
public class GeminiSemanticMatchingBatchClient
        implements SemanticMatchingBatchClient {

    private static final Logger LOGGER = Logger.getLogger(
            GeminiSemanticMatchingBatchClient.class.getName());
    private static final int MAX_FORMAT_ATTEMPTS = 2;
    private static final String OPERATION = "SEMANTIC_SKILL_RELATION";
    private static final Set<String> RELATIONS = Set.of(
            "EQUIVALENT", "STRONG", "MODERATE", "WEAK", "NONE");

    private final Gson gson = new Gson();
    private final GeminiAiCvExtractionClient geminiClient;

    public GeminiSemanticMatchingBatchClient() {
        this(new GeminiAiCvExtractionClient());
    }

    GeminiSemanticMatchingBatchClient(
            GeminiAiCvExtractionClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    @Override
    public SemanticMatchingBatchResponse evaluate(
            SemanticMatchingBatchRequest request) throws Exception {
        if (request == null || !request.hasSemanticWork()) {
            throw new IllegalArgumentException(
                    "Semantic batch request has no unresolved work.");
        }
        Exception lastFailure = null;
        for (int attempt = 1; attempt <= MAX_FORMAT_ATTEMPTS; attempt++) {
            try {
                String output = geminiClient.generateText(
                        buildPrompt(gson.toJson(request)), OPERATION);
                SemanticMatchingBatchResponse response = parse(output);
                validate(request, response);
                return response;
            } catch (Exception exception) {
                lastFailure = exception;
                LOGGER.log(Level.WARNING,
                        "Semantic batch attempt failed. cvApplyId={0}, "
                        + "attempt={1}/{2}, error={3}",
                        new Object[]{safe(request.getCvApplyId()), attempt,
                            MAX_FORMAT_ATTEMPTS, exception.getMessage()});
            }
        }
        throw new SemanticSkillMatchingException(
                "Semantic batch failed after bounded retries.", lastFailure);
    }

    String buildPrompt(String inputJson) {
        return """
                Evaluate ONLY the unresolved CV-to-JD evidence supplied in each section.
                Never compare evidence across TECHNICAL, EXPERIENCE, PROJECT, EDUCATION, and LANGUAGE.
                Exact, aliases, certificate numeric comparison, degree comparison, and duration arithmetic have already been handled by Java.
                Do not calculate rawRatio, adjustedRatio, weight, criterion score, total score, or a pass/fail decision.
                Do not return any score, ratio, factor, or weight field.

                Allowed semantic relation values and meanings:
                - EQUIVALENT: the same concept, confirmed abbreviation/full name, or true alias.
                - STRONG: directly related with high practical substitutability, but not identical.
                - MODERATE: substantial shared foundation or knowledge overlap.
                - WEAK: limited relationship or limited transferability.
                - NONE: no meaningful relationship for matching.
                Java and JavaScript are distinct and may be MODERATE, never EQUIVALENT merely because their names look similar.

                Evidence rules:
                - TECHNICAL may use only technical.cvEvidence (general CV skills).
                - EXPERIENCE evaluates each supplied employment entry against job title, description, and technical requirements.
                - PROJECT may use only project.cvEvidence.
                - EDUCATION may use only education.cvMajors. Analyze candidateRequirements for a major only when analyzeMajorRequirement=true. Do not infer an IT major from an IT job or skill list.
                - LANGUAGE may use only language.cvEvidence. A general self-declared level does not prove a named certificate; for example IELTS 5.5 and English Intermediate must not default to EQUIVALENT.
                Copy jdRequirement, bestCvEvidence, cvExperienceId, jdMajor, and cvMajor exactly from the supplied input values. Do not invent evidence.
                For TECHNICAL, PROJECT, and LANGUAGE, return the complete Cartesian matrix: exactly one item for every jdRequirement × cvEvidence pair. bestCvEvidence must copy that pair's cvEvidence even when relation is NONE. Java performs the maximum-weight one-to-one assignment.
                For every unresolved experience and education major, return exactly one best item. Use NONE when no supplied evidence is meaningfully related.
                confidence is only diagnostic and must be between 0 and 1. It never affects scoring.
                reason must be concise, evidence-based Vietnamese.
                Return strict JSON only, without markdown or prose.

                Required response shape:
                {
                  "majorRequirement": {
                    "majorRequirementFound": false,
                    "requiredMajors": [],
                    "allowsRelatedMajors": false
                  },
                  "technical": [{"jdRequirement":"","bestCvEvidence":"","relation":"NONE","confidence":0.0,"reason":""}],
                  "experience": [{"cvExperienceId":"","relation":"NONE","confidence":0.0,"reason":""}],
                  "project": [{"jdRequirement":"","bestCvEvidence":"","relation":"NONE","confidence":0.0,"reason":""}],
                  "education": [{"jdMajor":"","cvMajor":null,"relation":"NONE","confidence":0.0,"reason":""}],
                  "language": [{"jdRequirement":"","bestCvEvidence":"","relation":"NONE","confidence":0.0,"reason":""}]
                }

                Input JSON:
                """ + inputJson;
    }

    private SemanticMatchingBatchResponse parse(String value)
            throws Exception {
        String cleaned = GeminiAiCvExtractionClient.cleanJsonOutput(value);
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(cleaned);
        } catch (RuntimeException exception) {
            throw new Exception("Invalid semantic batch JSON.", exception);
        }
        if (!parsed.isJsonObject()) {
            throw new Exception("Semantic batch root must be an object.");
        }
        JsonObject root = parsed.getAsJsonObject();
        requireOnlyFields(root, Set.of("majorRequirement", "technical",
                "experience", "project", "education", "language"));
        requireObject(root, "majorRequirement");
        requireArray(root, "technical");
        requireArray(root, "experience");
        requireArray(root, "project");
        requireArray(root, "education");
        requireArray(root, "language");
        validateShape(root);
        try {
            return gson.fromJson(root, SemanticMatchingBatchResponse.class);
        } catch (RuntimeException exception) {
            throw new Exception("Invalid semantic batch response.", exception);
        }
    }

    private void validateShape(JsonObject root) throws Exception {
        JsonObject major = root.getAsJsonObject("majorRequirement");
        Set<String> majorFields = Set.of("majorRequirementFound",
                "requiredMajors", "allowsRelatedMajors");
        requireOnlyFields(major, majorFields);
        requireFields(major, majorFields);
        requireArray(major, "requiredMajors");
        validateItems(root.getAsJsonArray("technical"),
                Set.of("jdRequirement", "bestCvEvidence", "relation",
                        "confidence", "reason"));
        validateItems(root.getAsJsonArray("experience"),
                Set.of("cvExperienceId", "relation", "confidence",
                        "reason"));
        validateItems(root.getAsJsonArray("project"),
                Set.of("jdRequirement", "bestCvEvidence", "relation",
                        "confidence", "reason"));
        validateItems(root.getAsJsonArray("education"),
                Set.of("jdMajor", "cvMajor", "relation", "confidence",
                        "reason"));
        validateItems(root.getAsJsonArray("language"),
                Set.of("jdRequirement", "bestCvEvidence", "relation",
                        "confidence", "reason"));
    }

    private void validateItems(JsonArray array, Set<String> allowed)
            throws Exception {
        for (JsonElement element : array) {
            if (!element.isJsonObject()) {
                throw new Exception("Semantic section item must be an object.");
            }
            JsonObject item = element.getAsJsonObject();
            requireOnlyFields(item, allowed);
            requireFields(item, allowed);
        }
    }

    private void requireFields(JsonObject object, Set<String> required)
            throws Exception {
        for (String field : required) {
            if (!object.has(field)) {
                throw new Exception("Missing semantic field: " + field);
            }
        }
    }

    private void requireOnlyFields(JsonObject object, Set<String> allowed)
            throws Exception {
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            String field = entry.getKey();
            if (field.equalsIgnoreCase("score")
                    || field.toLowerCase(Locale.ROOT).contains("ratio")
                    || field.toLowerCase(Locale.ROOT).contains("factor")
                    || field.toLowerCase(Locale.ROOT).contains("weight")) {
                throw new Exception("Gemini must not return scoring fields.");
            }
            if (!allowed.contains(field)) {
                throw new Exception("Unexpected semantic field: " + field);
            }
        }
    }

    private void requireArray(JsonObject object, String name)
            throws Exception {
        if (!object.has(name) || !object.get(name).isJsonArray()) {
            throw new Exception(name + " must be an array.");
        }
    }

    private void requireObject(JsonObject object, String name)
            throws Exception {
        if (!object.has(name) || !object.get(name).isJsonObject()) {
            throw new Exception(name + " must be an object.");
        }
    }

    public static void validate(SemanticMatchingBatchRequest request,
            SemanticMatchingBatchResponse response) throws Exception {
        if (response == null || response.getMajorRequirement() == null) {
            throw new Exception("Semantic response is incomplete.");
        }
        validatePairSection(request.getTechnical(), response.getTechnical(),
                "technical");
        validateExperience(request, response.getExperience());
        validatePairSection(request.getProject(), response.getProject(),
                "project");
        validateMajor(request, response.getMajorRequirement());
        validateEducation(request, response);
        validatePairSection(request.getLanguage(), response.getLanguage(),
                "language");
    }

    private static void validatePairSection(PairSection request,
            List<MatchItem> response, String section) throws Exception {
        Set<String> requirements = new LinkedHashSet<>(
                request.getRequirements());
        Set<String> evidence = new LinkedHashSet<>(request.getCvEvidence());
        Set<String> expected = new LinkedHashSet<>();
        for (String requirement : requirements) {
            for (String value : evidence) {
                expected.add(pairKey(requirement, value));
            }
        }
        Set<String> seen = new LinkedHashSet<>();
        for (MatchItem item : response) {
            String key = item == null ? null : pairKey(
                    item.getJdRequirement(), item.getBestCvEvidence());
            if (item == null || !requirements.contains(item.getJdRequirement())
                    || !evidence.contains(item.getBestCvEvidence())
                    || !seen.add(key)) {
                throw new Exception(section
                        + " contains an unknown or duplicate evidence pair.");
            }
            validateRelation(item.getRelation(), item.getConfidence());
            validateReason(item.getReason(), section);
            validateEvidence(item.getBestCvEvidence(), evidence,
                    item.getRelation(), section);
        }
        if (!seen.equals(expected)) {
            throw new Exception(section
                    + " must return the complete requirement/evidence matrix.");
        }
    }

    private static void validateExperience(
            SemanticMatchingBatchRequest request,
            List<ExperienceMatchItem> response) throws Exception {
        Set<String> ids = new LinkedHashSet<>();
        for (ExperienceEvidence item
                : request.getExperience().getCvExperiences()) {
            ids.add(item.getCvExperienceId());
        }
        Set<String> seen = new LinkedHashSet<>();
        for (ExperienceMatchItem item : response) {
            if (item == null || !ids.contains(item.getCvExperienceId())
                    || !seen.add(item.getCvExperienceId())) {
                throw new Exception(
                        "experience contains an unknown or duplicate id.");
            }
            validateRelation(item.getRelation(), item.getConfidence());
            validateReason(item.getReason(), "experience");
        }
        if (!seen.equals(ids)) {
            throw new Exception(
                    "experience must return exactly one item per entry.");
        }
    }

    private static void validateMajor(SemanticMatchingBatchRequest request,
            MajorRequirement major) throws Exception {
        List<String> majors = major.getRequiredMajors();
        if (!major.isMajorRequirementFound() && !majors.isEmpty()) {
            throw new Exception(
                    "majorRequirementFound=false requires an empty major list.");
        }
        for (String value : majors) {
            if (value == null || value.isBlank()) {
                throw new Exception("Required majors must not be blank.");
            }
        }
        if (major.isMajorRequirementFound() && majors.isEmpty()) {
            throw new Exception(
                    "A found major requirement must contain requiredMajors.");
        }
        if (!request.getEducation().isAnalyzeMajorRequirement()) {
            Set<String> expected = new LinkedHashSet<>(
                    request.getEducation().getRequiredMajors());
            if (major.isMajorRequirementFound() != !expected.isEmpty()
                    || !new LinkedHashSet<>(majors).equals(expected)
                    || major.isAllowsRelatedMajors()
                    != request.getEducation().isAllowsRelatedMajors()) {
                throw new Exception(
                        "Gemini changed a cached JD major requirement.");
            }
        }
    }

    private static void validateEducation(
            SemanticMatchingBatchRequest request,
            SemanticMatchingBatchResponse response) throws Exception {
        Set<String> requiredMajors = new LinkedHashSet<>(
                response.getMajorRequirement().getRequiredMajors());
        Set<String> cvMajors = new LinkedHashSet<>(
                request.getEducation().getCvMajors());
        Set<String> seen = new LinkedHashSet<>();
        for (EducationMatchItem item : response.getEducation()) {
            if (item == null || !requiredMajors.contains(item.getJdMajor())
                    || !seen.add(item.getJdMajor())) {
                throw new Exception(
                        "education contains an unknown or duplicate JD major.");
            }
            validateRelation(item.getRelation(), item.getConfidence());
            validateReason(item.getReason(), "education");
            validateEvidence(item.getCvMajor(), cvMajors,
                    item.getRelation(), "education");
        }
        if (!requiredMajors.isEmpty() && !cvMajors.isEmpty()
                && !seen.equals(requiredMajors)) {
            throw new Exception(
                    "education must return one best item per required major.");
        }
        if ((requiredMajors.isEmpty() || cvMajors.isEmpty())
                && !response.getEducation().isEmpty()) {
            throw new Exception("education returned evidence without inputs.");
        }
    }

    private static void validateEvidence(String value, Set<String> allowed,
            String relation, String section) throws Exception {
        if (value != null && !value.isBlank() && !allowed.contains(value)) {
            throw new Exception(section + " returned evidence outside input.");
        }
        if (!"NONE".equals(normalizeRelation(relation))
                && (value == null || value.isBlank())) {
            throw new Exception(section
                    + " requires input evidence for a positive relation.");
        }
    }

    private static void validateRelation(String relation, Double confidence)
            throws Exception {
        if (!RELATIONS.contains(normalizeRelation(relation))) {
            throw new Exception("Invalid semantic relation: " + relation);
        }
        if (confidence == null || !Double.isFinite(confidence)
                || confidence < 0.0 || confidence > 1.0) {
            throw new Exception("Semantic confidence must be between 0 and 1.");
        }
    }

    private static void validateReason(String reason, String section)
            throws Exception {
        if (reason == null || reason.isBlank()) {
            throw new Exception(section + " semantic reason is required.");
        }
    }

    private static String normalizeRelation(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private static String pairKey(String requirement, String evidence) {
        return String.valueOf(requirement) + '\u0000' + evidence;
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "UNKNOWN" : value.trim();
    }
}
