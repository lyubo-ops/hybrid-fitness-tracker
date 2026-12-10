package com.fitness.tracker.dto.request;

import com.fitness.tracker.entity.enums.MealType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * date is optional and defaults to today.
 */
public record FoodLogEntryRequest(
        @NotNull Long userId,
        @NotNull Long foodId,
        @NotNull @Positive @Max(5000) Double grams,
        @NotNull MealType mealType,
        @PastOrPresent LocalDate date) {
}
