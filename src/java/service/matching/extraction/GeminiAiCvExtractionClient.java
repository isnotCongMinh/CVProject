package service.matching.extraction;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import model.CvExtractedData;

public class GeminiAiCvExtractionClient implements AiCvExtractionClient {

    private static final Logger LOGGER
                   = Logger.getLogger(GeminiAiCvExtractionClient.class.getName());

    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 60000;
    private static final int RESPONSE_PREVIEW_LIMIT = 500;

    private final Gson gson = new Gson();

    public static boolean isConfigured() {
        String apiKey = trimToNull(GeminiConfig.API_KEY);
        return apiKey != null && !startsWithSetxCommand(apiKey);
    }

    public static String requireApiKey() throws Exception {
        String apiKey = trimToNull(GeminiConfig.API_KEY);
        if (apiKey == null || apiKey.isBlank()) {
            throw new Exception("Gemini API key is not configured in GeminiConfig.");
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

        String apiKey = getApiKey();
        String requestJson = buildRequestJson(rawCvText, jobContext);
        String responseJson = callGemini(apiKey, requestJson);
        String outputText = extractOutputText(responseJson);
        String extractedJson = stripCodeFence(outputText);
        return parseExtractedData(extractedJson);
    }

    private String getApiKey() throws Exception {
        String apiKey = requireApiKey();
        logApiKeyDiagnostics(apiKey);
        return apiKey;
    }

    private String buildRequestJson(String rawCvText, String jobContext) {
        JsonObject root = new JsonObject();
        root.addProperty("model", GeminiConfig.MODEL);
        root.addProperty("input", buildPrompt(rawCvText, jobContext));
        return gson.toJson(root);
    }

    private String buildPrompt(String rawCvText, String jobContext) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Extract structured information from CV text for IT recruitment matching.\n");
        prompt.append("Do NOT calculate final matching score.\n");
        prompt.append("Do NOT judge whether the candidate should pass or fail.\n");
        prompt.append("Extract only evidence explicitly present in the CV text; do not invent missing skills, projects, years, companies, or education.\n");
        prompt.append("For each project, keep a short evidence-based description and technologies actually mentioned in that project.\n");
        prompt.append("For languages, put the exact short CV evidence into the evidence field when available.\n");
        prompt.append("The summary must be an evidence digest only, not a suitability recommendation.\n");
        prompt.append("Technical skills must include only IT technical/job skills.\n");
        prompt.append("Language ability must go only into languages.\n");
        prompt.append("Soft skills go only into softSkills.\n");
        prompt.append("Certificates go only into certificates.\n");
        prompt.append("Normalize:\n");
        prompt.append("- Java Script -> JavaScript\n");
        prompt.append("- SQL database -> SQL\n");
        prompt.append("- Japanese Intermediate level N4 -> Japanese N4 in languages\n");
        prompt.append("- English Intermediate proficiency -> English Intermediate in languages\n");
        prompt.append("If information is missing, return empty array or null.\n");
        prompt.append("Return JSON only, no markdown, no explanation outside JSON.\n\n");
        prompt.append("Expected JSON format:\n");
        prompt.append("{\n");
        prompt.append("  \"technicalSkills\": [\"Java\", \"SQL\"],\n");
        prompt.append("  \"yearsOfExperience\": 0.0,\n");
        prompt.append("  \"educationLevel\": \"Bachelor\",\n");
        prompt.append("  \"educationMajor\": \"Software Engineering\",\n");
        prompt.append("  \"projects\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"Online Reading Website\",\n");
        prompt.append("      \"description\": \"Developed a web application for reading stories online.\",\n");
        prompt.append("      \"technologies\": [\"Java\", \"JSP\", \"Servlet\", \"SQL\"],\n");
        prompt.append("      \"role\": \"Developer\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"languages\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"English\",\n");
        prompt.append("      \"level\": \"Intermediate\",\n");
        prompt.append("      \"evidence\": \"English Intermediate\"\n");
        prompt.append("    },\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"Japanese\",\n");
        prompt.append("      \"level\": \"N4\",\n");
        prompt.append("      \"evidence\": \"Japanese N4\"\n");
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

    private String callGemini(String apiKey, String requestJson)
                   throws Exception {
        HttpURLConnection connection = null;
        try {
            LOGGER.info("Gemini endpoint: " + GeminiConfig.ENDPOINT);
            LOGGER.info("Gemini model: " + GeminiConfig.MODEL);
            LOGGER.info("Gemini API key transport: header x-goog-api-key");
            connection = (HttpURLConnection) new URL(GeminiConfig.ENDPOINT)
                           .openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setRequestProperty("x-goog-api-key", apiKey);
            connection.setRequestProperty(
                           "Content-Type", "application/json");

            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(requestJson.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = connection.getResponseCode();
            LOGGER.info("Gemini HTTP status code: " + responseCode);
            String responseBody = readStream(
                           responseCode == HttpURLConnection.HTTP_OK
                                          ? connection.getInputStream()
                                          : connection.getErrorStream());

            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new Exception("HTTP " + responseCode
                               + " for Gemini model " + GeminiConfig.MODEL
                               + " - " + preview(responseBody));
            }
            if (responseBody == null || responseBody.isBlank()) {
                throw new Exception("Gemini API response body is empty.");
            }
            return responseBody;
        } catch (SocketTimeoutException ex) {
            throw new Exception("Timeout - Gemini API request timed out: "
                           + preview(ex.getMessage()), ex);
        } catch (IOException ex) {
            throw new Exception("Network error - Gemini API request failed: "
                           + preview(ex.getMessage()), ex);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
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

    private String stripCodeFence(String value) {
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
        data.setTechnicalSkills(new ArrayList<>());
        data.setProjects(new ArrayList<>());
        data.setLanguages(new ArrayList<>());
        data.setSoftSkills(new ArrayList<>());
        data.setCertificates(new ArrayList<>());
        return data;
    }

    private void normalizeData(CvExtractedData data) {
        data.setTechnicalSkills(normalizeStringList(data.getTechnicalSkills()));
        data.setProjects(data.getProjects() == null
                       ? new ArrayList<>() : data.getProjects());
        data.setLanguages(data.getLanguages() == null
                       ? new ArrayList<>() : data.getLanguages());
        data.setSoftSkills(normalizeStringList(data.getSoftSkills()));
        data.setCertificates(normalizeStringList(data.getCertificates()));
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

    private static void logApiKeyDiagnostics(String apiKey) {
        LOGGER.info("Gemini API key source: GeminiConfig");
        LOGGER.info("Gemini API key length: "
                       + (apiKey == null ? 0 : apiKey.length()));
    }
}
