package com.fitness.tracker.mapper;

import com.fitness.tracker.calculation.Rounding;
import com.fitness.tracker.dto.request.FoodLogEntryRequest;
import com.fitness.tracker.dto.response.FoodLogEntryResponse;
import com.fitness.tracker.dto.response.MacroTotalsResponse;
import com.fitness.tracker.entity.FoodLogEntry;
import com.fitness.tracker.repository.projection.MacroTotals;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = CentralMapperConfig.class)
public interface NutritionMapper {

    @Mapping(target = "foodId", source = "food.id")
    @Mapping(target = "foodName", source = "food.name")
    FoodLogEntryResponse toEntryResponse(FoodLogEntry entry);

    List<FoodLogEntryResponse> toEntryResponses(List<FoodLogEntry> entries);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "food", ignore = true)
    @Mapping(target = "date", ignore = true)
    FoodLogEntry toEntity(FoodLogEntryRequest request);

    default MacroTotalsResponse toTotalsResponse(MacroTotals totals) {
        return new MacroTotalsResponse(
                roundOrZero(totals.calories()),
                roundOrZero(totals.proteinG()),
                roundOrZero(totals.carbsG()),
                roundOrZero(totals.fatG()));
    }

    private static double roundOrZero(Double value) {
        return value == null ? 0.0 : Rounding.toTwoDecimals(value);
    }
}
