package com.fitness.tracker.dto.response;

import com.fitness.tracker.entity.enums.MealType;

import java.time.LocalDate;

public record FoodLogEntryResponse(
        Long id,
        Long foodId,
        String foodName,
        LocalDate date,
        MealType mealType,
        Double grams,
        double calories,
        double proteinG,
        double carbsG,
        double fatG) {
}
