package service.matching.extraction;

import model.CvExtractedData;

public interface AiCvExtractionClient {

    CvExtractedData extractCvData(String rawCvText, String jobContext)
            throws Exception;
}
