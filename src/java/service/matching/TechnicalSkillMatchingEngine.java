package service.matching;

import enums.SkillRelationLevel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.RelatedSkillMatch;
import service.matching.semantic.SemanticSkillMatchingException;
import service.matching.semantic.SemanticSkillRelationClient;
import service.matching.semantic.SkillRelationRequest;
import service.matching.semantic.SkillRelationResponse;
import service.matching.semantic.SkillRelationResponseItem;

/** Shared Java rule engine for exact and semantic technical-skill scoring. */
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
    }

    private TechnicalSkillMatchingEngine() {
    }

    public static Evaluation evaluate(List<String> requiredSkills,
            List<String> candidateSkills, double maxScore,
            SemanticSkillRelationClient semanticClient) {
        Map<String, String> required = uniqueSkillMap(requiredSkills);
        Map<String, String> candidates = uniqueSkillMap(candidateSkills);
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<String> unresolved = new ArrayList<>();
        double ratioTotal = 0.0;

        for (Map.Entry<String, String> item : required.entrySet()) {
            if (candidates.containsKey(item.getKey())) {
                matched.add(item.getValue());
                ratioTotal += SkillRelationLevel.EXACT.getRatio();
            } else {
                missing.add(item.getValue());
                unresolved.add(item.getValue());
            }
        }

        if (required.isEmpty()) {
            return new Evaluation(maxScore, matched, missing,
                    new ArrayList<>());
        }
        if (unresolved.isEmpty() || candidates.isEmpty()) {
            return new Evaluation(ratioTotal / required.size() * maxScore,
                    matched, missing, new ArrayList<>());
        }
        if (semanticClient == null) {
            throw new SemanticSkillMatchingException(
                    "Semantic skill client is not configured.");
        }

        SkillRelationRequest request = new SkillRelationRequest(
                unresolved, new ArrayList<>(candidates.values()));
        LOGGER.log(Level.INFO,
                "Semantic technical matching started. requiredSkills={0}, candidateSkills={1}",
                new Object[]{request.getRequiredSkills(),
                    request.getCandidateSkills()});
        SkillRelationResponse response;
        try {
            response = semanticClient.findBestMatches(request);
        } catch (Exception ex) {
            throw new SemanticSkillMatchingException(
                    "Semantic skill relation request failed.", ex);
        }

        List<RelatedSkillMatch> related = new ArrayList<>();
        Map<String, ValidatedRelation> validated = validate(
                request, response);
        LOGGER.log(Level.INFO,
                "Semantic technical matching validated. requiredSkillCount={0}, validatedMatchCount={1}",
                new Object[]{request.getRequiredSkills().size(),
                    validated.size()});
        for (String requiredSkill : unresolved) {
            ValidatedRelation relation = validated.get(requiredSkill);
            ratioTotal += relation.level.getRatio();
            if (relation.level == SkillRelationLevel.EXACT) {
                matched.add(requiredSkill);
                missing.remove(requiredSkill);
            } else if (relation.level != SkillRelationLevel.NONE) {
                related.add(new RelatedSkillMatch(requiredSkill,
                        relation.candidateSkill, relation.level,
                        relation.reason));
            }
        }
        return new Evaluation(ratioTotal / required.size() * maxScore,
                matched, missing, related);
    }

    private static Map<String, ValidatedRelation> validate(
            SkillRelationRequest request, SkillRelationResponse response) {
        if (response == null || response.getSkillMatches() == null) {
            throw invalid("SKILL_MATCHES_NOT_NULL",
                    "skillMatches is null.");
        }

        Set<String> requiredSet = new HashSet<>(request.getRequiredSkills());
        Set<String> candidateSet = new HashSet<>(request.getCandidateSkills());
        Map<String, ValidatedRelation> validated = new LinkedHashMap<>();
        for (SkillRelationResponseItem item : response.getSkillMatches()) {
            if (item == null) {
                throw invalid("SKILL_MATCH_ITEM_NOT_NULL",
                        "skillMatches contains null item.");
            }
            String requiredSkill = trimToNull(item.getRequiredSkill());
            if (requiredSkill == null || !requiredSet.contains(requiredSkill)) {
                throw invalid("REQUIRED_SKILL_IN_REQUEST",
                        "Gemini returned a required skill outside the request.");
            }
            if (validated.containsKey(requiredSkill)) {
                throw invalid("REQUIRED_SKILL_UNIQUE",
                        "Gemini returned a required skill more than once.");
            }

            SkillRelationLevel level;
            try {
                level = SkillRelationLevel.valueOf(
                        trimToNull(item.getRelationLevel()));
            } catch (RuntimeException ex) {
                throw invalid("RELATION_LEVEL_ENUM",
                        "Gemini returned an invalid relation level.");
            }

            String candidateSkill = trimToNull(item.getBestCandidateSkill());
            if (candidateSkill != null && !candidateSet.contains(candidateSkill)) {
                throw invalid("CANDIDATE_SKILL_IN_REQUEST",
                        "Gemini invented a candidate skill.");
            }
            if (level != SkillRelationLevel.NONE && candidateSkill == null) {
                throw invalid("NON_NONE_REQUIRES_CANDIDATE",
                        "A non-NONE relation requires a candidate skill.");
            }
            validated.put(requiredSkill, new ValidatedRelation(
                    candidateSkill, level, trimToNull(item.getReason())));
        }

        if (validated.size() != requiredSet.size()
                || !validated.keySet().containsAll(requiredSet)) {
            throw invalid("ALL_REQUIRED_SKILLS_RETURNED",
                    "Gemini omitted one or more required skills.");
        }
        return validated;
    }

    public static String canonicalSkillName(String skillName) {
        String normalized = normalizeSkillName(skillName);
        String alias = SKILL_ALIASES.get(normalized);
        return alias == null ? normalized : alias;
    }

    private static Map<String, String> uniqueSkillMap(List<String> skills) {
        Map<String, String> values = new LinkedHashMap<>();
        if (skills == null) {
            return values;
        }
        for (String skill : skills) {
            String normalized = canonicalSkillName(skill);
            if (!normalized.isEmpty()) {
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

    private static SemanticSkillMatchingException invalid(String rule,
            String detail) {
        String message = "Invalid Gemini semantic skill response. rule="
                + rule + ", detail=" + detail;
        LOGGER.log(Level.WARNING,
                "Semantic skill validation failed. rule={0}, detail={1}",
                new Object[]{rule, detail});
        return new SemanticSkillMatchingException(message);
    }

    private static final class ValidatedRelation {

        private final String candidateSkill;
        private final SkillRelationLevel level;
        private final String reason;

        private ValidatedRelation(String candidateSkill,
                SkillRelationLevel level, String reason) {
            this.candidateSkill = candidateSkill;
            this.level = level;
            this.reason = reason;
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
}
