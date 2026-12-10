package com.fitness.tracker.dto.response;

import com.fitness.tracker.entity.enums.CardioType;

public record CardioLogResponse(
        Long id,
        CardioType type,
        Integer durationMinutes,
        Double distanceKm,
        Double avgSpeedKmh,
        Double inclinePercent,
        Integer avgHeartRate,
        Integer heartRateZone,
        Double paceMinPerKm) {
}
