package com.fitness.tracker.dto.response;

import com.fitness.tracker.entity.enums.CardioType;
import com.fitness.tracker.entity.enums.ClassStatus;

import java.time.LocalDateTime;

public record FitnessClassResponse(
        Long id,
        String title,
        String description,
        LocalDateTime startTime,
        Integer durationMinutes,
        Integer maxCapacity,
        Integer bookedCount,
        ClassStatus status,
        CardioType cardioType,
        Integer targetHeartRateZone) {
}
