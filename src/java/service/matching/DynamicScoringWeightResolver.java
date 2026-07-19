package service.matching;

import enums.MatchingCriterion;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.CriterionWeight;

/** Normalizes active criterion weights without calling AI or persistence. */
public final class DynamicScoringWeightResolver {

    private static final Logger LOGGER = Logger.getLogger(
            DynamicScoringWeightResolver.class.getName());

    public static final BigDecimal IMPORTANT_MULTIPLIER
            = new BigDecimal("1.50");
    public static final BigDecimal PRIORITY_MULTIPLIER
            = new BigDecimal("0.75");
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final int INTERNAL_SCALE = 8;

    private DynamicScoringWeightResolver() {
    }

    public static Map<MatchingCriterion, CriterionWeight> resolve(
            Map<MatchingCriterion, Boolean> activeCriteria,
            Map<MatchingCriterion, Boolean> importantCriteria) {
        EnumMap<MatchingCriterion, BigDecimal> rawWeights
                = new EnumMap<>(MatchingCriterion.class);
        BigDecimal totalRawWeight = BigDecimal.ZERO;
        MatchingCriterion lastActive = null;

        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            boolean active = Boolean.TRUE.equals(
                    activeCriteria.get(criterion));
            boolean important = active && Boolean.TRUE.equals(
                    importantCriteria.get(criterion));
            BigDecimal multiplier = important
                    ? IMPORTANT_MULTIPLIER : PRIORITY_MULTIPLIER;
            BigDecimal rawWeight = active
                    ? BigDecimal.valueOf(criterion.getBaseWeight())
                            .multiply(multiplier)
                    : BigDecimal.ZERO;
            rawWeights.put(criterion, rawWeight);
            totalRawWeight = totalRawWeight.add(rawWeight);
            if (active) {
                lastActive = criterion;
            }
        }

        if (lastActive == null || totalRawWeight.signum() == 0) {
            throw new IllegalArgumentException(
                    JobMatchingCriteria.NO_ACTIVE_CRITERIA_MESSAGE);
        }

        EnumMap<MatchingCriterion, BigDecimal> effectiveWeights
                = new EnumMap<>(MatchingCriterion.class);
        BigDecimal assigned = BigDecimal.ZERO;
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            BigDecimal rawWeight = rawWeights.get(criterion);
            BigDecimal effective;
            if (rawWeight.signum() == 0) {
                effective = BigDecimal.ZERO;
            } else if (criterion == lastActive) {
                effective = HUNDRED.subtract(assigned);
            } else {
                effective = rawWeight.multiply(HUNDRED)
                        .divide(totalRawWeight, INTERNAL_SCALE,
                                RoundingMode.HALF_UP);
                assigned = assigned.add(effective);
            }
            effectiveWeights.put(criterion, effective);
        }

        EnumMap<MatchingCriterion, CriterionWeight> result
                = new EnumMap<>(MatchingCriterion.class);
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            boolean active = rawWeights.get(criterion).signum() > 0;
            boolean important = active && Boolean.TRUE.equals(
                    importantCriteria.get(criterion));
            BigDecimal multiplierValue = active
                    ? (important ? IMPORTANT_MULTIPLIER : PRIORITY_MULTIPLIER)
                    : BigDecimal.ZERO;
            double multiplier = multiplierValue.doubleValue();
            BigDecimal rawWeight = rawWeights.get(criterion);
            BigDecimal effectiveWeight = effectiveWeights.get(criterion);
            LOGGER.log(Level.INFO,
                    "DynamicScoringWeightResolver criterion={0}, "
                    + "baseWeight={1}, important={2}, active={3}, "
                    + "multiplier={4}, rawWeight={5}, effectiveWeight={6}",
                    new Object[]{criterion,
                        BigDecimal.valueOf(criterion.getBaseWeight())
                                .toPlainString(),
                        important, active, multiplierValue.toPlainString(),
                        rawWeight.toPlainString(),
                        effectiveWeight.toPlainString()});
            result.put(criterion, new CriterionWeight(criterion,
                    criterion.getBaseWeight(), multiplier, active, important,
                    effectiveWeight.doubleValue()));
        }
        return result;
    }
}
