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
}
