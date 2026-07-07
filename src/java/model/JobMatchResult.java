package model;

public class JobMatchResult {

    private String jobId;
    private String companyName;
    private String location;
    private String salary;
    private String experience;
    private String level;

    private int totalJobSkills;
    private int matchedSkillCount;
    private double matchScore;

    public JobMatchResult() {
    }

    public JobMatchResult(String jobId, String companyName, String location, String salary, String experience, String level, int totalJobSkills, int matchedSkillCount, double matchScore) {
        this.jobId = jobId;
        this.companyName = companyName;
        this.location = location;
        this.salary = salary;
        this.experience = experience;
        this.level = level;
        this.totalJobSkills = totalJobSkills;
        this.matchedSkillCount = matchedSkillCount;
        this.matchScore = matchScore;
    }
    
    

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSalary() {
        return salary;
    }

    public void setSalary(String salary) {
        this.salary = salary;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getTotalJobSkills() {
        return totalJobSkills;
    }

    public void setTotalJobSkills(int totalJobSkills) {
        this.totalJobSkills = totalJobSkills;
    }

    public int getMatchedSkillCount() {
        return matchedSkillCount;
    }

    public void setMatchedSkillCount(int matchedSkillCount) {
        this.matchedSkillCount = matchedSkillCount;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }
}