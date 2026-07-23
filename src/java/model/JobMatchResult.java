package model;

import java.time.LocalDateTime;
import java.util.List;
import model.AiJobAnalysisResult;

public class JobMatchResult {

    private String jobId;
    private String title;
    private String companyName;
    private String location;
    private String salary;
    private String experience;
    private String level;

    private int totalJobSkills;
    private int matchedSkillCount;
    private double matchScore;
    private String matchLevel;
    private LocalDateTime createdAt;
    private CvMatchResult matchResult;

    private List<String> matchedSkills;
    private List<String> missingSkills;

    private String aiSummary;
    private String aiStrengths;
    private String aiImprovements;
    
    private AiJobAnalysisResult aiAnalysis;

    public JobMatchResult(String jobId, String companyName, String location, String salary, String experience, String level, int totalJobSkills, int matchedSkillCount, double matchScore, List<String> matchedSkills, List<String> missingSkills, String aiSummary, String aiStrengths, String aiImprovements, AiJobAnalysisResult aiAnalysis) {
        this.jobId = jobId;
        this.companyName = companyName;
        this.location = location;
        this.salary = salary;
        this.experience = experience;
        this.level = level;
        this.totalJobSkills = totalJobSkills;
        this.matchedSkillCount = matchedSkillCount;
        this.matchScore = matchScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.aiSummary = aiSummary;
        this.aiStrengths = aiStrengths;
        this.aiImprovements = aiImprovements;
        this.aiAnalysis = aiAnalysis;
    }
    
    

    public AiJobAnalysisResult getAiAnalysis() {
        return aiAnalysis;
    }

    public void setAiAnalysis(AiJobAnalysisResult aiAnalysis) {
        this.aiAnalysis = aiAnalysis;
    }

    public JobMatchResult() {
    }


    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    public String getAiStrengths() {
        return aiStrengths;
    }

    public void setAiStrengths(String aiStrengths) {
        this.aiStrengths = aiStrengths;
    }

    public String getAiImprovements() {
        return aiImprovements;
    }

    public void setAiImprovements(String aiImprovements) {
        this.aiImprovements = aiImprovements;
    }


    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getMatchLevel() {
        return matchLevel;
    }

    public void setMatchLevel(String matchLevel) {
        this.matchLevel = matchLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public CvMatchResult getMatchResult() {
        return matchResult;
    }

    public void setMatchResult(CvMatchResult matchResult) {
        this.matchResult = matchResult;
    }
}
