package com.fitness.tracker.repository.projection;

/**
 * Best results a user has achieved on a given exercise so far. Both values are null when there is no history.
 */
public record PersonalBest(Double maxWeightKg, Double bestEstimatedOneRepMax) {
}
