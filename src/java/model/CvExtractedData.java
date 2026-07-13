package model;

import java.util.List;

public class CvExtractedData {

    private List<String> technicalSkills;
    private Double yearsOfExperience;
    private String educationLevel;
    private String educationMajor;
    private List<ProjectExperienceData> projects;
    private List<LanguageData> languages;
    private List<String> softSkills;
    private List<String> certificates;
    private String summary;
    private String extractionSource;
    private String extractionErrorMessage;

    public CvExtractedData() {
    }

    public List<String> getTechnicalSkills() {
        return technicalSkills;
    }

    public void setTechnicalSkills(List<String> technicalSkills) {
        this.technicalSkills = technicalSkills;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(String educationLevel) {
        this.educationLevel = educationLevel;
    }

    public String getEducationMajor() {
        return educationMajor;
    }

    public void setEducationMajor(String educationMajor) {
        this.educationMajor = educationMajor;
    }

    public List<ProjectExperienceData> getProjects() {
        return projects;
    }

    public void setProjects(List<ProjectExperienceData> projects) {
        this.projects = projects;
    }

    public List<LanguageData> getLanguages() {
        return languages;
    }

    public void setLanguages(List<LanguageData> languages) {
        this.languages = languages;
    }

    public List<String> getSoftSkills() {
        return softSkills;
    }

    public void setSoftSkills(List<String> softSkills) {
        this.softSkills = softSkills;
    }

    public List<String> getCertificates() {
        return certificates;
    }

    public void setCertificates(List<String> certificates) {
        this.certificates = certificates;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getExtractionSource() {
        return extractionSource;
    }

    public void setExtractionSource(String extractionSource) {
        this.extractionSource = extractionSource;
    }

    public String getExtractionErrorMessage() {
        return extractionErrorMessage;
    }

    public void setExtractionErrorMessage(String extractionErrorMessage) {
        this.extractionErrorMessage = extractionErrorMessage;
    }
}
