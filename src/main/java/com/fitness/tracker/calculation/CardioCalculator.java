package com.fitness.tracker.calculation;

/**
 * Pure cardio formulas (pace, average speed, heart-rate zones).
 */
public final class CardioCalculator {

    private static final double MINUTES_PER_HOUR = 60.0;

    private CardioCalculator() {
    }

    public static Double paceMinPerKm(Integer durationMinutes, Double distanceKm) {
        if (durationMinutes == null || distanceKm == null || distanceKm <= 0) {
            return null;
        }
        return Rounding.toTwoDecimals(durationMinutes / distanceKm);
    }

    public static Double averageSpeedKmh(Integer durationMinutes, Double distanceKm) {
        if (durationMinutes == null || durationMinutes <= 0 || distanceKm == null || distanceKm <= 0) {
            return null;
        }
        return Rounding.toTwoDecimals(distanceKm / (durationMinutes / MINUTES_PER_HOUR));
    }

    /**
     * Maps average heart rate as a percentage of max heart rate to a training zone:
     * &lt;60% -> 1, 60-69% -> 2, 70-79% -> 3, 80-89% -> 4, &gt;=90% -> 5.
     */
    public static int heartRateZone(int averageHeartRate, int maxHeartRate) {
        if (maxHeartRate <= 0) {
            throw new IllegalArgumentException("Max heart rate must be positive");
        }
        double percentOfMax = averageHeartRate * 100.0 / maxHeartRate;
        if (percentOfMax < 60) {
            return 1;
        }
        if (percentOfMax < 70) {
            return 2;
        }
        if (percentOfMax < 80) {
            return 3;
        }
        if (percentOfMax < 90) {
            return 4;
        }
        return 5;
    }
}
