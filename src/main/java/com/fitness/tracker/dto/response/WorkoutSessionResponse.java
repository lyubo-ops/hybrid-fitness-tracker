package com.fitness.tracker.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record WorkoutSessionResponse(
        Long id,
        Long userId,
        LocalDate date,
        String title,
        String notes,
        Integer totalDurationMinutes,
        double totalVolumeKg,
        Map<String, Double> volumeByExercise,
        List<StrengthSetResponse> strengthSets,
        List<CardioLogResponse> cardioLogs) {
}
