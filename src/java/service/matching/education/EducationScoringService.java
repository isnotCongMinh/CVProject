package service.matching.education;

import enums.EducationCompletionStatus;
import enums.EducationLevel;
import enums.JobEducation;
import java.util.ArrayList;
import java.util.List;
import model.EducationEvidence;

/** Shared raw-ratio scorer used by all CV source paths. */
public class EducationScoringService {

    private final EducationEvidenceClassifier classifier;

    public EducationScoringService() {
        this(new EducationEvidenceClassifier());
    }

    public EducationScoringService(EducationEvidenceClassifier classifier) {
        this.classifier = classifier == null
                ? new EducationEvidenceClassifier() : classifier;
    }

    public EducationAssessment evaluate(JobEducation requirement,
            List<EducationEvidence> evidence) {
        EducationLevel requiredLevel = requirement == null
                ? EducationLevel.NO_EVIDENCE : requirement.getRequiredLevel();
        boolean active = requiredLevel != EducationLevel.NO_EVIDENCE;
        if (!active) {
            return new EducationAssessment(requiredLevel,
                    EducationLevel.NO_EVIDENCE, new ArrayList<>(), 0.0, false);
        }
        List<EducationEvidence> classified = classifier.classify(evidence);
        EducationLevel completed = highestCompletedLevel(classified);
        return new EducationAssessment(requiredLevel, completed, classified,
                calculateRawRatio(requiredLevel, completed), true);
    }

    public EducationLevel highestCompletedLevel(
            List<EducationEvidence> classified) {
        EducationLevel highest = EducationLevel.NO_EVIDENCE;
        if (classified == null) {
            return highest;
        }
        for (EducationEvidence item : classified) {
            if (item != null && item.getNormalizedStatus()
                    == EducationCompletionStatus.COMPLETED
                    && item.getNormalizedLevel().getRank() > highest.getRank()) {
                highest = item.getNormalizedLevel();
            }
        }
        return highest;
    }

    public double calculateRawRatio(EducationLevel required,
            EducationLevel completed) {
        if (required == null || required == EducationLevel.NO_EVIDENCE
                || completed == null
                || completed == EducationLevel.NO_EVIDENCE) {
            return 0.0;
        }
        int gap = required.getRank() - completed.getRank();
        if (gap <= 0) {
            return 1.0;
        }
        return gap == 1 ? 0.50 : 0.0;
    }
}
