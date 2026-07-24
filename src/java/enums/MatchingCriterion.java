package enums;

/** Criteria that participate in the shared recruiter/candidate score. */
public enum MatchingCriterion {
    TECHNICAL(35.0, true),
    EXPERIENCE(20.0, false),
    PROJECT(20.0, false),
    EDUCATION(10.0, false),
    LANGUAGE(15.0, false);

    private final double baseWeight;
    private final boolean technical;

    MatchingCriterion(double baseWeight, boolean technical) {
        this.baseWeight = baseWeight;
        this.technical = technical;
    }

    public double getBaseWeight() {
        return baseWeight;
    }

    public boolean isTechnical() {
        return technical;
    }

    /**
     * Criteria whose adjusted ratio is always the evidence-backed raw ratio.
     * Importance for these criteria changes only their dynamic weight.
     */
    public boolean usesRawRatioAsAdjusted() {
        return this == TECHNICAL || this == PROJECT || this == LANGUAGE;
    }

    /**
     * Evidence floor for an active criterion that is not marked Important.
     * Criteria using the raw ratio directly never consume this value.
     */
    public double getNonImportantAdjustedFloor() {
        return this == EXPERIENCE || this == EDUCATION ? 0.25 : 0.50;
    }
}
