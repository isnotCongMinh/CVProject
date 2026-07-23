package model;

import enums.MatchingCriterion;

/** Complete scoring/display snapshot for one criterion. */
public final class CriterionScore {

    private final MatchingCriterion criterion;
    private final double rawMatchRatio;
    private final double adjustedMatchRatio;
    private final double effectiveWeight;
    private final double componentScore;
    private final boolean active;
    private final boolean important;

    public CriterionScore(MatchingCriterion criterion, double rawMatchRatio,
            double adjustedMatchRatio, double effectiveWeight,
            double componentScore, boolean active, boolean important) {
        this.criterion = criterion;
        this.rawMatchRatio = clamp(rawMatchRatio);
        this.adjustedMatchRatio = active ? clamp(adjustedMatchRatio) : 0.0;
        this.effectiveWeight = active ? Math.max(0.0, effectiveWeight) : 0.0;
        this.componentScore = active ? Math.max(0.0, componentScore) : 0.0;
        this.active = active;
        this.important = active && important;
    }

    public static CriterionScore restore(MatchingCriterion criterion,
            Double componentScore, Double effectiveWeight,
            boolean important) {
        double weight = effectiveWeight == null
                ? criterion.getBaseWeight() : Math.max(0.0, effectiveWeight);
        boolean active = weight > 0.0;
        double score = componentScore == null ? 0.0
                : Math.max(0.0, componentScore);
        double adjusted = active ? clamp(score / weight) : 0.0;
        double floor = criterion.getNonImportantAdjustedFloor();
        double raw = criterion.usesRawRatioAsAdjusted() || important
                ? adjusted : clamp((adjusted - floor) / (1.0 - floor));
        return new CriterionScore(criterion, raw, adjusted, weight, score,
                active, important);
    }

    public MatchingCriterion getCriterion() {
        return criterion;
    }

    public double getRawMatchRatio() {
        return rawMatchRatio;
    }

    public double getAdjustedMatchRatio() {
        return adjustedMatchRatio;
    }

    public double getEffectiveWeight() {
        return effectiveWeight;
    }

    public double getComponentScore() {
        return componentScore;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isImportant() {
        return important;
    }

    private static double clamp(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }
}
