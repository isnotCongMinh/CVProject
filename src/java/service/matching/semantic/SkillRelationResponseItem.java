package service.matching.semantic;

import java.util.List;

/** Raw AI item. relationLevel deliberately remains a String until validated. */
public class SkillRelationResponseItem {

    private String requiredSkill;
    private String relationLevel;
    private Double confidence;
    private List<String> directRelatedSkills;
    private List<String> contextEvidence;
    private String reason;

    public String getRequiredSkill() {
        return requiredSkill;
    }

    public void setRequiredSkill(String requiredSkill) {
        this.requiredSkill = requiredSkill;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getRelationLevel() {
        return relationLevel;
    }

    public void setRelationLevel(String relationLevel) {
        this.relationLevel = relationLevel;
    }

    public List<String> getDirectRelatedSkills() {
        return directRelatedSkills;
    }

    public void setDirectRelatedSkills(List<String> directRelatedSkills) {
        this.directRelatedSkills = directRelatedSkills;
    }

    public List<String> getContextEvidence() {
        return contextEvidence;
    }

    public void setContextEvidence(List<String> contextEvidence) {
        this.contextEvidence = contextEvidence;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
