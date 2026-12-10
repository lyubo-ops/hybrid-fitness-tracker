package com.fitness.tracker.calculation;

/**
 * Pure strength-training formulas (volume, estimated one-rep max, personal record detection).
 */
public final class StrengthCalculator {

    private static final double EPLEY_REPS_DIVISOR = 30.0;

    private StrengthCalculator() {
    }

    public static double volume(int reps, double weightKg) {
        return Rounding.toTwoDecimals(reps * weightKg);
    }

    /**
     * Epley formula: 1RM = weight * (1 + reps / 30).
     */
    public static double estimateOneRepMax(double weightKg, int reps) {
        return Rounding.toTwoDecimals(weightKg * (1 + reps / EPLEY_REPS_DIVISOR));
    }

    /**
     * A set is a personal record when there is no history yet, or when it beats
     * either the previous heaviest weight or the previous best estimated 1RM.
     */
    public static boolean isPersonalRecord(Double previousMaxWeightKg,
                                           Double previousBestOneRepMax,
                                           double weightKg,
                                           double oneRepMax) {
        if (previousMaxWeightKg == null || previousBestOneRepMax == null) {
            return true;
        }
        return weightKg > previousMaxWeightKg
                || oneRepMax > Rounding.toTwoDecimals(previousBestOneRepMax);
    }
}
