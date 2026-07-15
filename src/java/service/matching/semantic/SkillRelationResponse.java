package service.matching.semantic;

import java.util.List;

/** Raw AI response. It must be validated before entering the scoring domain. */
public class SkillRelationResponse {

    private List<SkillRelationResponseItem> skillMatches;

    public List<SkillRelationResponseItem> getSkillMatches() {
        return skillMatches;
    }

    public void setSkillMatches(List<SkillRelationResponseItem> skillMatches) {
        this.skillMatches = skillMatches;
    }
}
