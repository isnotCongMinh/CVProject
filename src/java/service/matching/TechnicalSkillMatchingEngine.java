package service.matching;

import enums.SkillRelationLevel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.RelatedSkillMatch;
import service.matching.semantic.SemanticSkillRelationClient;
import service.matching.semantic.SkillProjectEvidence;
import service.matching.semantic.SkillRelationRequest;
import service.matching.semantic.SkillRelationResponse;
import service.matching.semantic.SkillRelationResponseItem;

/** Shared Java rule engine for exact, alias and semantic skill scoring. */
public final class TechnicalSkillMatchingEngine {

    private static final Logger LOGGER = Logger.getLogger(
            TechnicalSkillMatchingEngine.class.getName());

    private static final Map<String, String> SKILL_ALIASES = new HashMap<>();

    static {
        SKILL_ALIASES.put("js", "javascript");
        SKILL_ALIASES.put("reactjs", "react");
        SKILL_ALIASES.put("react js", "react");
        SKILL_ALIASES.put("nodejs", "node js");
        SKILL_ALIASES.put("sql server", "sql");
        SKILL_ALIASES.put("mysql", "sql");
        SKILL_ALIASES.put("brse", "bridge engineer");
    }

    private TechnicalSkillMatchingEngine() {
    }

    public static Evaluation evaluate(List<String> requiredSkills,
            List<String> candidateSkills, double maxScore,
            SemanticSkillRelationClient semanticClient) {
        return evaluate(null, false, requiredSkills, candidateSkills,
                new ArrayList<>(), new ArrayList<>(), maxScore,
                semanticClient);
    }

    public static Evaluation evaluate(String cvApplyId,
            boolean requiredSkillsImportant, List<String> requiredSkills,
            List<String> candidateSkills,
            List<SkillProjectEvidence> projectEvidence,
            List<String> responsibilityEvidence, double maxScore,
            SemanticSkillRelationClient semanticClient) {
        Map<String, String> required = uniqueCanonicalSkillMap(requiredSkills);
        Map<String, String> candidateExact = uniqueNormalizedSkillMap(
                candidateSkills);
        Map<String, String> candidateCanonical = uniqueCanonicalSkillMap(
                candidateSkills);
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<String> unresolved = new ArrayList<>();
        double ratioTotal = 0.0;

        SemanticMatchingDiagnostics.log(LOGGER,
                "cvApplyId={0}, requiredSkills={1}, requiredSkillImportant={2}, "
                + "candidateExtractedSkills={3}, candidateNormalizedSkills={4}, "
                + "projectNames={5}, projectDescriptions={6}, "
                + "responsibilityEvidence={7}",
                safeId(cvApplyId), new ArrayList<>(required.values()),
                requiredSkillsImportant, safeList(candidateSkills),
                new ArrayList<>(candidateCanonical.keySet()),
                projectNames(projectEvidence),
                flattenProjectEvidence(projectEvidence),
                safeList(responsibilityEvidence));

        for (Map.Entry<String, String> item : required.entrySet()) {
            String requiredSkill = item.getValue();
            String normalizedRequired = normalizeSkillName(requiredSkill);
            boolean exact = candidateExact.containsKey(normalizedRequired);
            boolean alias = !exact && candidateCanonical.containsKey(
                    item.getKey());
            SemanticMatchingDiagnostics.log(LOGGER,
                    "cvApplyId={0}, requiredSkill={1}, exactMatch={2}, "
                    + "aliasMatch={3}",
                    safeId(cvApplyId), requiredSkill, exact, alias);
            if (exact || alias) {
                matched.add(requiredSkill);
                ratioTotal += SkillRelationLevel.EXACT.getRatio();
            } else {
                missing.add(requiredSkill);
                unresolved.add(requiredSkill);
            }
        }

        if (required.isEmpty()) {
            return new Evaluation(maxScore, matched, missing,
                    new ArrayList<>());
        }
        if (unresolved.isEmpty()) {
            return new Evaluation(ratioTotal / required.size() * maxScore,
                    matched, missing, new ArrayList<>());
        }

        SkillRelationRequest request = new SkillRelationRequest(cvApplyId,
                requiredSkillsImportant, unresolved,
                new ArrayList<>(candidateCanonical.values()),
                safeList(projectEvidence), safeList(responsibilityEvidence));
        if (semanticClient == null || !hasSemanticEvidence(request)) {
            LOGGER.log(Level.WARNING,
                    "Semantic skill classification skipped safely. "
                    + "cvApplyId={0}, clientConfigured={1}, evidencePresent={2}",
                    new Object[]{safeId(cvApplyId), semanticClient != null,
                        hasSemanticEvidence(request)});
            return new Evaluation(ratioTotal / required.size() * maxScore,
                    matched, missing, new ArrayList<>());
        }

        SkillRelationResponse response;
        try {
            response = semanticClient.findBestMatches(request);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING,
                    "Semantic skill relation failed; using NONE fallback. "
                    + "cvApplyId={0}, exceptionClass={1}, message={2}",
                    new Object[]{safeId(cvApplyId),
                        ex.getClass().getSimpleName(), safeMessage(ex)});
            LOGGER.log(Level.FINE, "Semantic fallback stack trace.", ex);
            return new Evaluation(ratioTotal / required.size() * maxScore,
                    matched, missing, new ArrayList<>());
        }

        List<RelatedSkillMatch> related = new ArrayList<>();
        Map<String, ValidatedRelation> validated = validate(request, response);
        for (String requiredSkill : unresolved) {
            ValidatedRelation relation = validated.getOrDefault(requiredSkill,
                    ValidatedRelation.none());
            ratioTotal += relation.level.getRatio();
            SemanticMatchingDiagnostics.log(LOGGER,
                    "cvApplyId={0}, requiredSkill={1}, relationLevel={2}, "
                    + "confidence={3}, directRelatedSkills={4}, "
                    + "contextEvidence={5}, mappedRelationScore={6}",
                    safeId(cvApplyId), requiredSkill, relation.level,
                    relation.confidence, relation.directRelatedSkills,
                    relation.contextEvidence, relation.level.getRatio());
            if (relation.level != SkillRelationLevel.NONE) {
                related.add(new RelatedSkillMatch(requiredSkill,
                        relation.level, relation.directRelatedSkills,
                        relation.contextEvidence, relation.reason,
                        relation.confidence));
            }
        }
        return new Evaluation(ratioTotal / required.size() * maxScore,
                matched, missing, related);
    }

    private static Map<String, ValidatedRelation> validate(
            SkillRelationRequest request, SkillRelationResponse response) {
        Map<String, ValidatedRelation> validated = noneRelations(
                request.getRequiredSkills());
        if (response == null || response.getSkillMatches() == null) {
            logInvalid(request, "SKILL_MATCHES_NOT_NULL",
                    "skillMatches is null; NONE fallback retained.");
            return validated;
        }

        Set<String> requiredSet = new LinkedHashSet<>(
                request.getRequiredSkills());
        Map<String, String> candidateEvidence = exactValueMap(
                request.getCandidateSkills());
        Map<String, String> contextualEvidence = contextualEvidenceMap(
                request);
        Set<String> seen = new LinkedHashSet<>();
        for (SkillRelationResponseItem item : response.getSkillMatches()) {
            if (item == null) {
                logInvalid(request, "SKILL_MATCH_ITEM_NOT_NULL",
                        "skillMatches contains null item.");
                continue;
            }
            String requiredSkill = trimToNull(item.getRequiredSkill());
            if (requiredSkill == null || !requiredSet.contains(requiredSkill)
                    || !seen.add(requiredSkill)) {
                logInvalid(request, "REQUIRED_SKILL_IN_REQUEST_UNIQUE",
                        "Gemini returned an unknown, blank, or duplicate required skill.");
                continue;
            }

            SkillRelationLevel level = parseSemanticLevel(
                    item.getRelationLevel());
            if (level == SkillRelationLevel.NONE) {
                logInvalid(request, "RELATION_LEVEL_ENUM",
                        "Missing/invalid semantic relation level.");
                continue;
            }
            List<String> direct = filterEvidence(
                    item.getDirectRelatedSkills(), candidateEvidence,
                    request, "DIRECT_RELATED_SKILLS_IN_REQUEST");
            List<String> context = filterEvidence(
                    item.getContextEvidence(), contextualEvidence,
                    request, "CONTEXT_EVIDENCE_IN_REQUEST");
            if (level == SkillRelationLevel.STRONG && direct.isEmpty()) {
                level = context.isEmpty()
                        ? SkillRelationLevel.NONE : SkillRelationLevel.MODERATE;
                logInvalid(request, "STRONG_REQUIRES_DIRECT_SKILL",
                        "STRONG was downgraded because no direct related skill was supplied.");
            } else if (level == SkillRelationLevel.MODERATE
                    && direct.isEmpty() && context.isEmpty()) {
                level = SkillRelationLevel.NONE;
                logInvalid(request, "MODERATE_REQUIRES_EVIDENCE",
                        "MODERATE was replaced by NONE because evidence was missing.");
            }
            validated.put(requiredSkill, new ValidatedRelation(level, direct,
                    context, trimToNull(item.getReason()),
                    clampConfidence(item.getConfidence())));
        }
        return validated;
    }

    private static List<String> filterEvidence(List<String> values,
            Map<String, String> allowed, SkillRelationRequest request,
            String rule) {
        List<String> filtered = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String value : safeList(values)) {
            String normalized = trimToNull(value);
            if (normalized == null) {
                continue;
            }
            String original = allowed.get(normalized);
            if (original == null) {
                logInvalid(request, rule,
                        "Gemini returned evidence outside the request; value was discarded.");
            } else if (seen.add(original)) {
                filtered.add(original);
            }
        }
        return filtered;
    }

    private static Map<String, ValidatedRelation> noneRelations(
            List<String> requiredSkills) {
        Map<String, ValidatedRelation> relations = new LinkedHashMap<>();
        for (String requiredSkill : safeList(requiredSkills)) {
            relations.put(requiredSkill, ValidatedRelation.none());
        }
        return relations;
    }

    private static SkillRelationLevel parseSemanticLevel(String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return SkillRelationLevel.NONE;
        }
        try {
            SkillRelationLevel level = SkillRelationLevel.valueOf(
                    normalized.toUpperCase(Locale.ROOT));
            return level == SkillRelationLevel.WEAK
                    || level == SkillRelationLevel.MODERATE
                    || level == SkillRelationLevel.STRONG
                    ? level : SkillRelationLevel.NONE;
        } catch (IllegalArgumentException ex) {
            return SkillRelationLevel.NONE;
        }
    }

    private static Double clampConfidence(Double confidence) {
        if (confidence == null || confidence.isNaN()
                || confidence.isInfinite()) {
            return null;
        }
        return Math.max(0.0, Math.min(1.0, confidence));
    }

    private static boolean hasSemanticEvidence(SkillRelationRequest request) {
        return !request.getCandidateSkills().isEmpty()
                || !request.getProjectEvidence().isEmpty()
                || !request.getResponsibilityEvidence().isEmpty();
    }

    private static Map<String, String> contextualEvidenceMap(
            SkillRelationRequest request) {
        Map<String, String> mapped = new LinkedHashMap<>();
        for (SkillProjectEvidence project : request.getProjectEvidence()) {
            if (project == null) {
                continue;
            }
            String projectName = trimToNull(project.getProjectName());
            for (String description : project.getDescriptions()) {
                String value = trimToNull(description);
                if (value != null) {
                    mapped.putIfAbsent(value, projectName == null ? value
                            : projectName + ": " + value);
                }
            }
        }
        for (String responsibility : request.getResponsibilityEvidence()) {
            String value = trimToNull(responsibility);
            if (value != null) {
                mapped.putIfAbsent(value, value);
            }
        }
        return mapped;
    }

    private static List<String> flattenProjectEvidence(
            List<SkillProjectEvidence> projects) {
        List<String> values = new ArrayList<>();
        for (SkillProjectEvidence project : safeList(projects)) {
            if (project == null) {
                continue;
            }
            for (String description : project.getDescriptions()) {
                String value = trimToNull(description);
                if (value != null) {
                    values.add(value);
                }
            }
        }
        return values;
    }

    private static List<String> projectNames(
            List<SkillProjectEvidence> projects) {
        List<String> values = new ArrayList<>();
        for (SkillProjectEvidence project : safeList(projects)) {
            String name = trimToNull(project == null
                    ? null : project.getProjectName());
            if (name != null) {
                values.add(name);
            }
        }
        return values;
    }

    private static Map<String, String> exactValueMap(List<String> values) {
        Map<String, String> mapped = new LinkedHashMap<>();
        for (String value : safeList(values)) {
            String normalized = trimToNull(value);
            if (normalized != null) {
                mapped.putIfAbsent(normalized, normalized);
            }
        }
        return mapped;
    }

    public static String canonicalSkillName(String skillName) {
        String normalized = normalizeSkillName(skillName);
        String alias = SKILL_ALIASES.get(normalized);
        return alias == null ? normalized : alias;
    }

    /**
     * Applies the same exact/alias normalization policy used by Technical
     * matching to text evidence from another criterion. No semantic decision
     * is made here.
     */
    public static DirectMatch findDirectMatchInEvidence(String requiredSkill,
            List<String> evidenceValues) {
        String normalizedRequired = normalizeEvidencePhrase(requiredSkill);
        if (normalizedRequired.isEmpty()) {
            return DirectMatch.none();
        }

        for (String evidence : safeList(evidenceValues)) {
            if (containsEvidencePhrase(evidence, normalizedRequired)) {
                return new DirectMatch(DirectMatchType.EXACT,
                        trimToNull(evidence));
            }
        }

        String canonicalRequired = canonicalSkillName(requiredSkill);
        Set<String> aliasVariants = new LinkedHashSet<>();
        if (!canonicalRequired.isEmpty()
                && !canonicalRequired.equals(normalizedRequired)) {
            aliasVariants.add(canonicalRequired);
        }
        for (Map.Entry<String, String> alias : SKILL_ALIASES.entrySet()) {
            if (canonicalRequired.equals(alias.getValue())
                    && !alias.getKey().equals(normalizedRequired)) {
                aliasVariants.add(alias.getKey());
            }
        }
        for (String evidence : safeList(evidenceValues)) {
            for (String alias : aliasVariants) {
                if (containsEvidencePhrase(evidence, alias)) {
                    return new DirectMatch(DirectMatchType.ALIAS,
                            trimToNull(evidence));
                }
            }
        }
        return DirectMatch.none();
    }

    private static boolean containsEvidencePhrase(String evidence,
            String normalizedPhrase) {
        String normalizedEvidence = normalizeEvidencePhrase(evidence);
        if (normalizedEvidence.isEmpty() || normalizedPhrase.isEmpty()) {
            return false;
        }
        return (" " + normalizedEvidence + " ").contains(
                " " + normalizedPhrase + " ");
    }

    private static String normalizeEvidencePhrase(String value) {
        return normalizeSkillName(value)
                .replaceAll("[^\\p{L}\\p{N}+#]+", " ")
                .replaceAll("\\s+", " ").trim();
    }

    private static Map<String, String> uniqueCanonicalSkillMap(
            List<String> skills) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String skill : safeList(skills)) {
            String normalized = canonicalSkillName(skill);
            if (!normalized.isEmpty() && skill != null) {
                values.putIfAbsent(normalized, skill.trim());
            }
        }
        return values;
    }

    private static Map<String, String> uniqueNormalizedSkillMap(
            List<String> skills) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String skill : safeList(skills)) {
            String normalized = normalizeSkillName(skill);
            if (!normalized.isEmpty() && skill != null) {
                values.putIfAbsent(normalized, skill.trim());
            }
        }
        return values;
    }

    private static String normalizeSkillName(String skillName) {
        if (skillName == null) {
            return "";
        }
        return skillName.trim().toLowerCase(Locale.ROOT)
                .replace(".", "").replace("-", " ")
                .replaceAll("\\s+", " ");
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String safeId(String value) {
        String normalized = trimToNull(value);
        return normalized == null ? "UNKNOWN" : normalized;
    }

    private static String safeMessage(Exception ex) {
        String message = ex == null ? null : trimToNull(ex.getMessage());
        return message == null ? "No detail" : message;
    }

    private static <T> List<T> safeList(List<T> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private static void logInvalid(SkillRelationRequest request, String rule,
            String detail) {
        LOGGER.log(Level.WARNING,
                "Semantic skill validation fallback. cvApplyId={0}, "
                + "rule={1}, detail={2}",
                new Object[]{safeId(request == null
                    ? null : request.getCvApplyId()), rule, detail});
    }

    private static final class ValidatedRelation {

        private final SkillRelationLevel level;
        private final List<String> directRelatedSkills;
        private final List<String> contextEvidence;
        private final String reason;
        private final Double confidence;

        private ValidatedRelation(SkillRelationLevel level,
                List<String> directRelatedSkills,
                List<String> contextEvidence, String reason,
                Double confidence) {
            this.level = level;
            this.directRelatedSkills = safeList(directRelatedSkills);
            this.contextEvidence = safeList(contextEvidence);
            this.reason = reason;
            this.confidence = confidence;
        }

        private static ValidatedRelation none() {
            return new ValidatedRelation(SkillRelationLevel.NONE,
                    new ArrayList<>(), new ArrayList<>(), null, null);
        }
    }

    public static final class Evaluation {

        private final double score;
        private final List<String> matchedSkills;
        private final List<String> missingSkills;
        private final List<RelatedSkillMatch> relatedSkills;

        private Evaluation(double score, List<String> matchedSkills,
                List<String> missingSkills,
                List<RelatedSkillMatch> relatedSkills) {
            this.score = score;
            this.matchedSkills = new ArrayList<>(matchedSkills);
            this.missingSkills = new ArrayList<>(missingSkills);
            this.relatedSkills = new ArrayList<>(relatedSkills);
        }

        public double getScore() {
            return score;
        }

        public List<String> getMatchedSkills() {
            return new ArrayList<>(matchedSkills);
        }

        public List<String> getMissingSkills() {
            return new ArrayList<>(missingSkills);
        }

        public List<RelatedSkillMatch> getRelatedSkills() {
            return new ArrayList<>(relatedSkills);
        }
    }

    public enum DirectMatchType {
        EXACT,
        ALIAS,
        NONE
    }

    public static final class DirectMatch {

        private final DirectMatchType type;
        private final String evidence;

        private DirectMatch(DirectMatchType type, String evidence) {
            this.type = type == null ? DirectMatchType.NONE : type;
            this.evidence = evidence;
        }

        private static DirectMatch none() {
            return new DirectMatch(DirectMatchType.NONE, null);
        }

        public DirectMatchType getType() {
            return type;
        }

        public String getEvidence() {
            return evidence;
        }

        public boolean isMatched() {
            return type != DirectMatchType.NONE;
        }
    }
}
