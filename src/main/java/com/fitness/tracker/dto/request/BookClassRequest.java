package com.fitness.tracker.dto.request;

import jakarta.validation.constraints.NotNull;

public record BookClassRequest(
        @NotNull Long userId) {
}
