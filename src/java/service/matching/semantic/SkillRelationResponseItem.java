package service.matching.semantic;

/** Raw AI item. relationLevel deliberately remains a String until validated. */
public class SkillRelationResponseItem {

    private String requiredSkill;
    private String bestCandidateSkill;
    private String relationLevel;
    private String reason;

    public String getRequiredSkill() {
        return requiredSkill;
    }

    public void setRequiredSkill(String requiredSkill) {
        this.requiredSkill = requiredSkill;
    }

    public String getBestCandidateSkill() {
        return bestCandidateSkill;
    }

    public void setBestCandidateSkill(String bestCandidateSkill) {
        this.bestCandidateSkill = bestCandidateSkill;
    }

    public String getRelationLevel() {
        return relationLevel;
    }

    public void setRelationLevel(String relationLevel) {
        this.relationLevel = relationLevel;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
