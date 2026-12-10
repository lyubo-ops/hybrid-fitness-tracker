package com.fitness.tracker.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record AssignMuscleGroupsRequest(
        @NotEmpty Set<Long> muscleGroupIds) {
}
