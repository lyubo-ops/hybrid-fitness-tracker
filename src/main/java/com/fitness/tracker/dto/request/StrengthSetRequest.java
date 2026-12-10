package com.fitness.tracker.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StrengthSetRequest(
        @NotNull Long exerciseId,
        @NotNull @Positive Integer setNumber,
        @NotNull @Positive Integer reps,
        @NotNull @Positive Double weightKg,
        @Min(1) @Max(10) Integer rpe) {
}
