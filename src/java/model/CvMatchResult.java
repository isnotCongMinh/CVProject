package model;

import enums.MatchingCriterion;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class CvMatchResult {

    private String matchResultId;
    private String cvApplyId;
    private String jobId;

    private Double totalScore;
    private Double skillScore;
    private Double experienceScore;
    private Double projectScore;
    private Double educationScore;
    private Double languageScore;
    private final Map<MatchingCriterion, CriterionScore> criterionScores
            = new EnumMap<>(MatchingCriterion.class);

    private String matchedSkills;
    private String missingSkills;
    private List<RelatedSkillMatch> relatedSkills = new ArrayList<>();
    private String strengths;
    private String weaknesses;
    private String aiSummary;
    private String recommendation;

    private String status;
    private String errorMessage;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CvMatchResult() {
    }

    public String getMatchResultId() {
        return matchResultId;
    }

    public void setMatchResultId(String matchResultId) {
        this.matchResultId = matchResultId;
    }

    public String getCvApplyId() {
        return cvApplyId;
    }

    public void setCvApplyId(String cvApplyId) {
        this.cvApplyId = cvApplyId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public Double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Double totalScore) {
        this.totalScore = totalScore;
    }

    public Double getSkillScore() {
        return skillScore;
    }

    public void setSkillScore(Double skillScore) {
        this.skillScore = skillScore;
    }

    public Double getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(Double experienceScore) {
        this.experienceScore = experienceScore;
    }

    public Double getProjectScore() {
        return projectScore;
    }

    public void setProjectScore(Double projectScore) {
        this.projectScore = projectScore;
    }

    public Double getEducationScore() {
        return educationScore;
    }

    public void setEducationScore(Double educationScore) {
        this.educationScore = educationScore;
    }

    public Double getLanguageScore() {
        return languageScore;
    }

    public void setLanguageScore(Double languageScore) {
        this.languageScore = languageScore;
    }

    public CriterionScore getCriterionScore(MatchingCriterion criterion) {
        return criterionScores.get(criterion);
    }

    public void setCriterionScore(CriterionScore criterionScore) {
        if (criterionScore != null && criterionScore.getCriterion() != null) {
            criterionScores.put(criterionScore.getCriterion(), criterionScore);
        }
    }

    public Map<MatchingCriterion, CriterionScore> getCriterionScores() {
        return new EnumMap<>(criterionScores);
    }

    public double getTechnicalWeight() {
        return weight(MatchingCriterion.TECHNICAL);
    }

    public double getExperienceWeight() {
        return weight(MatchingCriterion.EXPERIENCE);
    }

    public double getProjectWeight() {
        return weight(MatchingCriterion.PROJECT);
    }

    public double getEducationWeight() {
        return weight(MatchingCriterion.EDUCATION);
    }

    public double getLanguageWeight() {
        return weight(MatchingCriterion.LANGUAGE);
    }

    public boolean isTechnicalVisible() {
        return hasPositiveFiniteWeight(MatchingCriterion.TECHNICAL);
    }

    public boolean isExperienceVisible() {
        return hasPositiveFiniteWeight(MatchingCriterion.EXPERIENCE);
    }

    public boolean isProjectVisible() {
        return hasPositiveFiniteWeight(MatchingCriterion.PROJECT);
    }

    public boolean isEducationVisible() {
        return hasPositiveFiniteWeight(MatchingCriterion.EDUCATION);
    }

    public boolean isLanguageVisible() {
        return hasPositiveFiniteWeight(MatchingCriterion.LANGUAGE);
    }

    public boolean isTechnicalActive() {
        return active(MatchingCriterion.TECHNICAL);
    }

    public boolean isExperienceActive() {
        return active(MatchingCriterion.EXPERIENCE);
    }

    public boolean isProjectActive() {
        return active(MatchingCriterion.PROJECT);
    }

    public boolean isEducationActive() {
        return active(MatchingCriterion.EDUCATION);
    }

    public boolean isLanguageActive() {
        return active(MatchingCriterion.LANGUAGE);
    }

    public boolean isTechnicalImportant() {
        return important(MatchingCriterion.TECHNICAL);
    }

    public boolean isExperienceImportant() {
        return important(MatchingCriterion.EXPERIENCE);
    }

    public boolean isProjectImportant() {
        return important(MatchingCriterion.PROJECT);
    }

    public boolean isEducationImportant() {
        return important(MatchingCriterion.EDUCATION);
    }

    public boolean isLanguageImportant() {
        return important(MatchingCriterion.LANGUAGE);
    }

    public double getTechnicalRawMatchRatio() {
        return rawRatio(MatchingCriterion.TECHNICAL);
    }

    public double getExperienceRawMatchRatio() {
        return rawRatio(MatchingCriterion.EXPERIENCE);
    }

    public double getProjectRawMatchRatio() {
        return rawRatio(MatchingCriterion.PROJECT);
    }

    public double getEducationRawMatchRatio() {
        return rawRatio(MatchingCriterion.EDUCATION);
    }

    public double getLanguageRawMatchRatio() {
        return rawRatio(MatchingCriterion.LANGUAGE);
    }

    public double getTechnicalAdjustedMatchRatio() {
        return adjustedRatio(MatchingCriterion.TECHNICAL);
    }

    public double getExperienceAdjustedMatchRatio() {
        return adjustedRatio(MatchingCriterion.EXPERIENCE);
    }

    public double getProjectAdjustedMatchRatio() {
        return adjustedRatio(MatchingCriterion.PROJECT);
    }

    public double getEducationAdjustedMatchRatio() {
        return adjustedRatio(MatchingCriterion.EDUCATION);
    }

    public double getLanguageAdjustedMatchRatio() {
        return adjustedRatio(MatchingCriterion.LANGUAGE);
    }

    private double weight(MatchingCriterion criterion) {
        CriterionScore score = criterionScores.get(criterion);
        return score == null ? criterion.getBaseWeight()
                : score.getEffectiveWeight();
    }

    private boolean hasPositiveFiniteWeight(MatchingCriterion criterion) {
        CriterionScore score = criterionScores.get(criterion);
        if (score == null) {
            return false;
        }
        double maxScore = score.getEffectiveWeight();
        return Double.isFinite(maxScore) && maxScore > 0.0;
    }

    private boolean active(MatchingCriterion criterion) {
        CriterionScore score = criterionScores.get(criterion);
        return score == null || score.isActive();
    }

    private boolean important(MatchingCriterion criterion) {
        CriterionScore score = criterionScores.get(criterion);
        return score == null || score.isImportant();
    }

    private double rawRatio(MatchingCriterion criterion) {
        CriterionScore score = criterionScores.get(criterion);
        return score == null ? legacyRatio(criterion)
                : score.getRawMatchRatio();
    }

    private double adjustedRatio(MatchingCriterion criterion) {
        CriterionScore score = criterionScores.get(criterion);
        return score == null ? legacyRatio(criterion)
                : score.getAdjustedMatchRatio();
    }

    private double legacyRatio(MatchingCriterion criterion) {
        Double component = switch (criterion) {
            case TECHNICAL -> skillScore;
            case EXPERIENCE -> experienceScore;
            case PROJECT -> projectScore;
            case EDUCATION -> educationScore;
            case LANGUAGE -> languageScore;
        };
        if (component == null) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0,
                component / criterion.getBaseWeight()));
    }

    public String getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(String matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<RelatedSkillMatch> getRelatedSkills() {
        return relatedSkills;
    }

    public void setRelatedSkills(List<RelatedSkillMatch> relatedSkills) {
        this.relatedSkills = relatedSkills == null
                ? new ArrayList<>() : new ArrayList<>(relatedSkills);
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getWeaknesses() {
        return weaknesses;
    }

    public void setWeaknesses(String weaknesses) {
        this.weaknesses = weaknesses;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
