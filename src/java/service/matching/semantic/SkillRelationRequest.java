package service.matching.semantic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SkillRelationRequest {

    private final List<String> requiredSkills;
    private final List<String> candidateSkills;

    public SkillRelationRequest(List<String> requiredSkills,
            List<String> candidateSkills) {
        this.requiredSkills = immutableCopy(requiredSkills);
        this.candidateSkills = immutableCopy(candidateSkills);
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public List<String> getCandidateSkills() {
        return candidateSkills;
    }

    private static List<String> immutableCopy(List<String> values) {
        return Collections.unmodifiableList(values == null
                ? new ArrayList<>() : new ArrayList<>(values));
    }
}
