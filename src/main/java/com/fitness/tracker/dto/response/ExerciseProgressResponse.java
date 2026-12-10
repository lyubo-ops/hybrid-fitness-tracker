package com.fitness.tracker.dto.response;

import java.time.LocalDate;

public record ExerciseProgressResponse(LocalDate date, double maxWeightKg, double totalVolumeKg) {
}
