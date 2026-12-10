package com.fitness.tracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MuscleGroupRequest(
        @NotBlank @Size(max = 50) String name) {
}
