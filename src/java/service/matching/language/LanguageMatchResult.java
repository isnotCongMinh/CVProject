package service.matching.language;

import java.util.ArrayList;
import java.util.List;
import model.LanguageData;

/** Immutable evidence/result snapshot consumed by score and explanations. */
public final class LanguageMatchResult {

    private final double rawRatio;
    private final List<String> matchedRequirements;
    private final List<String> missingRequirements;
    private final List<LanguageData> matchedEvidence;
    private final boolean active;

    LanguageMatchResult(double rawRatio, List<String> matchedRequirements,
            List<String> missingRequirements,
            List<LanguageData> matchedEvidence, boolean active) {
        this.rawRatio = clamp(rawRatio);
        this.matchedRequirements = copy(matchedRequirements);
        this.missingRequirements = copy(missingRequirements);
        this.matchedEvidence = matchedEvidence == null
                ? new ArrayList<>() : new ArrayList<>(matchedEvidence);
        this.active = active;
    }

    public static LanguageMatchResult inactive() {
        return new LanguageMatchResult(0.0, List.of(), List.of(),
                List.of(), false);
    }

    public double getRawRatio() { return rawRatio; }
    public List<String> getMatchedRequirements() {
        return copy(matchedRequirements);
    }
    public List<String> getMissingRequirements() {
        return copy(missingRequirements);
    }
    public List<LanguageData> getMatchedEvidence() {
        return new ArrayList<>(matchedEvidence);
    }
    public boolean isActive() { return active; }
    public boolean hasLanguageEvidence() {
        return !matchedEvidence.isEmpty();
    }
    public boolean isFullyMatched() {
        return active && missingRequirements.isEmpty();
    }

    private static List<String> copy(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private static double clamp(double value) {
        return Double.isFinite(value)
                ? Math.max(0.0, Math.min(1.0, value)) : 0.0;
    }
}
