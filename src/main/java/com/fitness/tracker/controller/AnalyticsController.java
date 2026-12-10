package com.fitness.tracker.controller;

import com.fitness.tracker.dto.response.AnalyticsSummaryResponse;
import com.fitness.tracker.dto.response.ExerciseProgressResponse;
import com.fitness.tracker.dto.response.MuscleGroupDistributionResponse;
import com.fitness.tracker.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Training statistics and progress")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    @Operation(summary = "Workouts, strength volume, cardio minutes and Zone 2 minutes for a period")
    public AnalyticsSummaryResponse getSummary(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return analyticsService.getSummary(userId, from, to);
    }

    @GetMapping("/muscle-groups")
    @Operation(summary = "Number of strength sets per muscle group for a period")
    public List<MuscleGroupDistributionResponse> getMuscleGroupDistribution(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return analyticsService.getMuscleGroupDistribution(userId, from, to);
    }

    @GetMapping("/exercise-progress")
    @Operation(summary = "Max weight and volume per day for one exercise, in chronological order")
    public List<ExerciseProgressResponse> getExerciseProgress(@RequestParam Long userId,
                                                              @RequestParam Long exerciseId) {
        return analyticsService.getExerciseProgress(userId, exerciseId);
    }
}
