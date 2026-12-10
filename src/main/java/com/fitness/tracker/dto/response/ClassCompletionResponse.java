package com.fitness.tracker.dto.response;

import java.util.List;

public record ClassCompletionResponse(
        FitnessClassResponse fitnessClass,
        int attendeesCount,
        List<Long> createdWorkoutSessionIds) {
}
