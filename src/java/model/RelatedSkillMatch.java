package model;

import enums.SkillRelationLevel;

/**
 * Validated scoring-domain representation of a semantic skill relation.
 */
public class RelatedSkillMatch {

    private String requiredSkill;
    private String candidateSkill;
    private SkillRelationLevel relationLevel;
    private String reason;
    private double ratio;

    public RelatedSkillMatch() {
    }

    public RelatedSkillMatch(String requiredSkill, String candidateSkill,
            SkillRelationLevel relationLevel, String reason) {
        this.requiredSkill = requiredSkill;
        this.candidateSkill = candidateSkill;
        this.relationLevel = relationLevel;
        this.reason = reason;
        this.ratio = relationLevel == null ? 0.0 : relationLevel.getRatio();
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
        this.ratio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ignoredRatio) {
        this.ratio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }
}
