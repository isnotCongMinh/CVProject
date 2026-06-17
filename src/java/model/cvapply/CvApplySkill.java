package model.cvapply;

public class CvApplySkill {
    private String cvApplySkillId;
    private String skillId;
    private String cvApplyId;

    public CvApplySkill(String cvApplySkillId, String skillId, String cvApplyId) {
        this.cvApplySkillId = cvApplySkillId;
        this.skillId = skillId;
        this.cvApplyId = cvApplyId;
    }

    public CvApplySkill() {
    }

    public String getCvApplySkillId() {
        return cvApplySkillId;
    }

    public void setCvApplySkillId(String cvApplySkillId) {
        this.cvApplySkillId = cvApplySkillId;
    }

    public String getSkillId() {
        return skillId;
    }

    public void setSkillId(String skillId) {
        this.skillId = skillId;
    }

    public String getCvApplyId() {
        return cvApplyId;
    }

    public void setCvApplyId(String cvApplyId) {
        this.cvApplyId = cvApplyId;
    }
    
    
}
