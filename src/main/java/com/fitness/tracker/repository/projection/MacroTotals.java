package com.fitness.tracker.repository.projection;

/**
 * Summed nutrition values for a set of food log entries. Values are null when there are no entries.
 */
public record MacroTotals(Double calories, Double proteinG, Double carbsG, Double fatG) {
}
