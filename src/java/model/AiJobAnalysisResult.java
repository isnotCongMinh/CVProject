package model;

import java.util.ArrayList;
import java.util.List;

public class AiJobAnalysisResult {

    private double overallScore;

    private double skillScore;
    private double experienceScore;
    private double projectScore;
    private double educationScore;
    private double certificateScore;

    private String readinessLevel;

    private List<String> matchedSkills = new ArrayList<>();
    private List<String> relatedSkills = new ArrayList<>();
    private List<String> missingSkills = new ArrayList<>();

    private List<String> relevantExperiences = new ArrayList<>();
    private List<String> relevantProjects = new ArrayList<>();
    private List<String> educationFindings = new ArrayList<>();
    private List<String> certificateFindings = new ArrayList<>();

    private List<String> strengths = new ArrayList<>();
    private List<String> improvements = new ArrayList<>();
    private List<String> learningSuggestions = new ArrayList<>();

    private String summary;

    public AiJobAnalysisResult() {
    }

    public double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(double overallScore) {
        this.overallScore = overallScore;
    }

    public double getSkillScore() {
        return skillScore;
    }

    public void setSkillScore(double skillScore) {
        this.skillScore = skillScore;
    }

    public double getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(double experienceScore) {
        this.experienceScore = experienceScore;
    }

    public double getProjectScore() {
        return projectScore;
    }

    public void setProjectScore(double projectScore) {
        this.projectScore = projectScore;
    }

    public double getEducationScore() {
        return educationScore;
    }

    public void setEducationScore(double educationScore) {
        this.educationScore = educationScore;
    }

    public double getCertificateScore() {
        return certificateScore;
    }

    public void setCertificateScore(double certificateScore) {
        this.certificateScore = certificateScore;
    }

    public String getReadinessLevel() {
        return readinessLevel;
    }

    public void setReadinessLevel(String readinessLevel) {
        this.readinessLevel = readinessLevel;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = safeList(matchedSkills);
    }

    public List<String> getRelatedSkills() {
        return relatedSkills;
    }

    public void setRelatedSkills(List<String> relatedSkills) {
        this.relatedSkills = safeList(relatedSkills);
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = safeList(missingSkills);
    }

    public List<String> getRelevantExperiences() {
        return relevantExperiences;
    }

    public void setRelevantExperiences(List<String> relevantExperiences) {
        this.relevantExperiences = safeList(relevantExperiences);
    }

    public List<String> getRelevantProjects() {
        return relevantProjects;
    }

    public void setRelevantProjects(List<String> relevantProjects) {
        this.relevantProjects = safeList(relevantProjects);
    }

    public List<String> getEducationFindings() {
        return educationFindings;
    }

    public void setEducationFindings(List<String> educationFindings) {
        this.educationFindings = safeList(educationFindings);
    }

    public List<String> getCertificateFindings() {
        return certificateFindings;
    }

    public void setCertificateFindings(List<String> certificateFindings) {
        this.certificateFindings = safeList(certificateFindings);
    }

    public List<String> getStrengths() {
        return strengths;
    }

    public void setStrengths(List<String> strengths) {
        this.strengths = safeList(strengths);
    }

    public List<String> getImprovements() {
        return improvements;
    }

    public void setImprovements(List<String> improvements) {
        this.improvements = safeList(improvements);
    }

    public List<String> getLearningSuggestions() {
        return learningSuggestions;
    }

    public void setLearningSuggestions(List<String> learningSuggestions) {
        this.learningSuggestions = safeList(learningSuggestions);
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    private List<String> safeList(List<String> values) {
        return values == null ? new ArrayList<>() : values;
    }
}