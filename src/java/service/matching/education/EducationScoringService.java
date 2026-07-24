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
                    EducationLevel.NO_EVIDENCE, new ArrayList<>(), null,
                    0.0, false);
        }
        List<EducationEvidence> classified = classifier.classify(evidence);
        EducationLevel completed = highestCompletedLevel(classified);
        EducationEvidence matchingEvidence = findMatchingEvidence(
                requiredLevel, classified);
        return new EducationAssessment(requiredLevel, completed, classified,
                matchingEvidence,
                calculateRawRatio(requiredLevel, completed, classified), true);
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

    public double calculateRawRatio(EducationLevel required,
            EducationLevel completed, List<EducationEvidence> classified) {
        if (findMatchingEvidence(required, classified) != null) {
            return 1.0;
        }
        return calculateRawRatio(required, completed);
    }

    private EducationEvidence findMatchingEvidence(EducationLevel required,
            List<EducationEvidence> classified) {
        if (required == null || required == EducationLevel.NO_EVIDENCE
                || classified == null) {
            return null;
        }
        EducationEvidence selected = null;
        for (EducationEvidence item : classified) {
            if (!satisfies(required, item)) {
                continue;
            }
            if (selected == null
                    || item.getNormalizedLevel().getRank()
                    > selected.getNormalizedLevel().getRank()) {
                selected = item;
            }
        }
        return selected;
    }

    private boolean satisfies(EducationLevel required,
            EducationEvidence evidence) {
        if (evidence == null
                || evidence.getNormalizedLevel() == EducationLevel.NO_EVIDENCE) {
            return false;
        }
        if (evidence.getNormalizedStatus()
                == EducationCompletionStatus.COMPLETED) {
            return evidence.getNormalizedLevel().getRank()
                    >= required.getRank();
        }
        // Current study at a higher-education institution proves that the
        // candidate has already passed the completed-high-school prerequisite,
        // but it never proves completion of the current degree.
        return required == EducationLevel.HIGH_SCHOOL
                && evidence.getNormalizedStatus()
                == EducationCompletionStatus.IN_PROGRESS
                && evidence.getNormalizedLevel().getRank()
                >= EducationLevel.COLLEGE.getRank();
    }
}
