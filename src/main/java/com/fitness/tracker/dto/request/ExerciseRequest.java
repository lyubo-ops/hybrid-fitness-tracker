package com.fitness.tracker.dto.request;

import com.fitness.tracker.entity.enums.Equipment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ExerciseRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 1000) String description,
        @NotNull Equipment equipment,
        Set<Long> muscleGroupIds) {
}
