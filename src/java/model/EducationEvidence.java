package model;

import enums.EducationClassificationSource;
import enums.EducationCompletionStatus;
import enums.EducationLevel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Shared structured Education evidence for every CV source. */
public class EducationEvidence {

    private String rawEvidence;
    private String degreeName;
    private String institution;
    private String fieldOfStudy;
    private LocalDate startDate;
    private LocalDate endDate;
    private String statusText;
    private EducationLevel normalizedLevel = EducationLevel.NO_EVIDENCE;
    private EducationCompletionStatus normalizedStatus
            = EducationCompletionStatus.UNKNOWN;
    private EducationClassificationSource classificationSource
            = EducationClassificationSource.UNKNOWN;
    private EducationClassificationSource levelSource
            = EducationClassificationSource.UNKNOWN;
    private EducationClassificationSource statusSource
            = EducationClassificationSource.UNKNOWN;
    private double confidence;
    private String matchedKeyword;
    private String matchedEvidence;
    private String reason;

    public EducationEvidence() {
    }

    public EducationEvidence(EducationEvidence source) {
        if (source == null) {
            return;
        }
        rawEvidence = source.rawEvidence;
        degreeName = source.degreeName;
        institution = source.institution;
        fieldOfStudy = source.fieldOfStudy;
        startDate = source.startDate;
        endDate = source.endDate;
        statusText = source.statusText;
        normalizedLevel = source.normalizedLevel;
        normalizedStatus = source.normalizedStatus;
        classificationSource = source.classificationSource;
        levelSource = source.levelSource;
        statusSource = source.statusSource;
        confidence = source.confidence;
        matchedKeyword = source.matchedKeyword;
        matchedEvidence = source.matchedEvidence;
        reason = source.reason;
    }

    public String combinedEvidenceText() {
        List<String> values = new ArrayList<>();
        add(values, rawEvidence);
        add(values, degreeName);
        add(values, institution);
        add(values, fieldOfStudy);
        add(values, statusText);
        return String.join(" | ", values);
    }

    private void add(List<String> values, String value) {
        if (value != null && !value.isBlank()) {
            values.add(value.trim());
        }
    }

    public String getRawEvidence() { return rawEvidence; }
    public void setRawEvidence(String value) { rawEvidence = value; }
    public String getDegreeName() { return degreeName; }
    public void setDegreeName(String value) { degreeName = value; }
    public String getInstitution() { return institution; }
    public void setInstitution(String value) { institution = value; }
    public String getFieldOfStudy() { return fieldOfStudy; }
    public void setFieldOfStudy(String value) { fieldOfStudy = value; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate value) { startDate = value; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate value) { endDate = value; }
    public String getStatusText() { return statusText; }
    public void setStatusText(String value) { statusText = value; }
    public EducationLevel getNormalizedLevel() { return normalizedLevel; }
    public void setNormalizedLevel(EducationLevel value) {
        normalizedLevel = value == null ? EducationLevel.NO_EVIDENCE : value;
    }
    public EducationCompletionStatus getNormalizedStatus() {
        return normalizedStatus;
    }
    public void setNormalizedStatus(EducationCompletionStatus value) {
        normalizedStatus = value == null
                ? EducationCompletionStatus.UNKNOWN : value;
    }
    public EducationClassificationSource getClassificationSource() {
        return classificationSource;
    }
    public void setClassificationSource(EducationClassificationSource value) {
        classificationSource = value == null
                ? EducationClassificationSource.UNKNOWN : value;
    }
    public EducationClassificationSource getLevelSource() { return levelSource; }
    public void setLevelSource(EducationClassificationSource value) {
        levelSource = value == null
                ? EducationClassificationSource.UNKNOWN : value;
    }
    public EducationClassificationSource getStatusSource() { return statusSource; }
    public void setStatusSource(EducationClassificationSource value) {
        statusSource = value == null
                ? EducationClassificationSource.UNKNOWN : value;
    }
    public double getConfidence() { return confidence; }
    public void setConfidence(double value) { confidence = value; }
    public String getMatchedKeyword() { return matchedKeyword; }
    public void setMatchedKeyword(String value) { matchedKeyword = value; }
    public String getMatchedEvidence() { return matchedEvidence; }
    public void setMatchedEvidence(String value) { matchedEvidence = value; }
    public String getReason() { return reason; }
    public void setReason(String value) { reason = value; }
}
