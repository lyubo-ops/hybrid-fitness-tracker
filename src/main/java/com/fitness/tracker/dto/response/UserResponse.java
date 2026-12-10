package com.fitness.tracker.dto.response;

public record UserResponse(
        Long id,
        String username,
        String email,
        Double bodyWeightKg,
        Integer maxHeartRate) {
}
