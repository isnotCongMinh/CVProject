package service.matching.education;

import enums.EducationClassificationSource;
import enums.EducationCompletionStatus;
import enums.EducationLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.EducationEvidence;

/** Immutable result of shared Education classification and raw scoring. */
public final class EducationAssessment {

    private final EducationLevel requiredLevel;
    private final EducationLevel completedLevel;
    private final List<EducationEvidence> evidence;
    private final double rawRatio;
    private final boolean active;

    EducationAssessment(EducationLevel requiredLevel,
            EducationLevel completedLevel, List<EducationEvidence> evidence,
            double rawRatio, boolean active) {
        this.requiredLevel = requiredLevel;
        this.completedLevel = completedLevel;
        this.evidence = evidence == null
                ? new ArrayList<>() : new ArrayList<>(evidence);
        this.rawRatio = rawRatio;
        this.active = active;
    }

    public EducationLevel getRequiredLevel() { return requiredLevel; }
    public EducationLevel getCompletedLevel() { return completedLevel; }
    public List<EducationEvidence> getEvidence() {
        return new ArrayList<>(evidence);
    }
    public double getRawRatio() { return rawRatio; }
    public boolean isActive() { return active; }

    public String formatExplanation(double adjustedRatio) {
        if (!active) {
            return "";
        }
        StringBuilder value = new StringBuilder();
        value.append("JD y\u00eau c\u1ea7u: ").append(display(requiredLevel));
        EducationEvidence selected = selectDisplayEvidence();
        if (selected == null || completedLevel == EducationLevel.NO_EVIDENCE) {
            value.append("\nKh\u00f4ng t\u00ecm th\u1ea5y b\u1eb1ng ch\u1ee9ng h\u1ecdc v\u1ea5n \u0111\u00e3 ho\u00e0n th\u00e0nh");
            if (selected != null) {
                appendClassification(value, selected,
                        selected.getNormalizedLevel());
            }
        } else {
            appendClassification(value, selected, completedLevel);
        }
        value.append("\nEducation Raw Ratio: ")
                .append(formatRatio(rawRatio));
        value.append("\nEducation Adjusted Ratio: ")
                .append(formatRatio(adjustedRatio));
        return value.toString();
    }

    private void appendClassification(StringBuilder value,
            EducationEvidence selected, EducationLevel level) {
        value.append("\nEvidence: ").append(evidenceText(selected));
        value.append("\nPh\u00e2n lo\u1ea1i: ").append(display(level));
        value.append("\nTr\u1ea1ng th\u00e1i: ")
                .append(display(selected.getNormalizedStatus()));
        value.append("\nNgu\u1ed3n ph\u00e2n lo\u1ea1i: ")
                .append(display(selected.getClassificationSource()));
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

    private String display(EducationClassificationSource source) {
        if (source == null) {
            return "Unknown";
        }
        return switch (source) {
            case RULE -> "Rule";
            case GEMINI -> "Gemini";
            case UNKNOWN -> "Unknown";
        };
    }

    private String formatRatio(double ratio) {
        return String.format(Locale.ROOT, "%.2f", ratio);
    }
}
