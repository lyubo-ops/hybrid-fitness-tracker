package com.fitness.tracker.controller;

import com.fitness.tracker.dto.response.FoodResponse;
import com.fitness.tracker.entity.enums.FoodCategory;
import com.fitness.tracker.service.FoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@RequiredArgsConstructor
@Tag(name = "Foods", description = "Catalog of common fitness foods (values per 100 g)")
public class FoodController {

    private final FoodService foodService;

    @GetMapping
    @Operation(summary = "List foods, optionally by category")
    public List<FoodResponse> getFoods(@RequestParam(required = false) FoodCategory category) {
        return foodService.getFoods(category);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a food")
    public FoodResponse getFood(@PathVariable Long id) {
        return foodService.getFood(id);
    }
}
