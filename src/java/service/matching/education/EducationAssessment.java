package service.matching.education;

import enums.EducationCompletionStatus;
import enums.EducationLevel;
import java.util.ArrayList;
import java.util.List;
import model.EducationEvidence;

/** Immutable result of shared Education classification and raw scoring. */
public final class EducationAssessment {

    private final EducationLevel requiredLevel;
    private final EducationLevel completedLevel;
    private final List<EducationEvidence> evidence;
    private final EducationEvidence matchingEvidence;
    private final double rawRatio;
    private final boolean active;

    EducationAssessment(EducationLevel requiredLevel,
            EducationLevel completedLevel, List<EducationEvidence> evidence,
            EducationEvidence matchingEvidence, double rawRatio,
            boolean active) {
        this.requiredLevel = requiredLevel;
        this.completedLevel = completedLevel;
        this.evidence = evidence == null
                ? new ArrayList<>() : new ArrayList<>(evidence);
        this.matchingEvidence = matchingEvidence == null
                ? null : new EducationEvidence(matchingEvidence);
        this.rawRatio = rawRatio;
        this.active = active;
    }

    public EducationLevel getRequiredLevel() { return requiredLevel; }
    public EducationLevel getCompletedLevel() { return completedLevel; }
    public List<EducationEvidence> getEvidence() {
        return new ArrayList<>(evidence);
    }
    public EducationEvidence getMatchingEvidence() {
        return matchingEvidence == null
                ? null : new EducationEvidence(matchingEvidence);
    }
    public double getRawRatio() { return rawRatio; }
    public boolean isActive() { return active; }

    public String formatExplanation(double adjustedRatio) {
        if (!active) {
            return "";
        }
        StringBuilder value = new StringBuilder();
        value.append("JD y\u00eau c\u1ea7u: ").append(display(requiredLevel));
        EducationEvidence selected = matchingEvidence == null
                ? selectDisplayEvidence() : matchingEvidence;
        if (selected == null) {
            value.append("\nKh\u00f4ng t\u00ecm th\u1ea5y b\u1eb1ng ch\u1ee9ng h\u1ecdc v\u1ea5n \u0111\u00e3 ho\u00e0n th\u00e0nh");
        } else {
            appendClassification(value, selected,
                    selected.getNormalizedLevel());
            if (matchingEvidence == null
                    && completedLevel == EducationLevel.NO_EVIDENCE) {
                value.append("\nB\u1eb1ng ch\u1ee9ng n\u00e0y ch\u01b0a x\u00e1c nh\u1eadn \u0111\u00e3 ho\u00e0n th\u00e0nh y\u00eau c\u1ea7u c\u1ee7a JD");
            }
        }
        return value.toString();
    }

    private void appendClassification(StringBuilder value,
            EducationEvidence selected, EducationLevel level) {
        value.append("\nEvidence: ").append(evidenceText(selected));
        value.append("\nPh\u00e2n lo\u1ea1i: ").append(display(level));
        value.append("\nTr\u1ea1ng th\u00e1i: ")
                .append(display(selected.getNormalizedStatus()));
    }

    private EducationEvidence selectDisplayEvidence() {
        EducationEvidence first = null;
        EducationEvidence highestCompleted = null;
        for (EducationEvidence item : evidence) {
            if (item == null) {
                continue;
            }
            if (first == null) {
                first = item;
            }
            if (item.getNormalizedStatus()
                    == EducationCompletionStatus.COMPLETED
                    && (highestCompleted == null
                    || item.getNormalizedLevel().getRank()
                    > highestCompleted.getNormalizedLevel().getRank())) {
                highestCompleted = item;
            }
        }
        return highestCompleted == null ? first : highestCompleted;
    }

    private String evidenceText(EducationEvidence item) {
        String text = item == null ? null : item.getRawEvidence();
        if (text == null || text.isBlank()) {
            text = item == null ? null : item.combinedEvidenceText();
        }
        return text == null || text.isBlank()
                ? "Kh\u00f4ng c\u00f3" : text.trim();
    }

    private String display(EducationLevel level) {
        return level == null ? "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh"
                : level.getDisplayName();
    }

    private String display(EducationCompletionStatus status) {
        if (status == null) {
            return "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh";
        }
        return switch (status) {
            case COMPLETED -> "\u0110\u00e3 ho\u00e0n th\u00e0nh";
            case IN_PROGRESS -> "\u0110ang h\u1ecdc";
            case NOT_COMPLETED -> "Ch\u01b0a ho\u00e0n th\u00e0nh";
            case UNKNOWN -> "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh";
        };
    }

}
