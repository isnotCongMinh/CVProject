package service.matching.semantic;

import java.util.ArrayList;
import java.util.List;

/** Raw semantic response. Java validates it before using any relation. */
public class SemanticMatchingBatchResponse {

    private MajorRequirement majorRequirement;
    private List<MatchItem> technical;
    private List<ExperienceMatchItem> experience;
    private List<MatchItem> project;
    private List<EducationMatchItem> education;
    private List<MatchItem> language;

    public MajorRequirement getMajorRequirement() { return majorRequirement; }
    public void setMajorRequirement(MajorRequirement value) {
        majorRequirement = value;
    }
    public List<MatchItem> getTechnical() { return safe(technical); }
    public void setTechnical(List<MatchItem> value) { technical = value; }
    public List<ExperienceMatchItem> getExperience() {
        return safe(experience);
    }
    public void setExperience(List<ExperienceMatchItem> value) {
        experience = value;
    }
    public List<MatchItem> getProject() { return safe(project); }
    public void setProject(List<MatchItem> value) { project = value; }
    public List<EducationMatchItem> getEducation() { return safe(education); }
    public void setEducation(List<EducationMatchItem> value) {
        education = value;
    }
    public List<MatchItem> getLanguage() { return safe(language); }
    public void setLanguage(List<MatchItem> value) { language = value; }

    private static <T> List<T> safe(List<T> value) {
        return value == null ? new ArrayList<>() : new ArrayList<>(value);
    }

    public static class MatchItem {
        private String jdRequirement;
        private String bestCvEvidence;
        private String relation;
        private Double confidence;
        private String reason;

        public String getJdRequirement() { return jdRequirement; }
        public void setJdRequirement(String value) { jdRequirement = value; }
        public String getBestCvEvidence() { return bestCvEvidence; }
        public void setBestCvEvidence(String value) { bestCvEvidence = value; }
        public String getRelation() { return relation; }
        public void setRelation(String value) { relation = value; }
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double value) { confidence = value; }
        public String getReason() { return reason; }
        public void setReason(String value) { reason = value; }
    }

    public static final class ExperienceMatchItem {
        private String cvExperienceId;
        private String relation;
        private Double confidence;
        private String reason;

        public String getCvExperienceId() { return cvExperienceId; }
        public void setCvExperienceId(String value) { cvExperienceId = value; }
        public String getRelation() { return relation; }
        public void setRelation(String value) { relation = value; }
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double value) { confidence = value; }
        public String getReason() { return reason; }
        public void setReason(String value) { reason = value; }
    }

    public static final class EducationMatchItem {
        private String jdMajor;
        private String cvMajor;
        private String relation;
        private Double confidence;
        private String reason;

        public String getJdMajor() { return jdMajor; }
        public void setJdMajor(String value) { jdMajor = value; }
        public String getCvMajor() { return cvMajor; }
        public void setCvMajor(String value) { cvMajor = value; }
        public String getRelation() { return relation; }
        public void setRelation(String value) { relation = value; }
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double value) { confidence = value; }
        public String getReason() { return reason; }
        public void setReason(String value) { reason = value; }
    }

    public static final class MajorRequirement {
        private boolean majorRequirementFound;
        private List<String> requiredMajors;
        private boolean allowsRelatedMajors;

        public MajorRequirement() { }

        public MajorRequirement(boolean found, List<String> majors,
                boolean allowsRelatedMajors) {
            this.majorRequirementFound = found;
            this.requiredMajors = majors == null
                    ? new ArrayList<>() : new ArrayList<>(majors);
            this.allowsRelatedMajors = allowsRelatedMajors;
        }

        public boolean isMajorRequirementFound() {
            return majorRequirementFound;
        }
        public void setMajorRequirementFound(boolean value) {
            majorRequirementFound = value;
        }
        public List<String> getRequiredMajors() { return safe(requiredMajors); }
        public void setRequiredMajors(List<String> value) {
            requiredMajors = value;
        }
        public boolean isAllowsRelatedMajors() { return allowsRelatedMajors; }
        public void setAllowsRelatedMajors(boolean value) {
            allowsRelatedMajors = value;
        }
    }
}
