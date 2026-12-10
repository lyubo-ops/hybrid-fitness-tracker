package com.fitness.tracker.dto.response;

import java.time.LocalDate;

public record AnalyticsSummaryResponse(
        Long userId,
        LocalDate from,
        LocalDate to,
        long totalWorkouts,
        double totalStrengthVolumeKg,
        long totalCardioMinutes,
        long zone2Minutes) {
}
