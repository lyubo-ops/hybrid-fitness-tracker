package com.fitness.tracker.dto.response;

import java.time.LocalDate;
import java.util.List;

public record DailyNutritionResponse(
        Long userId,
        LocalDate date,
        MacroTotalsResponse totals,
        List<FoodLogEntryResponse> entries) {
}
