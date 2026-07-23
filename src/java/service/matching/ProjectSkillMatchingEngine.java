package service.matching;

import enums.SkillRelationLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.RelatedSkillMatch;
import service.matching.TechnicalSkillMatchingEngine.DirectMatch;
import service.matching.TechnicalSkillMatchingEngine.DirectMatchType;
import service.matching.semantic.SemanticSkillRelationClient;
import service.matching.semantic.SkillProjectEvidence;

/**
 * Scores how well project-scoped CV evidence proves every selected JD skill.
 * Direct and semantic scoring policy is delegated to the shared Technical
 * matching engine; only the evidence source differs.
 */
public final class ProjectSkillMatchingEngine {

    private ProjectSkillMatchingEngine() {
    }

    public static Evaluation evaluate(String cvApplyId,
            boolean projectImportant, List<String> selectedJobSkills,
            List<SkillProjectEvidence> projectEvidence,
            SemanticSkillRelationClient semanticClient) {
        Map<String, String> required = uniqueRequiredSkills(selectedJobSkills);
        List<SkillProjectEvidence> projects = usableProjects(projectEvidence);
        if (required.isEmpty()) {
            return new Evaluation(new ArrayList<>());
        }

        Map<String, SkillEvaluation> evaluated = new LinkedHashMap<>();
        List<String> unresolved = new ArrayList<>();
        for (String requiredSkill : required.values()) {
            DirectProjectMatch direct = findBestDirectMatch(
                    requiredSkill, projects);
            if (direct != null) {
                evaluated.put(requiredSkill, new SkillEvaluation(requiredSkill,
                        1.0, direct.type, direct.projectName,
                        direct.evidence, null));
            } else {
                unresolved.add(requiredSkill);
            }
        }

        if (!unresolved.isEmpty() && !projects.isEmpty()) {
            Map<String, SkillEvaluation> bestRelated = new LinkedHashMap<>();
            Map<String, TechnicalSkillMatchingEngine.Evaluation> semanticCache
                    = new LinkedHashMap<>();
            for (SkillProjectEvidence project : projects) {
                String semanticKey = semanticEvidenceKey(project);
                if (semanticKey == null) {
                    continue;
                }
                TechnicalSkillMatchingEngine.Evaluation semanticEvaluation
                        = semanticCache.get(semanticKey);
                if (semanticEvaluation == null) {
                    semanticEvaluation = TechnicalSkillMatchingEngine.evaluate(
                            cvApplyId, projectImportant, unresolved,
                            Collections.emptyList(), List.of(project),
                            Collections.emptyList(), 1.0, semanticClient);
                    semanticCache.put(semanticKey, semanticEvaluation);
                }
                for (RelatedSkillMatch relation
                        : semanticEvaluation.getRelatedSkills()) {
                    String requiredSkill = clean(relation == null
                            ? null : relation.getRequiredSkill());
                    if (requiredSkill == null
                            || relation.getRelationLevel() == null
                            || relation.getRelationLevel()
                            == SkillRelationLevel.NONE) {
                        continue;
                    }
                    String evidence = firstRelationEvidence(relation);
                    SkillEvaluation candidate = new SkillEvaluation(
                            requiredSkill,
                            relation.getRelationLevel().getRatio(),
                            MatchType.RELATED,
                            clean(project.getProjectName()),
                            evidence, relation);
                    SkillEvaluation current = bestRelated.get(requiredSkill);
                    if (current == null
                            || candidate.getScore() > current.getScore()) {
                        bestRelated.put(requiredSkill, candidate);
                    }
                }
            }
            for (String requiredSkill : unresolved) {
                evaluated.put(requiredSkill, bestRelated.getOrDefault(
                        requiredSkill,
                        SkillEvaluation.unmatched(requiredSkill)));
            }
        } else {
            for (String requiredSkill : unresolved) {
                evaluated.put(requiredSkill, SkillEvaluation.unmatched(
                        requiredSkill));
            }
        }

        List<SkillEvaluation> ordered = new ArrayList<>();
        for (String requiredSkill : required.values()) {
            ordered.add(evaluated.getOrDefault(requiredSkill,
                    SkillEvaluation.unmatched(requiredSkill)));
        }
        return new Evaluation(ordered);
    }

    public static Evaluation empty(List<String> selectedJobSkills) {
        List<SkillEvaluation> skills = new ArrayList<>();
        for (String requiredSkill
                : uniqueRequiredSkills(selectedJobSkills).values()) {
            skills.add(SkillEvaluation.unmatched(requiredSkill));
        }
        return new Evaluation(skills);
    }

    private static DirectProjectMatch findBestDirectMatch(
            String requiredSkill, List<SkillProjectEvidence> projects) {
        DirectProjectMatch aliasMatch = null;
        for (SkillProjectEvidence project : projects) {
            DirectMatch match
                    = TechnicalSkillMatchingEngine.findDirectMatchInEvidence(
                            requiredSkill, projectEvidenceValues(project));
            if (match.getType() == DirectMatchType.EXACT) {
                return new DirectProjectMatch(MatchType.EXACT,
                        clean(project.getProjectName()), match.getEvidence());
            }
            if (match.getType() == DirectMatchType.ALIAS
                    && aliasMatch == null) {
                aliasMatch = new DirectProjectMatch(MatchType.ALIAS,
                        clean(project.getProjectName()), match.getEvidence());
            }
        }
        return aliasMatch;
    }

    private static List<String> projectEvidenceValues(
            SkillProjectEvidence project) {
        List<String> values = new ArrayList<>();
        if (project != null) {
            values.add(project.getProjectName());
            values.addAll(project.getDescriptions());
        }
        return values;
    }

    private static List<SkillProjectEvidence> usableProjects(
            List<SkillProjectEvidence> values) {
        List<SkillProjectEvidence> projects = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (values == null) {
            return projects;
        }
        for (SkillProjectEvidence project : values) {
            if (project == null) {
                continue;
            }
            boolean hasEvidence = clean(project.getProjectName()) != null;
            if (!hasEvidence) {
                for (String description : project.getDescriptions()) {
                    if (clean(description) != null) {
                        hasEvidence = true;
                        break;
                    }
                }
            }
            if (hasEvidence && seen.add(projectKey(project))) {
                projects.add(project);
            }
        }
        return projects;
    }

    private static String projectKey(SkillProjectEvidence project) {
        StringBuilder key = new StringBuilder();
        key.append(clean(project == null ? null : project.getProjectName()))
                .append('|');
        if (project != null) {
            for (String description : project.getDescriptions()) {
                key.append(clean(description)).append('|');
            }
        }
        return key.toString().toLowerCase().replaceAll("\\s+", " ").trim();
    }

    /**
     * Request-local semantic cache key. Project names are excluded because a
     * generic title is not semantic skill evidence; direct title matches have
     * already been handled before this stage.
     */
    private static String semanticEvidenceKey(SkillProjectEvidence project) {
        if (project == null) {
            return null;
        }
        StringBuilder key = new StringBuilder();
        for (String description : project.getDescriptions()) {
            String value = clean(description);
            if (value != null) {
                key.append(value.toLowerCase().replaceAll("\\s+", " "))
                        .append('|');
            }
        }
        return key.length() == 0 ? null : key.toString();
    }

    private static Map<String, String> uniqueRequiredSkills(
            List<String> skills) {
        Map<String, String> unique = new LinkedHashMap<>();
        if (skills == null) {
            return unique;
        }
        for (String skill : skills) {
            String display = clean(skill);
            String canonical = TechnicalSkillMatchingEngine
                    .canonicalSkillName(display);
            if (display != null && !canonical.isEmpty()) {
                unique.putIfAbsent(canonical, display);
            }
        }
        return unique;
    }

    private static String firstRelationEvidence(RelatedSkillMatch relation) {
        if (relation == null) {
            return null;
        }
        for (String evidence : relation.getContextEvidence()) {
            if (clean(evidence) != null) {
                return evidence.trim();
            }
        }
        for (String evidence : relation.getDirectRelatedSkills()) {
            if (clean(evidence) != null) {
                return evidence.trim();
            }
        }
        return null;
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public enum MatchType {
        EXACT,
        ALIAS,
        RELATED,
        NONE
    }

    public static final class SkillEvaluation {

        private final String requiredSkill;
        private final double score;
        private final MatchType matchType;
        private final String projectName;
        private final String evidence;
        private final RelatedSkillMatch relation;

        private SkillEvaluation(String requiredSkill, double score,
                MatchType matchType, String projectName, String evidence,
                RelatedSkillMatch relation) {
            this.requiredSkill = requiredSkill;
            this.score = clamp(score);
            this.matchType = matchType == null ? MatchType.NONE : matchType;
            this.projectName = projectName;
            this.evidence = evidence;
            this.relation = relation;
        }

        private static SkillEvaluation unmatched(String requiredSkill) {
            return new SkillEvaluation(requiredSkill, 0.0, MatchType.NONE,
                    null, null, null);
        }

        public String getRequiredSkill() {
            return requiredSkill;
        }

        public double getScore() {
            return score;
        }

        public MatchType getMatchType() {
            return matchType;
        }

        public String getProjectName() {
            return projectName;
        }

        public String getEvidence() {
            return evidence;
        }

        public RelatedSkillMatch getRelation() {
            return relation;
        }
    }

    public static final class Evaluation {

        private final List<SkillEvaluation> skills;
        private final double rawRatio;

        private Evaluation(List<SkillEvaluation> skills) {
            this.skills = Collections.unmodifiableList(
                    skills == null ? new ArrayList<>()
                            : new ArrayList<>(skills));
            this.rawRatio = this.skills.isEmpty() ? 0.0
                    : clamp(this.skills.stream()
                            .mapToDouble(SkillEvaluation::getScore).sum()
                            / this.skills.size());
        }

        public double getRawRatio() {
            return rawRatio;
        }

        public List<SkillEvaluation> getSkills() {
            return new ArrayList<>(skills);
        }

        public List<String> getExactSkills() {
            return skillNames(MatchType.EXACT);
        }

        public List<String> getAliasSkills() {
            return skillNames(MatchType.ALIAS);
        }

        public List<String> getRelatedSkills() {
            return skillNames(MatchType.RELATED);
        }

        public List<String> getUnmatchedSkills() {
            return skillNames(MatchType.NONE);
        }

        public List<String> getProvenSkills() {
            List<String> proven = new ArrayList<>();
            for (SkillEvaluation skill : skills) {
                if (skill.getMatchType() != MatchType.NONE) {
                    proven.add(skill.getRequiredSkill());
                }
            }
            return proven;
        }

        private List<String> skillNames(MatchType type) {
            List<String> values = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            for (SkillEvaluation skill : skills) {
                if (skill.getMatchType() == type
                        && seen.add(skill.getRequiredSkill())) {
                    values.add(skill.getRequiredSkill());
                }
            }
            return values;
        }
    }

    private static final class DirectProjectMatch {

        private final MatchType type;
        private final String projectName;
        private final String evidence;

        private DirectProjectMatch(MatchType type, String projectName,
                String evidence) {
            this.type = type;
            this.projectName = projectName;
            this.evidence = evidence;
        }
    }

    private static double clamp(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }
}
