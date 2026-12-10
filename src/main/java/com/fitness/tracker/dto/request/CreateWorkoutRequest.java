package com.fitness.tracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateWorkoutRequest(
        @NotNull Long userId,
        @NotNull @PastOrPresent LocalDate date,
        @NotBlank @Size(max = 150) String title,
        @Size(max = 1000) String notes,
        @Positive Integer totalDurationMinutes) {
}
