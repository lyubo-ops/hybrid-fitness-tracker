package com.fitness.tracker.repository.projection;

import java.time.LocalDate;

public record ExerciseProgressPoint(LocalDate date, Double maxWeightKg, Double totalVolumeKg) {
}
