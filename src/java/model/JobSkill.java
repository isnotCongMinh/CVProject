package model;

public class JobSkill {

    private String jobSkillId;
    private String skillId;
    private String jobId;

    public JobSkill() {
    }

    public JobSkill(String jobSkillId, String skillId, String jobId) {
        this.jobSkillId = jobSkillId;
        this.skillId = skillId;
        this.jobId = jobId;
    }

    public String getCandidateSkillId() {
        return jobSkillId;
    }

    public void setCandidateSkillId(String jobSkillId) {
        this.jobSkillId = jobSkillId;
    }

    public String getSkillId() {
        return skillId;
    }

    public void setSkillId(String skillId) {
        this.skillId = skillId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }
}