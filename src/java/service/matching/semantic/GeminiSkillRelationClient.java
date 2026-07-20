package service.matching.semantic;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import service.matching.SemanticMatchingDiagnostics;
import service.matching.extraction.GeminiAiCvExtractionClient;

/** Gemini adapter dedicated to semantic technical-skill classification. */
public class GeminiSkillRelationClient implements SemanticSkillRelationClient {

    private static final Logger LOGGER = Logger.getLogger(
            GeminiSkillRelationClient.class.getName());
    private static final int LOG_PREVIEW_LIMIT = 8000;

    private final Gson gson = new Gson();
    private final GeminiAiCvExtractionClient geminiClient;

    public GeminiSkillRelationClient() {
        this(new GeminiAiCvExtractionClient());
    }

    GeminiSkillRelationClient(GeminiAiCvExtractionClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    @Override
    public SkillRelationResponse findBestMatches(SkillRelationRequest request)
            throws Exception {
        if (request == null) {
            throw new IllegalArgumentException(
                    "Semantic skill request must not be null.");
        }
        long startedAt = System.nanoTime();
        String inputJson = gson.toJson(request);
        SemanticMatchingDiagnostics.log(LOGGER,
                "cvApplyId={0}, semanticClassifierRequestPayload={1}",
                safeId(request.getCvApplyId()), preview(inputJson));
        final String output;
        try {
            output = geminiClient.generateText(buildPrompt(inputJson),
                    "SEMANTIC_SKILL_RELATION");
            SemanticMatchingDiagnostics.log(LOGGER,
                    "cvApplyId={0}, rawGeminiSemanticResponse={1}",
                    safeId(request.getCvApplyId()), preview(output));
        } catch (Exception ex) {
            logFailure(request, "GEMINI_HTTP_OR_INTERACTION_TEXT",
                    startedAt, ex);
            throw ex;
        }
        try {
            SkillRelationResponse response = parseResponse(output);
            LOGGER.log(Level.INFO,
                    "Semantic skill relation completed. cvApplyId={0}, durationMs={1}",
                    new Object[]{safeId(request.getCvApplyId()),
                        elapsedMillis(startedAt)});
            return response;
        } catch (Exception ex) {
            logFailure(request, "SEMANTIC_JSON_PARSE", startedAt, ex);
            throw ex;
        }
    }

    String buildPrompt(String inputJson) {
        return """
                Classify how strongly the supplied CV evidence supports each required technical skill.
                Exact and alias matching has already been completed deterministically by Java. Do not return EXACT and do not add an inferred required skill to candidateSkills.
                Evaluate the required skill itself, not merely which candidate skill has the most similar name.

                Evidence sources:
                1. Direct skill evidence: candidateSkills that are a direct dependency, close ecosystem technology, or strongly transferable implementation technology for the required skill.
                2. Contextual evidence: project descriptions and responsibility evidence showing implementation work that commonly requires the required skill, even when its name is absent.

                Rubric:
                WEAK:
                - Only a similar-looking name, the same broad programming field, or generic transferable concepts.
                - Backend technologies alone do not prove browser-side work.
                - Markup/styling alone does not prove client-side behavior.
                - Static pages or a project in the same broad ecosystem without concrete implementation evidence.

                MODERATE:
                - The required skill is not explicitly declared and no exact/alias match exists.
                - Multiple concrete contextual facts show the candidate implemented behavior that commonly requires the required skill.
                - Examples of contextual behavior include validation, event-driven interaction, asynchronous requests, dynamic state/content updates, and client-to-server integration. Treat these as evidence, not as an automatic technology-specific rule.

                STRONG:
                - candidateSkills contains a direct dependency, language extension, framework, runtime, library, or close ecosystem technology whose practical use strongly requires or demonstrates the required skill.
                - STRONG is still not an exact match and must not remove the required skill from the missing list.

                General safeguards:
                - Do not infer MODERATE merely from a fixed combination of technology names.
                - Do not infer equivalence from similar names. For example, Java and JavaScript are distinct languages.
                - A directRelatedSkills item must be copied exactly from candidateSkills. Weak broad-field skills should not be listed as directRelatedSkills.
                - A contextEvidence item must be copied exactly from projectEvidence.descriptions or responsibilityEvidence. Do not paraphrase or invent evidence.
                - Use all relevant evidence, but keep arrays concise and deduplicated.
                - Write reason in Vietnamese, clearly stating that the required skill is still not directly declared.
                - confidence must be a number from 0.0 to 1.0.
                - relationLevel must be exactly WEAK, MODERATE, or STRONG.
                - Return valid JSON only: no prose outside JSON and no markdown fence.
                - Return one item for every requiredSkills value, copied exactly.

                Required output shape:
                {"skillMatches":[{"requiredSkill":"...","relationLevel":"WEAK | MODERATE | STRONG","confidence":0.0,"directRelatedSkills":[],"contextEvidence":[],"reason":""}]}

                Input:
                """ + inputJson;
    }

    SkillRelationResponse parseResponse(String value) throws Exception {
        String cleaned = GeminiAiCvExtractionClient.cleanJsonOutput(value);
        if (cleaned == null || cleaned.isBlank()) {
            throw new Exception("Gemini semantic skill response is empty.");
        }
        final JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(cleaned);
            if (!parsed.isJsonObject()) {
                throw new JsonSyntaxException("Root must be an object");
            }
            root = parsed.getAsJsonObject();
        } catch (RuntimeException ex) {
            throw new Exception("Invalid Gemini semantic skill JSON.", ex);
        }

        rejectForbiddenOrUnknownFields(root);
        try {
            SkillRelationResponse response = gson.fromJson(
                    root, SkillRelationResponse.class);
            if (response == null) {
                throw new JsonSyntaxException("Response is null");
            }
            return response;
        } catch (RuntimeException ex) {
            throw new Exception("Invalid Gemini semantic skill response.", ex);
        }
    }

    private void rejectForbiddenOrUnknownFields(JsonObject root)
            throws Exception {
        if (root.size() != 1 || !root.has("skillMatches")
                || !root.get("skillMatches").isJsonArray()) {
            throw new Exception(
                    "Semantic response must contain only skillMatches array.");
        }
        JsonArray matches = root.getAsJsonArray("skillMatches");
        for (JsonElement element : matches) {
            if (!element.isJsonObject()) {
                throw new Exception(
                        "Each semantic skill match must be an object.");
            }
            JsonObject item = element.getAsJsonObject();
            for (Map.Entry<String, JsonElement> member : item.entrySet()) {
                String name = member.getKey();
                if ("score".equalsIgnoreCase(name)
                        || "ratio".equalsIgnoreCase(name)
                        || "scoreRatio".equalsIgnoreCase(name)) {
                    throw new Exception(
                            "Gemini must not return a score or ratio.");
                }
                if (!"requiredSkill".equals(name)
                        && !"relationLevel".equals(name)
                        && !"confidence".equals(name)
                        && !"directRelatedSkills".equals(name)
                        && !"contextEvidence".equals(name)
                        && !"reason".equals(name)) {
                    throw new Exception(
                            "Unexpected semantic response field: " + name);
                }
            }
            requireArrayWhenPresent(item, "directRelatedSkills");
            requireArrayWhenPresent(item, "contextEvidence");
        }
    }

    private void requireArrayWhenPresent(JsonObject item, String field)
            throws Exception {
        if (item.has(field) && !item.get(field).isJsonNull()
                && !item.get(field).isJsonArray()) {
            throw new Exception(field + " must be an array.");
        }
    }

    private void logFailure(SkillRelationRequest request, String stage,
            long startedAt, Exception ex) {
        LOGGER.log(Level.WARNING,
                "Semantic skill failure. cvApplyId={0}, stage={1}, "
                + "durationMs={2}, exceptionClass={3}, message={4}",
                new Object[]{safeId(request == null
                    ? null : request.getCvApplyId()), stage,
                    elapsedMillis(startedAt), ex.getClass().getName(),
                    preview(ex.getMessage())});
        LOGGER.log(Level.FINE, "Semantic skill failure stack trace.", ex);
    }

    private long elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000L;
    }

    private String preview(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replaceAll("\\s+", " ").trim();
        return sanitized.length() <= LOG_PREVIEW_LIMIT
                ? sanitized
                : sanitized.substring(0, LOG_PREVIEW_LIMIT) + "...";
    }

    private String safeId(String value) {
        return value == null || value.isBlank() ? "UNKNOWN" : value.trim();
    }
}
