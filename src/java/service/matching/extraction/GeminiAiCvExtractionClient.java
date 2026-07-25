package service.matching.extraction;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import config.GeminiConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.CvExtractedData;
import model.ProjectExperienceData;
import model.WorkExperienceData;
import service.matching.SemanticMatchingDiagnostics;

public class GeminiAiCvExtractionClient implements AiCvExtractionClient {

    private static final Logger LOGGER
                   = Logger.getLogger(GeminiAiCvExtractionClient.class.getName());

    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final int SEMANTIC_READ_TIMEOUT_MS = 30000;
    private static final int MAX_HTTP_ATTEMPTS = 2;
    private static final long DEFAULT_RETRY_DELAY_MS = 1000L;
    private static final long RETRY_SAFETY_BUFFER_MS = 2000L;
    private static final long MAX_RETRY_DELAY_MS = 10000L;
    private static final Pattern RETRY_SECONDS_PATTERN = Pattern.compile(
            "(?i)retry\\s+in\\s+([0-9]+(?:\\.[0-9]+)?)s");
    private static final int RESPONSE_PREVIEW_LIMIT = 500;
    private static final String SEMANTIC_OPERATION
            = "SEMANTIC_SKILL_RELATION";

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .create();

    public static boolean isConfigured() {
        String apiKey = trimToNull(GeminiConfig
                .resolveApiKeyConfiguration().getValue());
        return apiKey != null && !startsWithSetxCommand(apiKey);
    }

    public static String requireApiKey() throws Exception {
        GeminiConfig.ApiKeyConfiguration configuration
                = GeminiConfig.resolveApiKeyConfiguration();
        LOGGER.log(Level.INFO, "geminiApiKeyConfigured={0}",
                configuration.isConfigured());
        String apiKey = trimToNull(configuration.getValue());
        if (apiKey == null || apiKey.isBlank()) {
            throw new Exception("Gemini API key is not configured.");
        }
        if (startsWithSetxCommand(apiKey)) {
            throw new Exception(
                           "GeminiConfig API key contains command text instead of API key.");
        }
        return apiKey;
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static boolean startsWithSetxCommand(String apiKey) {
        return apiKey != null
                       && apiKey.regionMatches(
                                      true, 0, "setx ", 0, "setx ".length());
    }

    @Override
    public CvExtractedData extractCvData(String rawCvText, String jobContext)
                   throws Exception {
        if (rawCvText == null || rawCvText.isBlank()) {
            return createEmptyData();
        }

        String extractedJson = generateText(buildPrompt(rawCvText, jobContext));
        return parseExtractedData(extractedJson);
    }

    /**
     * Reuses the configured Gemini endpoint, model, API key, HTTP handling and
     * output parsing for specialized prompts such as semantic skill matching.
     */
    public String generateText(String prompt) throws Exception {
        return generateText(prompt, "GENERIC");
    }

    public String generateText(String prompt, String operation)
            throws Exception {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Gemini prompt must not be blank.");
        }
        String apiKey = getApiKey();
        String normalizedOperation = operation == null
                ? "GENERIC" : operation.trim();
        GeminiCallResult callResult = callWithFallbacks(apiKey, prompt,
                normalizedOperation);
        String responseJson = callResult.getResponseJson();
        String selectedModel = callResult.getModel();
        final String rawOutput;
        try {
            rawOutput = extractOutputText(responseJson);
        } catch (Exception ex) {
            logResponseProcessingFailure(normalizedOperation, selectedModel,
                    "INTERACTION_TEXT_EXTRACTION", ex);
            throw ex;
        }
        final String cleanedOutput;
        try {
            cleanedOutput = cleanJsonOutput(rawOutput);
        } catch (RuntimeException ex) {
            logResponseProcessingFailure(normalizedOperation, selectedModel,
                    "MARKDOWN_CODE_FENCE_CLEANUP", ex);
            throw ex;
        }
        if (SEMANTIC_OPERATION.equals(normalizedOperation)) {
            SemanticMatchingDiagnostics.log(LOGGER,
                    "rawGeminiExtractedText={0}", preview(rawOutput));
            SemanticMatchingDiagnostics.log(LOGGER,
                    "cleanedGeminiSemanticJson={0}",
                    preview(cleanedOutput));
        }
        return cleanedOutput;
    }

    private String getApiKey() throws Exception {
        return requireApiKey();
    }

    private GeminiCallResult callWithFallbacks(String primaryApiKey,
            String prompt, String operation) throws Exception {
        try {
            return callModel(primaryApiKey, prompt, operation,
                    GeminiConfig.PRIMARY_MODEL, MAX_HTTP_ATTEMPTS);
        } catch (GeminiHttpException ex) {
            if (isQuotaExhausted(ex)) {
                return callWithFallbackApiKey(primaryApiKey, prompt,
                        operation, ex);
            }
            if (!isFallbackEligibleHttpStatus(ex.getStatusCode())) {
                throw ex;
            }
            return callFallbackModelWithPrimaryKey(primaryApiKey, prompt,
                    operation, "HTTP " + ex.getStatusCode());
        } catch (GeminiRequestTimeoutException ex) {
            return callFallbackModelWithPrimaryKey(primaryApiKey, prompt,
                    operation, "TIMEOUT");
        }
    }

    private GeminiCallResult callFallbackModelWithPrimaryKey(
            String primaryApiKey, String prompt, String operation,
            String reason) throws Exception {
        LOGGER.log(Level.WARNING,
                "Gemini primary model unavailable; switching model. "
                + "operation={0}, fallbackModel={1}, reason={2}",
                new Object[]{operation, GeminiConfig.FALLBACK_MODEL, reason});
        try {
            return callModel(primaryApiKey, prompt, operation,
                    GeminiConfig.FALLBACK_MODEL, 1);
        } catch (GeminiHttpException ex) {
            if (!isQuotaExhausted(ex)) {
                throw ex;
            }
            return callWithFallbackApiKey(primaryApiKey, prompt,
                    operation, ex);
        }
    }

    private GeminiCallResult callWithFallbackApiKey(String primaryApiKey,
            String prompt, String operation,
            GeminiHttpException quotaException) throws Exception {
        String fallbackApiKey = trimToNull(GeminiConfig
                .resolveFallbackApiKeyConfiguration().getValue());
        if (fallbackApiKey == null
                || startsWithSetxCommand(fallbackApiKey)
                || fallbackApiKey.equals(primaryApiKey)) {
            LOGGER.log(Level.WARNING,
                    "Gemini quota exhausted but no distinct fallback API key "
                    + "is configured. operation={0}, model={1}",
                    new Object[]{operation, quotaException.getModel()});
            throw quotaException;
        }

        LOGGER.log(Level.WARNING,
                "Gemini quota exhausted; switching API key. "
                + "operation={0}, model={1}, status={2}",
                new Object[]{operation, GeminiConfig.FALLBACK_MODEL,
                    quotaException.getStatusCode()});
        return callModel(fallbackApiKey, prompt, operation,
                GeminiConfig.FALLBACK_MODEL, 1);
    }

    private GeminiCallResult callModel(String apiKey, String prompt,
            String operation, String model, int maxAttempts)
            throws Exception {
        String responseJson = callGemini(apiKey,
                buildRequestJson(prompt, operation, model),
                operation, model, 1, maxAttempts);
        return new GeminiCallResult(responseJson, model);
    }

    private String buildRequestJson(String prompt, String operation,
            String model) {
        JsonObject root = new JsonObject();
        root.addProperty("model", model);
        root.addProperty("input", prompt);
        if (SEMANTIC_OPERATION.equals(operation)
                && !GeminiConfig.FALLBACK_MODEL.equals(model)) {
            JsonObject generationConfig = new JsonObject();
            generationConfig.addProperty("temperature", 0.1);
            root.add("generation_config", generationConfig);
        }
        return gson.toJson(root);
    }

    private String buildPrompt(String rawCvText, String jobContext) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Extract structured information from CV text for IT recruitment matching.\n");
        prompt.append("Do NOT calculate final matching score.\n");
        prompt.append("Do NOT judge whether the candidate should pass or fail.\n");
        prompt.append("Extract only evidence explicitly present in the CV text; do not invent missing skills, projects, years, companies, or education.\n");
        prompt.append("For each project, keep a short evidence-based description and technologies actually mentioned in that project.\n");
        prompt.append("Keep workExperiences separate from projects; workExperiences may contain only evidence from employment or internship sections.\n");
        prompt.append("For each work experience, return startDate/endDate as ISO yyyy-MM-dd when stated; use null for an ongoing or unknown end date and never invent dates.\n");
        prompt.append("generalSkills must contain only skills explicitly declared in a general Skills or Technical Skills section outside Project and Work Experience sections.\n");
        prompt.append("Never copy a technology found only in a project name, project description, project role, project responsibility, or projects[].technologies into generalSkills.\n");
        prompt.append("If the same skill is explicitly declared in the general Skills section and also appears in a project, keep it in both generalSkills and that project's technologies.\n");
        prompt.append("Collect language ability and language-certificate evidence from the whole CV, including Languages, Certificates/Certifications, Skills, Summary, Education, Work Experience, and Projects when explicitly stated.\n");
        prompt.append("For each language item preserve language, certificateType, level, numericScore, evidenceText, and sourceSection. Do not infer a certificate or score that is not written.\n");
        prompt.append("The summary must be an evidence digest only, not a suitability recommendation.\n");
        prompt.append("General skills must include only explicitly declared IT technical/job skills.\n");
        prompt.append("Every explicit language/certificate item must be copied into languages even when its original CV section is Certificates, Skills, Summary, Education, Work Experience, or Project.\n");
        prompt.append("Soft skills go only into softSkills.\n");
        prompt.append("Certificates go only into certificates.\n");
        prompt.append("Educations may contain only explicit education facts. Prefer the Education section, but also preserve an explicit degree/status statement found elsewhere, such as currently studying for a Bachelor's degree or a year-of-study student statement.\n");
        prompt.append("Do not turn unrelated About Me, skills, job titles, work duties, or projects into Education evidence.\n");
        prompt.append("For each Education entry, preserve rawEvidence and extract degreeName, institution, fieldOfStudy, ISO startDate, ISO endDate, and statusText.\n");
        prompt.append("If there is no explicit Education evidence anywhere in the CV, return an empty educations array.\n");
        prompt.append("Normalize:\n");
        prompt.append("- Java Script -> JavaScript\n");
        prompt.append("- SQL database -> SQL\n");
        prompt.append("- Japanese Intermediate level N4 -> Japanese N4 in languages\n");
        prompt.append("- English Intermediate proficiency -> English Intermediate in languages\n");
        prompt.append("If information is missing, return empty array or null.\n");
        prompt.append("Return JSON only, no markdown, no explanation outside JSON.\n\n");
        prompt.append("Expected JSON format:\n");
        prompt.append("{\n");
        prompt.append("  \"generalSkills\": [\"Java\", \"SQL\"],\n");
        prompt.append("  \"yearsOfExperience\": 0.0,\n");
        prompt.append("  \"workExperiences\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"companyName\": \"Example Company\",\n");
        prompt.append("      \"position\": \"Software Developer\",\n");
        prompt.append("      \"startDate\": \"2023-01-01\",\n");
        prompt.append("      \"endDate\": null,\n");
        prompt.append("      \"description\": \"Built and maintained web features.\",\n");
        prompt.append("      \"responsibilities\": [\"Implemented APIs\", \"Reviewed code\"]\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"educations\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"rawEvidence\": \"Bachelor of Software Engineering, graduated 2024\",\n");
        prompt.append("      \"degreeName\": \"Bachelor of Software Engineering\",\n");
        prompt.append("      \"institution\": \"Example University\",\n");
        prompt.append("      \"fieldOfStudy\": \"Software Engineering\",\n");
        prompt.append("      \"startDate\": \"2020-09-01\",\n");
        prompt.append("      \"endDate\": \"2024-06-30\",\n");
        prompt.append("      \"statusText\": \"graduated\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"projects\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"Online Reading Website\",\n");
        prompt.append("      \"description\": \"Developed a web application for reading stories online.\",\n");
        prompt.append("      \"technologies\": [\"Java\", \"JSP\", \"Servlet\", \"SQL\"],\n");
        prompt.append("      \"responsibilities\": [\"Implemented story search\", \"Integrated the database\"],\n");
        prompt.append("      \"role\": \"Developer\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"languages\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"English\",\n");
        prompt.append("      \"language\": \"English\",\n");
        prompt.append("      \"certificateType\": null,\n");
        prompt.append("      \"level\": \"Intermediate\",\n");
        prompt.append("      \"numericScore\": null,\n");
        prompt.append("      \"evidence\": \"English Intermediate\",\n");
        prompt.append("      \"evidenceText\": \"English Intermediate\",\n");
        prompt.append("      \"sourceSection\": \"Languages\"\n");
        prompt.append("    },\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"Japanese\",\n");
        prompt.append("      \"language\": \"Japanese\",\n");
        prompt.append("      \"certificateType\": \"JLPT\",\n");
        prompt.append("      \"level\": \"N4\",\n");
        prompt.append("      \"numericScore\": null,\n");
        prompt.append("      \"evidence\": \"Japanese N4\",\n");
        prompt.append("      \"evidenceText\": \"Japanese N4\",\n");
        prompt.append("      \"sourceSection\": \"Languages\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"softSkills\": [\"Teamwork\"],\n");
        prompt.append("  \"certificates\": [\"Coursera programming courses\"],\n");
        prompt.append("  \"summary\": \"Evidence digest from the CV: education, technical skills, projects, languages, and work experience if present.\"\n");
        prompt.append("}\n\n");
        if (jobContext != null && !jobContext.isBlank()) {
            prompt.append("Job context:\n");
            prompt.append(jobContext.trim()).append("\n\n");
        }
        prompt.append("CV text:\n");
        prompt.append(rawCvText);
        return prompt.toString();
    }

    private String callGemini(String apiKey, String requestJson,
            String operation, String model, int attempt, int maxAttempts)
                   throws Exception {
        HttpURLConnection connection = null;
        long startedAt = System.nanoTime();
        int readTimeout = SEMANTIC_OPERATION.equals(operation)
                ? SEMANTIC_READ_TIMEOUT_MS : READ_TIMEOUT_MS;
        try {
            LOGGER.info("Gemini endpoint: " + GeminiConfig.ENDPOINT);
            LOGGER.info("Gemini model: " + model);
            connection = (HttpURLConnection) new URL(GeminiConfig.ENDPOINT)
                           .openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(readTimeout);
            connection.setDoOutput(true);
            connection.setRequestProperty("x-goog-api-key", apiKey);
            connection.setRequestProperty(
                           "Content-Type", "application/json");
            LOGGER.log(Level.INFO,
                    "Gemini operation={0}, model={1}, attempt={2}/{3}, "
                    + "readTimeoutMs={4}",
                    new Object[]{operation, model, attempt,
                        maxAttempts, readTimeout});

            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(requestJson.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = connection.getResponseCode();
            LOGGER.info("Gemini HTTP status code: " + responseCode);
            String responseBody = readStream(
                           responseCode == HttpURLConnection.HTTP_OK
                                          ? connection.getInputStream()
                                          : connection.getErrorStream());

            if (SEMANTIC_OPERATION.equals(operation)) {
                SemanticMatchingDiagnostics.log(LOGGER,
                        "geminiSemanticInteractionResponseBody={0}",
                        preview(responseBody));
            }

            if (responseCode != HttpURLConnection.HTTP_OK) {
                LOGGER.log(Level.WARNING,
                        "Gemini HTTP failure. operation={0}, model={1}, "
                        + "attempt={2}/{3}, status={4}, durationMs={5}, "
                        + "responseBodyPreview={6}",
                        new Object[]{operation, model, attempt,
                            maxAttempts, responseCode,
                            elapsedMillis(startedAt), preview(responseBody)});
                if (isSameKeyRetryableHttpStatus(responseCode)
                        && attempt < maxAttempts) {
                    long retryDelayMs = determineRetryDelayMillis(
                            connection, responseCode, responseBody);
                    LOGGER.log(Level.WARNING,
                            "Gemini quota failure; retrying same key. "
                            + "operation={0}, model={1}, nextAttempt={2}/{3}, "
                            + "retryDelayMs={4}",
                            new Object[]{operation, model, attempt + 1,
                                maxAttempts, retryDelayMs});
                    waitBeforeRetry(retryDelayMs);
                    return callGemini(apiKey, requestJson,
                            operation, model, attempt + 1, maxAttempts);
                }
                throw new GeminiHttpException(responseCode, model,
                        "HTTP " + responseCode + " for Gemini model " + model
                        + " - " + preview(responseBody));
            }
            if (responseBody == null || responseBody.isBlank()) {
                throw new Exception("Gemini API response body is empty.");
            }
            LOGGER.log(Level.INFO,
                    "Gemini HTTP completed. operation={0}, model={1}, "
                    + "durationMs={2}",
                    new Object[]{operation, model,
                        elapsedMillis(startedAt)});
            return responseBody;
        } catch (SocketTimeoutException ex) {
            long durationMs = elapsedMillis(startedAt);
            LOGGER.log(Level.WARNING,
                    "Gemini client timeout. operation={0}, model={1}, "
                    + "timeoutSeconds={2}, durationMs={3}, "
                    + "exceptionClass={4}, message={5}",
                    new Object[]{operation, model, readTimeout / 1000,
                        durationMs, ex.getClass().getName(),
                        preview(ex.getMessage())});
            throw new GeminiRequestTimeoutException(model,
                    "Timeout - Gemini " + operation
                    + " using model " + model
                    + " request timed out after " + (readTimeout / 1000)
                    + " seconds: " + preview(ex.getMessage()), ex);
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING,
                    "Gemini network failure. operation={0}, model={1}, "
                    + "durationMs={2}, exceptionClass={3}, message={4}",
                    new Object[]{operation, model, elapsedMillis(startedAt),
                        ex.getClass().getName(), preview(ex.getMessage())});
            throw new Exception("Network error - Gemini API request failed: "
                           + preview(ex.getMessage()), ex);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private boolean isQuotaExhausted(GeminiHttpException exception) {
        return exception.getStatusCode() == 429;
    }

    private boolean isFallbackEligibleHttpStatus(int responseCode) {
        return responseCode == 500
                || responseCode == 502
                || responseCode == 503
                || responseCode == 504;
    }

    private boolean isSameKeyRetryableHttpStatus(int responseCode) {
        return responseCode == 429;
    }

    private long determineRetryDelayMillis(HttpURLConnection connection,
            int responseCode, String responseBody) {
        if (responseCode != 429) {
            return DEFAULT_RETRY_DELAY_MS;
        }
        String retryAfter = connection.getHeaderField("Retry-After");
        if (retryAfter != null) {
            try {
                double seconds = Double.parseDouble(retryAfter.trim());
                return boundedRetryDelay(seconds);
            } catch (NumberFormatException ignored) {
                // Fall through to the structured error message.
            }
        }
        Matcher matcher = RETRY_SECONDS_PATTERN.matcher(
                responseBody == null ? "" : responseBody);
        if (matcher.find()) {
            try {
                return boundedRetryDelay(
                        Double.parseDouble(matcher.group(1)));
            } catch (NumberFormatException ignored) {
                // Use the safe default below.
            }
        }
        return DEFAULT_RETRY_DELAY_MS;
    }

    private long boundedRetryDelay(double seconds) {
        long requested = (long) Math.ceil(seconds * 1000.0)
                + RETRY_SAFETY_BUFFER_MS;
        return Math.max(DEFAULT_RETRY_DELAY_MS,
                Math.min(requested, MAX_RETRY_DELAY_MS));
    }

    private void waitBeforeRetry(long retryDelayMs) throws Exception {
        try {
            Thread.sleep(retryDelayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new Exception("Gemini retry was interrupted.", ex);
        }
    }

    private void logResponseProcessingFailure(String operation, String model,
            String stage, Exception ex) {
        LOGGER.log(Level.WARNING,
                "Gemini response processing failed. operation={0}, model={1}, "
                + "stage={2}, exceptionClass={3}, message={4}",
                new Object[]{operation, model, stage,
                    ex.getClass().getName(),
                    preview(ex.getMessage())});
    }

    private static final class GeminiCallResult {

        private final String responseJson;
        private final String model;

        private GeminiCallResult(String responseJson, String model) {
            this.responseJson = responseJson;
            this.model = model;
        }

        private String getResponseJson() {
            return responseJson;
        }

        private String getModel() {
            return model;
        }
    }

    private static final class GeminiHttpException extends Exception {

        private final int statusCode;
        private final String model;

        private GeminiHttpException(int statusCode, String model,
                String message) {
            super(message);
            this.statusCode = statusCode;
            this.model = model;
        }

        private int getStatusCode() {
            return statusCode;
        }

        private String getModel() {
            return model;
        }
    }

    private static final class GeminiRequestTimeoutException
            extends Exception {

        private final String model;

        private GeminiRequestTimeoutException(String model, String message,
                Throwable cause) {
            super(message, cause);
            this.model = model;
        }

        private String getModel() {
            return model;
        }
    }

    private long elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000L;
    }

    private String readStream(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                       new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }

    private String extractOutputText(String responseJson) throws Exception {
        JsonObject root;
        try {
            root = JsonParser.parseString(responseJson).getAsJsonObject();
        } catch (RuntimeException ex) {
            throw new Exception("JSON parse error - "
                           + "failed to parse Gemini API response. "
                           + "Response preview: " + preview(responseJson), ex);
        }

        JsonArray steps = getArray(root, "steps");
        if (steps == null || steps.isEmpty()) {
            throw new Exception(
                           "Gemini Interactions API response does not contain steps[].content[].text.");
        }

        for (JsonElement stepElement : steps) {
            if (!stepElement.isJsonObject()) {
                continue;
            }
            JsonObject step = stepElement.getAsJsonObject();
            if (!"model_output".equals(getString(step, "type"))) {
                continue;
            }
            JsonArray contents = getArray(step, "content");
            if (contents == null) {
                continue;
            }
            for (JsonElement contentElement : contents) {
                if (!contentElement.isJsonObject()) {
                    continue;
                }
                JsonObject content = contentElement.getAsJsonObject();
                if (!"text".equals(getString(content, "type"))) {
                    continue;
                }
                JsonElement textElement = content.get("text");
                if (textElement != null && textElement.isJsonPrimitive()) {
                    String outputText = textElement.getAsString().trim();
                    if (!outputText.isEmpty()) {
                        return outputText;
                    }
                }
            }
        }

        throw new Exception(
                       "Gemini Interactions API response does not contain steps[].content[].text.");
    }

    public static String cleanJsonOutput(String value) {
        if (value == null) {
            return "";
        }
        String stripped = value.trim();
        if (stripped.startsWith("```")) {
            int firstNewLine = stripped.indexOf('\n');
            if (firstNewLine >= 0) {
                stripped = stripped.substring(firstNewLine + 1).trim();
            }
            int lastFence = stripped.lastIndexOf("```");
            if (lastFence >= 0) {
                stripped = stripped.substring(0, lastFence).trim();
            }
        }
        int jsonStart = stripped.indexOf('{');
        int jsonEnd = stripped.lastIndexOf('}');
        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            return stripped.substring(jsonStart, jsonEnd + 1).trim();
        }
        return stripped;
    }

    private CvExtractedData parseExtractedData(String extractedJson)
                   throws Exception {
        try {
            CvExtractedData data = gson.fromJson(
                           extractedJson, CvExtractedData.class);
            if (data == null) {
                return createEmptyData();
            }
            normalizeData(data);
            return data;
        } catch (JsonSyntaxException ex) {
            throw new Exception("JSON parse error - "
                           + "failed to parse Gemini CV extraction JSON. "
                           + "Response preview: " + preview(extractedJson), ex);
        }
    }

    private CvExtractedData createEmptyData() {
        CvExtractedData data = new CvExtractedData();
        data.setGeneralSkills(new ArrayList<>());
        data.setWorkExperiences(new ArrayList<>());
        data.setEducations(new ArrayList<>());
        data.setProjects(new ArrayList<>());
        data.setLanguages(new ArrayList<>());
        data.setSoftSkills(new ArrayList<>());
        data.setCertificates(new ArrayList<>());
        return data;
    }

    private void normalizeData(CvExtractedData data) {
        data.setGeneralSkills(normalizeStringList(data.getGeneralSkills()));
        data.setWorkExperiences(data.getWorkExperiences() == null
                       ? new ArrayList<>() : data.getWorkExperiences());
        data.setEducations(data.getEducations() == null
                       ? new ArrayList<>() : data.getEducations());
        data.setProjects(data.getProjects() == null
                       ? new ArrayList<>() : data.getProjects());
        data.setLanguages(data.getLanguages() == null
                       ? new ArrayList<>() : data.getLanguages());
        data.setSoftSkills(normalizeStringList(data.getSoftSkills()));
        data.setCertificates(normalizeStringList(data.getCertificates()));
        for (WorkExperienceData experience : data.getWorkExperiences()) {
            if (experience != null) {
                experience.setResponsibilities(normalizeStringList(
                        experience.getResponsibilities()));
            }
        }
        for (ProjectExperienceData project : data.getProjects()) {
            if (project != null) {
                project.setTechnologies(normalizeStringList(
                        project.getTechnologies()));
                project.setResponsibilities(normalizeStringList(
                        project.getResponsibilities()));
            }
        }
    }

    private List<String> normalizeStringList(List<String> values) {
        if (values == null) {
            return new ArrayList<>();
        }
        Set<String> uniqueValues = new LinkedHashSet<>();
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                uniqueValues.add(value.trim());
            }
        }
        return new ArrayList<>(uniqueValues);
    }

    private JsonObject getObject(JsonObject object, String memberName) {
        JsonElement element = object.get(memberName);
        return element != null && element.isJsonObject()
                       ? element.getAsJsonObject() : null;
    }

    private JsonArray getArray(JsonObject object, String memberName) {
        JsonElement element = object.get(memberName);
        return element != null && element.isJsonArray()
                       ? element.getAsJsonArray() : null;
    }

    private String getString(JsonObject object, String memberName) {
        JsonElement element = object.get(memberName);
        return element != null && element.isJsonPrimitive()
                       ? element.getAsString() : null;
    }

    private String preview(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replaceAll("\\s+", " ").trim();
        return sanitized.length() <= RESPONSE_PREVIEW_LIMIT
                       ? sanitized
                       : sanitized.substring(0, RESPONSE_PREVIEW_LIMIT) + "...";
    }

    private static final class LocalDateAdapter extends TypeAdapter<LocalDate> {

        @Override
        public void write(JsonWriter writer, LocalDate value)
                throws IOException {
            if (value == null) {
                writer.nullValue();
            } else {
                writer.value(value.toString());
            }
        }

        @Override
        public LocalDate read(JsonReader reader) throws IOException {
            if (reader.peek() == JsonToken.NULL) {
                reader.nextNull();
                return null;
            }
            String value = reader.nextString();
            if (value == null || value.isBlank()) {
                return null;
            }
            try {
                return LocalDate.parse(value.trim());
            } catch (DateTimeParseException exception) {
                return null;
            }
        }
    }

}
