package model;

import enums.MatchingCriterion;

/** Immutable dynamic-weight resolution for one matching criterion. */
public final class CriterionWeight {

    private final MatchingCriterion criterion;
    private final double baseWeight;
    private final double importanceMultiplier;
    private final boolean active;
    private final boolean important;
    private final double effectiveWeight;

    public CriterionWeight(MatchingCriterion criterion, double baseWeight,
            double importanceMultiplier, boolean active, boolean important,
            double effectiveWeight) {
        this.criterion = criterion;
        this.baseWeight = baseWeight;
        this.importanceMultiplier = importanceMultiplier;
        this.active = active;
        this.important = active && important;
        this.effectiveWeight = active ? effectiveWeight : 0.0;
    }

    public MatchingCriterion getCriterion() {
        return criterion;
    }

    public double getBaseWeight() {
        return baseWeight;
    }

    public double getImportanceMultiplier() {
        return importanceMultiplier;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isImportant() {
        return important;
    }

    public double getEffectiveWeight() {
        return effectiveWeight;
    }
}
