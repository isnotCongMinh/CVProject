package service.matching.language;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.LanguageData;

/**
 * Applies the existing required-item ratio after framework/alias
 * normalization. Scores are compared only inside the same certificate type.
 */
public final class LanguageScoringService {

    private final LanguageEvidenceNormalizer normalizer;

    public LanguageScoringService() {
        this(new LanguageEvidenceNormalizer());
    }

    public LanguageScoringService(LanguageEvidenceNormalizer normalizer) {
        this.normalizer = normalizer == null
                ? new LanguageEvidenceNormalizer() : normalizer;
    }

    public LanguageMatchResult evaluate(List<String> requirements,
            List<LanguageData> candidateEvidence, boolean active) {
        if (!active) {
            return LanguageMatchResult.inactive();
        }
        Map<String, Requirement> uniqueRequirements = new LinkedHashMap<>();
        for (String display : safe(requirements)) {
            Requirement requirement = parseRequirement(display);
            if (requirement != null) {
                uniqueRequirements.putIfAbsent(requirement.key(), requirement);
            }
        }
        if (uniqueRequirements.isEmpty()) {
            return new LanguageMatchResult(1.0, List.of(), List.of(),
                    List.of(), true);
        }

        List<LanguageData> normalizedEvidence = normalizer.normalize(
                candidateEvidence, List.of());
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<LanguageData> evidence = new ArrayList<>();
        for (Requirement requirement : uniqueRequirements.values()) {
            LanguageData candidate = findMatch(requirement,
                    normalizedEvidence);
            if (candidate == null) {
                missing.add(requirement.display());
            } else {
                matched.add(requirement.display());
                addUniqueEvidence(evidence, candidate);
            }
        }
        double ratio = (double) matched.size() / uniqueRequirements.size();
        return new LanguageMatchResult(ratio, matched, missing,
                evidence, true);
    }

    private Requirement parseRequirement(String display) {
        if (display == null || display.isBlank()) {
            return null;
        }
        List<LanguageData> parsed = normalizer.normalizeText(
                display, "Job Requirement");
        if (parsed.isEmpty()) {
            return new Requirement(display.trim(), display.trim(), null,
                    null, null);
        }
        LanguageData value = parsed.get(0);
        return new Requirement(display.trim(), value.getLanguage(),
                value.getCertificateType(), value.getLevel(),
                value.getNumericScore());
    }

    private LanguageData findMatch(Requirement required,
            List<LanguageData> candidates) {
        for (LanguageData candidate : candidates) {
            if (matches(required, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean matches(Requirement required, LanguageData candidate) {
        if (candidate == null) {
            return false;
        }
        if (!blank(required.certificateType())) {
            if (!same(required.certificateType(),
                    candidate.getCertificateType())) {
                return false;
            }
        } else if (!same(required.language(), candidate.getLanguage())) {
            return false;
        }

        if (required.numericScore() != null) {
            return candidate.getNumericScore() != null
                    && candidate.getNumericScore() + 0.0001
                    >= required.numericScore();
        }
        if (!blank(required.level())) {
            if ("JLPT".equalsIgnoreCase(required.certificateType())) {
                return jlptRank(candidate.getLevel())
                        >= jlptRank(required.level());
            }
            return same(required.level(), candidate.getLevel());
        }
        return true;
    }

    private void addUniqueEvidence(List<LanguageData> values,
            LanguageData candidate) {
        String key = normalized(candidate.getLanguage()) + "|"
                + normalized(candidate.getCertificateType()) + "|"
                + normalized(candidate.getLevel()) + "|"
                + candidate.getNumericScore();
        for (LanguageData current : values) {
            String currentKey = normalized(current.getLanguage()) + "|"
                    + normalized(current.getCertificateType()) + "|"
                    + normalized(current.getLevel()) + "|"
                    + current.getNumericScore();
            if (currentKey.equals(key)) {
                return;
            }
        }
        values.add(candidate);
    }

    private int jlptRank(String level) {
        String value = normalized(level);
        if (!value.matches("n[1-5]")) {
            return -1;
        }
        return 6 - Integer.parseInt(value.substring(1));
    }

    private boolean same(String left, String right) {
        return !blank(left) && normalized(left).equals(normalized(right));
    }

    private String normalized(String value) {
        return value == null ? ""
                : value.toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9.]+", "").trim();
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private <T> List<T> safe(List<T> values) {
        return values == null ? List.of() : values;
    }

    private record Requirement(String display, String language,
            String certificateType, String level, Double numericScore) {
        private String key() {
            return (language == null ? "" : language.toLowerCase(Locale.ROOT))
                    + "|"
                    + (certificateType == null ? ""
                            : certificateType.toLowerCase(Locale.ROOT))
                    + "|"
                    + (level == null ? "" : level.toLowerCase(Locale.ROOT))
                    + "|" + numericScore;
        }
    }
}
