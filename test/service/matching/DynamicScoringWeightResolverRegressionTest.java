package service.matching;

import enums.MatchingCriterion;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.Map;
import model.CriterionScore;
import model.CriterionWeight;

/** Regression coverage for the agreed dynamic AI matching base weights. */
public final class DynamicScoringWeightResolverRegressionTest {

    private static final double EPSILON = 0.000001;

    private DynamicScoringWeightResolverRegressionTest() {
    }

    public static void main(String[] args) throws Exception {
        EnumMap<MatchingCriterion, Boolean> active
                = allCriteria(true);
        EnumMap<MatchingCriterion, Boolean> important
                = allCriteria(true);

        Map<MatchingCriterion, CriterionWeight> weights
                = DynamicScoringWeightResolver.resolve(active, important);

        assertWeight(weights, MatchingCriterion.TECHNICAL, 35.0, 1.50, 35.0);
        assertWeight(weights, MatchingCriterion.EXPERIENCE, 20.0, 1.50, 20.0);
        assertWeight(weights, MatchingCriterion.PROJECT, 20.0, 1.50, 20.0);
        assertWeight(weights, MatchingCriterion.EDUCATION, 10.0, 1.50, 10.0);
        assertWeight(weights, MatchingCriterion.LANGUAGE, 15.0, 1.50, 15.0);

        double technicalScore = componentScore(weights,
                MatchingCriterion.TECHNICAL, 0.25);
        double experienceScore = componentScore(weights,
                MatchingCriterion.EXPERIENCE, 0.0);
        double projectScore = componentScore(weights,
                MatchingCriterion.PROJECT, 0.65);
        double educationScore = componentScore(weights,
                MatchingCriterion.EDUCATION, 1.0);
        double languageScore = componentScore(weights,
                MatchingCriterion.LANGUAGE, 1.0);

        assertClose("technical component", 8.75, technicalScore);
        assertClose("experience component", 0.0, experienceScore);
        assertClose("project component", 13.0, projectScore);
        assertClose("education component", 10.0, educationScore);
        assertClose("language component", 15.0, languageScore);
        assertClose("total", 46.75, technicalScore + experienceScore
                + projectScore + educationScore + languageScore);

        System.out.println("DynamicScoringWeightResolverRegressionTest PASSED");
    }

    private static EnumMap<MatchingCriterion, Boolean> allCriteria(
            boolean value) {
        EnumMap<MatchingCriterion, Boolean> values
                = new EnumMap<>(MatchingCriterion.class);
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            values.put(criterion, value);
        }
        return values;
    }

    private static void assertWeight(
            Map<MatchingCriterion, CriterionWeight> weights,
            MatchingCriterion criterion, double baseWeight,
            double multiplier, double effectiveWeight) {
        CriterionWeight weight = weights.get(criterion);
        if (weight == null || !weight.isActive() || !weight.isImportant()) {
            throw new AssertionError(criterion
                    + " must be active and important");
        }
        assertClose(criterion + " baseWeight", baseWeight,
                weight.getBaseWeight());
        assertClose(criterion + " multiplier", multiplier,
                weight.getImportanceMultiplier());
        assertClose(criterion + " effectiveWeight", effectiveWeight,
                weight.getEffectiveWeight());
    }

    private static double componentScore(
            Map<MatchingCriterion, CriterionWeight> weights,
            MatchingCriterion criterion, double rawMatchRatio)
            throws Exception {
        Method builder = CvMatchingService.class.getDeclaredMethod(
                "buildCriterionScore", MatchingCriterion.class,
                double.class, CriterionWeight.class);
        builder.setAccessible(true);
        CriterionScore score = (CriterionScore) builder.invoke(null,
                criterion, rawMatchRatio, weights.get(criterion));
        assertClose(criterion + " rawMatchRatio", rawMatchRatio,
                score.getRawMatchRatio());
        assertClose(criterion + " adjustedMatchRatio", rawMatchRatio,
                score.getAdjustedMatchRatio());
        assertClose(criterion + " effectiveWeight",
                weights.get(criterion).getEffectiveWeight(),
                score.getEffectiveWeight());
        return score.getComponentScore();
    }

    private static void assertClose(String label, double expected,
            double actual) {
        if (Math.abs(expected - actual) > EPSILON) {
            throw new AssertionError(label + ": expected=" + expected
                    + ", actual=" + actual);
        }
    }
}
