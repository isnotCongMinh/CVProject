package model;

import enums.SkillRelationLevel;
import java.util.ArrayList;
import java.util.List;

/**
 * Validated scoring-domain representation of a semantic skill relation.
 */
public class RelatedSkillMatch {

    private String requiredSkill;
    private String candidateSkill;
    private SkillRelationLevel relationLevel;
    private String reason;
    private double scoreRatio;
    private List<String> directRelatedSkills = new ArrayList<>();
    private List<String> contextEvidence = new ArrayList<>();
    private Double confidence;

    public RelatedSkillMatch() {
    }

    public RelatedSkillMatch(String requiredSkill, String candidateSkill,
            SkillRelationLevel relationLevel, String reason) {
        this.requiredSkill = requiredSkill;
        this.candidateSkill = candidateSkill;
        this.relationLevel = relationLevel;
        this.reason = reason;
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
        if (candidateSkill != null && !candidateSkill.isBlank()) {
            directRelatedSkills.add(candidateSkill.trim());
        }
    }

    public RelatedSkillMatch(String requiredSkill,
            SkillRelationLevel relationLevel, List<String> directRelatedSkills,
            List<String> contextEvidence, String reason, Double confidence) {
        this.requiredSkill = requiredSkill;
        this.relationLevel = relationLevel;
        this.directRelatedSkills = safeCopy(directRelatedSkills);
        this.contextEvidence = safeCopy(contextEvidence);
        this.candidateSkill = this.directRelatedSkills.isEmpty()
                ? null : this.directRelatedSkills.get(0);
        this.reason = reason;
        this.confidence = confidence;
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }

    public String getRequiredSkill() {
        return requiredSkill;
    }

    public void setRequiredSkill(String requiredSkill) {
        this.requiredSkill = requiredSkill;
    }

    public String getCandidateSkill() {
        return candidateSkill;
    }

    public void setCandidateSkill(String candidateSkill) {
        this.candidateSkill = candidateSkill;
    }

    public SkillRelationLevel getRelationLevel() {
        return relationLevel;
    }

    public void setRelationLevel(SkillRelationLevel relationLevel) {
        this.relationLevel = relationLevel;
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public double getRatio() {
        return scoreRatio;
    }

    public void setRatio(double ignoredRatio) {
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }

    public double getScoreRatio() {
        return scoreRatio;
    }

    public void setScoreRatio(double ignoredRatio) {
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }

    public List<String> getDirectRelatedSkills() {
        return safeCopy(directRelatedSkills);
    }

    public void setDirectRelatedSkills(List<String> directRelatedSkills) {
        this.directRelatedSkills = safeCopy(directRelatedSkills);
        this.candidateSkill = this.directRelatedSkills.isEmpty()
                ? null : this.directRelatedSkills.get(0);
    }

    public List<String> getContextEvidence() {
        return safeCopy(contextEvidence);
    }

    public void setContextEvidence(List<String> contextEvidence) {
        this.contextEvidence = safeCopy(contextEvidence);
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    private static List<String> safeCopy(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }
}
