package com.fitness.tracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StrengthSetResponse(
        Long id,
        Long exerciseId,
        String exerciseName,
        Integer setNumber,
        Integer reps,
        Double weightKg,
        Integer rpe,
        double volumeKg,
        double estimatedOneRepMax,
        @JsonProperty("isPersonalRecord") boolean personalRecord) {
}
