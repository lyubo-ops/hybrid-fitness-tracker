package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.response.FoodResponse;
import com.fitness.tracker.entity.Food;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = CentralMapperConfig.class)
public interface FoodMapper {

    FoodResponse toResponse(Food food);

    List<FoodResponse> toResponses(List<Food> foods);
}
