package com.fitness.tracker.dto.response;

import com.fitness.tracker.entity.enums.FoodCategory;

public record FoodResponse(
        Long id,
        String name,
        FoodCategory category,
        Double caloriesPer100g,
        Double proteinPer100g,
        Double carbsPer100g,
        Double fatPer100g) {
}
