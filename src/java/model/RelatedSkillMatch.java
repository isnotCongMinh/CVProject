package model;

import enums.EvidenceSource;
import enums.MatchMethod;
import enums.MatchingCriterion;
import enums.SkillRelationLevel;
import java.util.ArrayList;
import java.util.List;

/**
 * Validated scoring-domain representation of a semantic skill relation.
 */
public class RelatedSkillMatch {

    private String requiredSkill;
    private String candidateSkill;
    private SkillRelationLevel relationLevel;
    private String reason;
    private double scoreRatio;
    private List<String> directRelatedSkills = new ArrayList<>();
    private List<String> contextEvidence = new ArrayList<>();
    private Double confidence;
    private MatchingCriterion criterion;
    private String jdRequirement;
    private String cvEvidence;
    private EvidenceSource evidenceSource;
    private MatchMethod matchMethod;
    private SkillRelationLevel semanticRelation;
    private double factor;

    public RelatedSkillMatch() {
    }

    public RelatedSkillMatch(String requiredSkill, String candidateSkill,
            SkillRelationLevel relationLevel, String reason) {
        this.requiredSkill = requiredSkill;
        this.candidateSkill = candidateSkill;
        this.relationLevel = relationLevel;
        this.reason = reason;
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
        this.criterion = MatchingCriterion.TECHNICAL;
        this.jdRequirement = requiredSkill;
        this.cvEvidence = candidateSkill;
        this.evidenceSource = EvidenceSource.GENERAL_SKILL;
        this.semanticRelation = relationLevel;
        this.factor = this.scoreRatio;
        this.matchMethod = semanticMethod(relationLevel);
        if (candidateSkill != null && !candidateSkill.isBlank()) {
            directRelatedSkills.add(candidateSkill.trim());
        }
    }

    public RelatedSkillMatch(String requiredSkill,
            SkillRelationLevel relationLevel, List<String> directRelatedSkills,
            List<String> contextEvidence, String reason, Double confidence) {
        this.requiredSkill = requiredSkill;
        this.relationLevel = relationLevel;
        this.directRelatedSkills = safeCopy(directRelatedSkills);
        this.contextEvidence = safeCopy(contextEvidence);
        this.candidateSkill = this.directRelatedSkills.isEmpty()
                ? null : this.directRelatedSkills.get(0);
        this.reason = reason;
        this.confidence = confidence;
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
        this.criterion = MatchingCriterion.TECHNICAL;
        this.jdRequirement = requiredSkill;
        this.cvEvidence = this.candidateSkill;
        this.evidenceSource = EvidenceSource.GENERAL_SKILL;
        this.semanticRelation = relationLevel;
        this.factor = this.scoreRatio;
        this.matchMethod = semanticMethod(relationLevel);
    }

    public RelatedSkillMatch(MatchingCriterion criterion,
            String jdRequirement, String cvEvidence,
            EvidenceSource evidenceSource, MatchMethod matchMethod,
            SkillRelationLevel semanticRelation, double factor,
            Double confidence, String reason) {
        this.criterion = criterion;
        this.jdRequirement = jdRequirement;
        this.cvEvidence = cvEvidence;
        this.evidenceSource = evidenceSource;
        this.matchMethod = matchMethod;
        this.semanticRelation = semanticRelation;
        this.factor = clampFactor(factor);
        this.confidence = confidence;
        this.reason = reason;
        this.requiredSkill = jdRequirement;
        this.candidateSkill = cvEvidence;
        this.relationLevel = semanticRelation;
        this.scoreRatio = this.factor;
        if (cvEvidence != null && !cvEvidence.isBlank()) {
            this.directRelatedSkills.add(cvEvidence.trim());
        }
    }

    public String getRequiredSkill() {
        return requiredSkill;
    }

    public void setRequiredSkill(String requiredSkill) {
        this.requiredSkill = requiredSkill;
    }

    public String getCandidateSkill() {
        return candidateSkill;
    }

    public void setCandidateSkill(String candidateSkill) {
        this.candidateSkill = candidateSkill;
    }

    public SkillRelationLevel getRelationLevel() {
        return relationLevel;
    }

    public void setRelationLevel(SkillRelationLevel relationLevel) {
        this.relationLevel = relationLevel;
        this.semanticRelation = relationLevel;
        this.scoreRatio = relationLevel == null ? factor : relationLevel.getRatio();
        if (factor == 0.0 && relationLevel != null) {
            this.factor = relationLevel.getRatio();
        }
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public double getRatio() {
        return scoreRatio;
    }

    public void setRatio(double ignoredRatio) {
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }

    public double getScoreRatio() {
        return scoreRatio;
    }

    public void setScoreRatio(double ignoredRatio) {
        this.scoreRatio = relationLevel == null ? 0.0 : relationLevel.getRatio();
    }

    public List<String> getDirectRelatedSkills() {
        return safeCopy(directRelatedSkills);
    }

    public void setDirectRelatedSkills(List<String> directRelatedSkills) {
        this.directRelatedSkills = safeCopy(directRelatedSkills);
        this.candidateSkill = this.directRelatedSkills.isEmpty()
                ? null : this.directRelatedSkills.get(0);
    }

    public List<String> getContextEvidence() {
        return safeCopy(contextEvidence);
    }

    public void setContextEvidence(List<String> contextEvidence) {
        this.contextEvidence = safeCopy(contextEvidence);
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public MatchingCriterion getCriterion() {
        return criterion == null ? MatchingCriterion.TECHNICAL : criterion;
    }

    public void setCriterion(MatchingCriterion criterion) {
        this.criterion = criterion;
    }

    public String getJdRequirement() {
        return jdRequirement == null ? requiredSkill : jdRequirement;
    }

    public void setJdRequirement(String jdRequirement) {
        this.jdRequirement = jdRequirement;
        this.requiredSkill = jdRequirement;
    }

    public String getCvEvidence() {
        return cvEvidence == null ? candidateSkill : cvEvidence;
    }

    public void setCvEvidence(String cvEvidence) {
        this.cvEvidence = cvEvidence;
        this.candidateSkill = cvEvidence;
    }

    public EvidenceSource getEvidenceSource() {
        return evidenceSource;
    }

    public void setEvidenceSource(EvidenceSource evidenceSource) {
        this.evidenceSource = evidenceSource;
    }

    public MatchMethod getMatchMethod() {
        return matchMethod;
    }

    public void setMatchMethod(MatchMethod matchMethod) {
        this.matchMethod = matchMethod;
    }

    public SkillRelationLevel getSemanticRelation() {
        return semanticRelation == null ? relationLevel : semanticRelation;
    }

    public void setSemanticRelation(SkillRelationLevel semanticRelation) {
        this.semanticRelation = semanticRelation;
        this.relationLevel = semanticRelation;
    }

    public double getFactor() {
        if (factor == 0.0 && scoreRatio > 0.0) {
            return scoreRatio;
        }
        return factor;
    }

    public void setFactor(double factor) {
        this.factor = clampFactor(factor);
        this.scoreRatio = this.factor;
    }

    private static MatchMethod semanticMethod(SkillRelationLevel relation) {
        if (relation == null) {
            return MatchMethod.GEMINI_NONE;
        }
        return switch (relation) {
            case EQUIVALENT, EXACT -> MatchMethod.GEMINI_EQUIVALENT;
            case STRONG -> MatchMethod.GEMINI_STRONG;
            case MODERATE -> MatchMethod.GEMINI_MODERATE;
            case WEAK -> MatchMethod.GEMINI_WEAK;
            case NONE -> MatchMethod.GEMINI_NONE;
        };
    }

    private static double clampFactor(double value) {
        return Double.isFinite(value)
                ? Math.max(0.0, Math.min(1.0, value)) : 0.0;
    }

    private static List<String> safeCopy(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }
}
