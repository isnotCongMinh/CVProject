package enums;

/**
 * Semantic relation levels accepted from the AI relation evaluator.
 * Scoring ratios remain owned by Java and are never read from AI output.
 */
public enum SkillRelationLevel {
    EQUIVALENT(1.00),
    /** Retained so historical related_skills JSON remains readable. */
    EXACT(1.00),
    STRONG(0.75),
    MODERATE(0.50),
    WEAK(0.25),
    NONE(0.00);

    private final double ratio;

    SkillRelationLevel(double ratio) {
        this.ratio = ratio;
    }

    public double getRatio() {
        return ratio;
    }
}
