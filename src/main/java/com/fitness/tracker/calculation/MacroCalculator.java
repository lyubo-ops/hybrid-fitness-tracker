package com.fitness.tracker.calculation;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Scales nutrition values stored per 100 g to an actual portion size.
 */
public final class MacroCalculator {

    private static final BigDecimal REFERENCE_GRAMS = BigDecimal.valueOf(100);

    private MacroCalculator() {
    }

    public static double forPortion(double valuePer100g, double portionGrams) {
        return BigDecimal.valueOf(valuePer100g)
                .multiply(BigDecimal.valueOf(portionGrams))
                .divide(REFERENCE_GRAMS, 2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}