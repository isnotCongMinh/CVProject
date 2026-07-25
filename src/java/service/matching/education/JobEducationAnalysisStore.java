package service.matching.education;

import service.matching.semantic.SemanticMatchingBatchResponse.MajorRequirement;

/** Durable cache contract for JD-level education/major analysis. */
public interface JobEducationAnalysisStore {

    MajorRequirement findValid(String jobId, String requirementsHash,
            String educationRequirement, String analysisVersion);

    void save(String jobId, String requirementsHash,
            String educationRequirement, String analysisVersion,
            MajorRequirement result);
}
