package service.matching.semantic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SkillRelationRequest {

    private final transient String cvApplyId;
    private final transient boolean requiredSkillsImportant;
    private final List<String> requiredSkills;
    private final List<String> candidateSkills;
    private final List<SkillProjectEvidence> projectEvidence;
    private final List<String> responsibilityEvidence;

    public SkillRelationRequest(List<String> requiredSkills,
            List<String> candidateSkills) {
        this(null, false, requiredSkills, candidateSkills,
                new ArrayList<>(), new ArrayList<>());
    }

    public SkillRelationRequest(String cvApplyId,
            boolean requiredSkillsImportant, List<String> requiredSkills,
            List<String> candidateSkills,
            List<SkillProjectEvidence> projectEvidence,
            List<String> responsibilityEvidence) {
        this.cvApplyId = cvApplyId;
        this.requiredSkillsImportant = requiredSkillsImportant;
        this.requiredSkills = immutableCopy(requiredSkills);
        this.candidateSkills = immutableCopy(candidateSkills);
        this.projectEvidence = immutableCopy(projectEvidence);
        this.responsibilityEvidence = immutableCopy(responsibilityEvidence);
    }

    public String getCvApplyId() {
        return cvApplyId;
    }

    public boolean isRequiredSkillsImportant() {
        return requiredSkillsImportant;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public List<String> getCandidateSkills() {
        return candidateSkills;
    }

    public List<SkillProjectEvidence> getProjectEvidence() {
        return projectEvidence;
    }

    public List<String> getResponsibilityEvidence() {
        return responsibilityEvidence;
    }

    private static <T> List<T> immutableCopy(List<T> values) {
        return Collections.unmodifiableList(values == null
                ? new ArrayList<>() : new ArrayList<>(values));
    }
}
