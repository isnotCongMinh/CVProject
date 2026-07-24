package service.matching.education;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import model.EducationEvidence;
import service.matching.extraction.GeminiAiCvExtractionClient;

/** Batched Gemini classification using the existing client/configuration. */
public class GeminiEducationClassificationFallback
        implements EducationClassificationFallback {

    private static final String OPERATION = "EDUCATION_CLASSIFICATION";
    private final GeminiAiCvExtractionClient client;
    private final Gson gson = new Gson();

    public GeminiEducationClassificationFallback() {
        this(new GeminiAiCvExtractionClient());
    }

    GeminiEducationClassificationFallback(GeminiAiCvExtractionClient client) {
        this.client = client;
    }

    @Override
    public String classify(List<EducationEvidence> entries,
            List<Integer> originalEntryIndexes) throws Exception {
        if (entries == null || originalEntryIndexes == null
                || entries.size() != originalEntryIndexes.size()) {
            throw new IllegalArgumentException(
                    "Education fallback batch indexes are invalid.");
        }
        return client.generateText(buildPrompt(entries, originalEntryIndexes),
                OPERATION);
    }

    private String buildPrompt(List<EducationEvidence> entries,
            List<Integer> originalEntryIndexes) {
        JsonArray input = new JsonArray();
        for (int i = 0; i < entries.size(); i++) {
            EducationEvidence evidence = entries.get(i);
            JsonObject item = new JsonObject();
            item.addProperty("entryIndex", originalEntryIndexes.get(i));
            item.addProperty("rawEvidence", safe(evidence == null
                    ? null : evidence.getRawEvidence()));
            item.addProperty("degreeName", safe(evidence == null
                    ? null : evidence.getDegreeName()));
            item.addProperty("institution", safe(evidence == null
                    ? null : evidence.getInstitution()));
            item.addProperty("fieldOfStudy", safe(evidence == null
                    ? null : evidence.getFieldOfStudy()));
            item.addProperty("startDate", evidence == null
                    || evidence.getStartDate() == null ? ""
                            : evidence.getStartDate().toString());
            item.addProperty("endDate", evidence == null
                    || evidence.getEndDate() == null ? ""
                            : evidence.getEndDate().toString());
            item.addProperty("statusText", safe(evidence == null
                    ? null : evidence.getStatusText()));
            input.add(item);
        }
        return """
                Classify only the supplied Education evidence entries.
                Do not infer education from Work Experience, job titles, Skills,
                Projects, summaries, or any JD content.
                Do not calculate a score and do not add evidence absent from input.
                If uncertain, return UNKNOWN.
                Return strict JSON only in this shape:
                {
                  "results": [
                    {
                      "entryIndex": 0,
                      "level": "HIGH_SCHOOL|COLLEGE|UNIVERSITY|POSTGRADUATE|UNKNOWN",
                      "status": "COMPLETED|IN_PROGRESS|NOT_COMPLETED|UNKNOWN",
                      "confidence": 0.0,
                      "matchedEvidence": "exact evidence fragment from the input",
                      "reason": "short evidence-based reason"
                    }
                  ]
                }
                Preserve each supplied entryIndex. Input entries:
                """ + gson.toJson(input);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
