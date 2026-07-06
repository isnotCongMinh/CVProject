package service.matching.extraction;

import java.util.Collections;
import java.util.List;
import model.CvExtractedData;

public class AiCvExtractionService {

    private final AiCvExtractionClient client;

    public AiCvExtractionService() {
        this(new MockAiCvExtractionClient());
    }

    public AiCvExtractionService(AiCvExtractionClient client) {
        this.client = client == null ? new MockAiCvExtractionClient() : client;
    }

    /**
     * Calls the mock AI extraction layer and normalizes its result.
     * This service is intentionally API-free for now; later it can receive a
     * real AiCvExtractionClient while the rule-based Java scorer stays intact.
     */
    public CvExtractedData extractCvData(String rawCvText, String jobContext)
            throws Exception {
        if (rawCvText == null || rawCvText.isBlank()) {
            return createEmptyExtractedData();
        }

        CvExtractedData data = client.extractCvData(rawCvText, jobContext);
        if (data == null) {
            return createEmptyExtractedData();
        }
        normalizeLists(data);
        return data;
    }

    private CvExtractedData createEmptyExtractedData() {
        CvExtractedData data = new CvExtractedData();
        normalizeLists(data);
        return data;
    }

    private void normalizeLists(CvExtractedData data) {
        data.setTechnicalSkills(emptyIfNull(data.getTechnicalSkills()));
        data.setProjects(emptyIfNull(data.getProjects()));
        data.setLanguages(emptyIfNull(data.getLanguages()));
        data.setSoftSkills(emptyIfNull(data.getSoftSkills()));
        data.setCertificates(emptyIfNull(data.getCertificates()));
    }

    private <T> List<T> emptyIfNull(List<T> values) {
        return values == null ? Collections.emptyList() : values;
    }
}
