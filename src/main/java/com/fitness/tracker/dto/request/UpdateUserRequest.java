package com.fitness.tracker.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

/**
 * Partial update: fields left null are not changed.
 */
public record UpdateUserRequest(
        @Positive Double bodyWeightKg,
        @Min(100) @Max(230) Integer maxHeartRate) {
}
