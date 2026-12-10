package com.fitness.tracker.controller;

import com.fitness.tracker.dto.request.FoodLogEntryRequest;
import com.fitness.tracker.dto.response.DailyNutritionResponse;
import com.fitness.tracker.dto.response.FoodLogEntryResponse;
import com.fitness.tracker.service.NutritionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
@Tag(name = "Nutrition", description = "Food diary and daily macro tracking")
public class NutritionController {

    private final NutritionService nutritionService;

    @PostMapping("/entries")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Log grams eaten of a catalog food (macros are calculated)")
    public FoodLogEntryResponse logFood(@Valid @RequestBody FoodLogEntryRequest request) {
        return nutritionService.logFood(request);
    }

    @DeleteMapping("/entries/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a food diary entry")
    public void deleteEntry(@PathVariable Long entryId) {
        nutritionService.deleteEntry(entryId);
    }

    @GetMapping("/daily")
    @Operation(summary = "Daily calories/protein/carbs/fat totals and entries (date defaults to today)")
    public DailyNutritionResponse getDailySummary(
            @RequestParam Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return nutritionService.getDailySummary(userId, date);
    }
}
