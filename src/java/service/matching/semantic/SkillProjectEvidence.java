package service.matching.semantic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Project-scoped CV evidence supplied to semantic skill classification. */
public final class SkillProjectEvidence {

    private final String projectName;
    private final List<String> descriptions;

    public SkillProjectEvidence(String projectName, List<String> descriptions) {
        this.projectName = projectName;
        this.descriptions = Collections.unmodifiableList(descriptions == null
                ? new ArrayList<>() : new ArrayList<>(descriptions));
    }

    public String getProjectName() {
        return projectName;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }
}
