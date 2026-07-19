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
import service.matching.extraction.GeminiAiCvExtractionClient;

/** Gemini adapter dedicated to semantic technical-skill relation evaluation. */
public class GeminiSkillRelationClient implements SemanticSkillRelationClient {

    private static final Logger LOGGER = Logger.getLogger(
            GeminiSkillRelationClient.class.getName());
    private static final int LOG_PREVIEW_LIMIT = 2000;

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
        long startedAt = System.nanoTime();
        String inputJson = gson.toJson(request);
        LOGGER.log(Level.INFO,
                "Semantic skill request. requiredSkills={0}, candidateSkills={1}, requestBody={2}",
                new Object[]{request.getRequiredSkills(),
                    request.getCandidateSkills(), preview(inputJson)});
        final String output;
        try {
            output = geminiClient.generateText(buildPrompt(inputJson),
                    "SEMANTIC_SKILL_RELATION");
        } catch (Exception ex) {
            logFailure("GEMINI_HTTP_OR_INTERACTION_TEXT", startedAt, ex);
            throw ex;
        }
        try {
            SkillRelationResponse response = parseResponse(output);
            LOGGER.log(Level.INFO,
                    "Semantic skill relation completed. durationMs={0}",
                    elapsedMillis(startedAt));
            return response;
        } catch (Exception ex) {
            logFailure("SEMANTIC_JSON_PARSE", startedAt, ex);
            throw ex;
        }
    }

    private String buildPrompt(String inputJson) {
        return """
                Evaluate only technical semantic relationships between requiredSkills and candidateSkills.
                For each required skill, choose at most one bestCandidateSkill.
                requiredSkill must be copied exactly from requiredSkills.
                bestCandidateSkill must be copied exactly from candidateSkills, or null only when relationLevel is NONE.
                Prefer a concrete named language, library, framework, platform, database, protocol, or tool over a broad role/domain term.
                Do not select broad generic terms such as frontend, backend, framework, or web development when a concrete candidate skill
                such as Java, HTML, CSS, JSP, Servlet, React, or another concrete technology in candidateSkills has a meaningful relation.
                bestCandidateSkill must be a concrete skill or technology present exactly in candidateSkills.
                This name-specificity preference must never change relationLevel; determine relationLevel only from the technical relationship.
                Never invent, rename, correct, or add a skill.
                Return no score, ratio, weight, total, hiring decision, or extra field.
                relationLevel must be exactly one of EXACT, STRONG, MODERATE, WEAK, NONE.
                Return valid JSON only. Do not return markdown or a ```json code fence.
                Do not infer equivalence merely because two names look similar. Java and JavaScript are different languages.
                Base the level on transferable knowledge, shared technical foundations, ecosystem, direct substitutability,
                and how much the candidate skill supports learning or using the required skill.
                Technologies in the same broad field are not automatically equivalent.

                Calibration examples only (do not add these skills unless they occur in the input):
                - JavaScript / JavaScript: EXACT
                - JS / JavaScript: EXACT if the caller has not normalized the alias
                - TypeScript / JavaScript: STRONG
                - React / JavaScript: MODERATE
                - Java / JavaScript: WEAK
                - HTML / React: WEAK
                - Photoshop / JavaScript: NONE
                - PostgreSQL / MySQL: STRONG or MODERATE depending on context
                - Docker / Kubernetes: MODERATE, never EXACT

                Required output shape:
                {"skillMatches":[{"requiredSkill":"...","bestCandidateSkill":"... or null","relationLevel":"WEAK","reason":"Short technical reason"}]}

                Input:
                """ + inputJson;
    }

    private SkillRelationResponse parseResponse(String value) throws Exception {
        final JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(value);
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
            throw new Exception("Semantic response must contain only skillMatches array.");
        }
        JsonArray matches = root.getAsJsonArray("skillMatches");
        for (JsonElement element : matches) {
            if (!element.isJsonObject()) {
                throw new Exception("Each semantic skill match must be an object.");
            }
            JsonObject item = element.getAsJsonObject();
            for (Map.Entry<String, JsonElement> member : item.entrySet()) {
                String name = member.getKey();
                if ("score".equalsIgnoreCase(name)
                        || "ratio".equalsIgnoreCase(name)) {
                    throw new Exception("Gemini must not return score or ratio.");
                }
                if (!"requiredSkill".equals(name)
                        && !"bestCandidateSkill".equals(name)
                        && !"relationLevel".equals(name)
                        && !"reason".equals(name)) {
                    throw new Exception("Unexpected semantic response field: " + name);
                }
            }
        }
    }

    private void logFailure(String stage, long startedAt, Exception ex) {
        LOGGER.log(Level.WARNING,
                "Semantic skill failure. stage={0}, durationMs={1}, exceptionClass={2}, message={3}",
                new Object[]{stage, elapsedMillis(startedAt),
                    ex.getClass().getName(),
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
}
