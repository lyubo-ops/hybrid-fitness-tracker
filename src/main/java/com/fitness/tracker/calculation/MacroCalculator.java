package com.fitness.tracker.calculation;

/**
 * Scales nutrition values stored per 100 g to an actual portion size.
 */
public final class MacroCalculator {

    private static final double REFERENCE_GRAMS = 100.0;

    private MacroCalculator() {
    }

    public static double forPortion(double valuePer100g, double portionGrams) {
        return Rounding.toTwoDecimals(valuePer100g * portionGrams / REFERENCE_GRAMS);
    }
}
