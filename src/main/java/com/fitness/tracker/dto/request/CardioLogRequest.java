package com.fitness.tracker.dto.request;

import com.fitness.tracker.entity.enums.CardioType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * heartRateZone is optional: when omitted it is calculated from avgHeartRate and the user's max heart rate.
 * avgSpeedKmh is optional: when omitted it is calculated from distance and duration.
 */
public record CardioLogRequest(
        @NotNull CardioType type,
        @NotNull @Positive Integer durationMinutes,
        @Positive Double distanceKm,
        @Positive Double avgSpeedKmh,
        @Min(0) @Max(30) Double inclinePercent,
        @Min(30) @Max(230) Integer avgHeartRate,
        @Min(1) @Max(5) Integer heartRateZone) {
}
