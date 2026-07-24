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
        if (matchingEvidence != null) {
            return matchedExplanation(matchingEvidence);
        }
        EducationEvidence selected = selectDisplayEvidence();
        if (selected == null) {
            return "CV chưa cung cấp thông tin học vấn để đối chiếu với yêu cầu "
                    + display(requiredLevel) + " của JD.";
        }
        if (selected.getNormalizedStatus()
                == EducationCompletionStatus.IN_PROGRESS) {
            return "Ứng viên hiện đang học " + studyLevel(selected)
                    + ", chưa đáp ứng yêu cầu "
                    + display(requiredLevel) + " của JD.";
        }
        return "Thông tin học vấn trong CV chưa xác nhận ứng viên đã đáp ứng "
                + "yêu cầu " + display(requiredLevel) + " của JD.";
    }

    private String matchedExplanation(EducationEvidence selected) {
        EducationLevel level = selected.getNormalizedLevel();
        if (selected.getNormalizedStatus()
                == EducationCompletionStatus.IN_PROGRESS) {
            return "Ứng viên hiện đang học " + studyLevel(selected)
                    + ", đáp ứng yêu cầu trình độ tối thiểu là "
                    + lowerFirst(display(requiredLevel)) + ".";
        }
        return "Ứng viên đã tốt nghiệp " + studyLevel(selected)
                + ", đáp ứng yêu cầu " + lowerFirst(display(requiredLevel))
                + " của JD.";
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

    private String studyLevel(EducationEvidence item) {
        EducationLevel level = item == null
                ? EducationLevel.NO_EVIDENCE : item.getNormalizedLevel();
        return switch (level) {
            case HIGH_SCHOOL -> "THPT";
            case COLLEGE -> "Cao đẳng";
            case UNIVERSITY -> "Đại học";
            case POSTGRADUATE -> "Sau đại học";
            case NO_EVIDENCE -> "chương trình học hiện tại";
        };
    }

    private String display(EducationLevel level) {
        return level == null ? "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh"
                : level.getDisplayName();
    }

    private String lowerFirst(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return Character.toLowerCase(value.charAt(0)) + value.substring(1);
    }

}
