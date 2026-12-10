package com.fitness.tracker.dto.request;

import com.fitness.tracker.entity.enums.CardioType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateFitnessClassRequest(
        @NotBlank @Size(max = 150) String title,
        @Size(max = 1000) String description,
        @NotNull @Future LocalDateTime startTime,
        @NotNull @Positive Integer durationMinutes,
        @NotNull @Positive Integer maxCapacity,
        @NotNull CardioType cardioType,
        @NotNull @Min(1) @Max(5) Integer targetHeartRateZone) {
}
