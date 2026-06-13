package model;

public class CvSkill {

    private String CvSkillId;
    private String skillId;
    private String cvId;

    public CvSkill() {
    }

    public CvSkill(String CvSkillId, String skillId, String cvId) {
        this.CvSkillId = CvSkillId;
        this.skillId = skillId;
        this.cvId = cvId;
    }

    public String getCvSkillId() {
        return CvSkillId;
    }

    public void setCvSkillId(String CvSkillId) {
        this.CvSkillId = CvSkillId;
    }

    public String getSkillId() {
        return skillId;
    }

    public void setSkillId(String skillId) {
        this.skillId = skillId;
    }

    public String getCvId() {
        return cvId;
    }

    public void setCvId(String cvId) {
        this.cvId = cvId;
    }

    


}