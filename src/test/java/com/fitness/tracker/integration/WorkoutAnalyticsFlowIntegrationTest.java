package com.fitness.tracker.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration Test 1: user -> muscle group -> exercise -> workout with sets and cardio -> analytics.
 */
class WorkoutAnalyticsFlowIntegrationTest extends ApiTestSupport {

    @Test
    @DisplayName("Logged sets are PRs, Zone 2 is auto-detected and analytics sum everything exactly")
    void endToEndWorkoutAndAnalyticsFlow() throws Exception {
        LocalDate today = LocalDate.now();
        long userId = createUser(200);

        long muscleGroupId = postJson("/api/muscle-groups",
                Map.of("name", "glutes"), HttpStatus.CREATED).get("id").asLong();

        JsonNode exercise = postJson("/api/exercises", Map.of(
                "name", "Barbell Hip Thrust",
                "equipment", "BARBELL",
                "muscleGroupIds", List.of(muscleGroupId)), HttpStatus.CREATED);
        long exerciseId = exercise.get("id").asLong();
        assertThat(exercise.at("/muscleGroups/0/name").asText()).isEqualTo("GLUTES");

        long workoutId = postJson("/api/workouts", Map.of(
                "userId", userId,
                "date", today.toString(),
                "title", "Lower body + run"), HttpStatus.CREATED).get("id").asLong();

        JsonNode firstSet = postJson("/api/workouts/" + workoutId + "/strength-sets",
                strengthSet(exerciseId, 1, 5, 100.0), HttpStatus.CREATED);
        assertThat(firstSet.get("isPersonalRecord").asBoolean()).isTrue();
        assertThat(firstSet.get("estimatedOneRepMax").asDouble()).isEqualTo(116.67);
        assertThat(firstSet.get("volumeKg").asDouble()).isEqualTo(500.0);

        JsonNode secondSet = postJson("/api/workouts/" + workoutId + "/strength-sets",
                strengthSet(exerciseId, 2, 5, 110.0), HttpStatus.CREATED);
        assertThat(secondSet.get("isPersonalRecord").asBoolean()).isTrue();

        JsonNode cardio = postJson("/api/workouts/" + workoutId + "/cardio-logs", Map.of(
                "type", "TREADMILL",
                "durationMinutes", 30,
                "distanceKm", 5.0,
                "avgHeartRate", 130), HttpStatus.CREATED);
        assertThat(cardio.get("heartRateZone").asInt()).isEqualTo(2);
        assertThat(cardio.get("paceMinPerKm").asDouble()).isEqualTo(6.0);

        JsonNode workout = getJson("/api/workouts/" + workoutId);
        assertThat(workout.get("totalVolumeKg").asDouble()).isEqualTo(1050.0);
        assertThat(workout.at("/volumeByExercise/Barbell Hip Thrust").asDouble()).isEqualTo(1050.0);

        JsonNode summary = getJson("/api/analytics/summary?userId=" + userId + "&from=" + today + "&to=" + today);
        assertThat(summary.get("totalWorkouts").asLong()).isEqualTo(1);
        assertThat(summary.get("totalStrengthVolumeKg").asDouble()).isEqualTo(1050.0);
        assertThat(summary.get("totalCardioMinutes").asLong()).isEqualTo(30);
        assertThat(summary.get("zone2Minutes").asLong()).isEqualTo(30);

        JsonNode distribution = getJson(
                "/api/analytics/muscle-groups?userId=" + userId + "&from=" + today + "&to=" + today);
        assertThat(distribution).hasSize(1);
        assertThat(distribution.at("/0/muscleGroup").asText()).isEqualTo("GLUTES");
        assertThat(distribution.at("/0/setCount").asLong()).isEqualTo(2);

        JsonNode progress = getJson(
                "/api/analytics/exercise-progress?userId=" + userId + "&exerciseId=" + exerciseId);
        assertThat(progress.at("/0/maxWeightKg").asDouble()).isEqualTo(110.0);
        assertThat(progress.at("/0/totalVolumeKg").asDouble()).isEqualTo(1050.0);
    }

    @Test
    void invalidStrengthSetIsRejectedWithFieldErrors() throws Exception {
        long userId = createUser(190);
        long workoutId = postJson("/api/workouts", Map.of(
                "userId", userId,
                "date", LocalDate.now().toString(),
                "title", "Push day"), HttpStatus.CREATED).get("id").asLong();

        JsonNode error = postJson("/api/workouts/" + workoutId + "/strength-sets", Map.of(
                "exerciseId", 1,
                "setNumber", 1,
                "reps", -3,
                "weightKg", 60.0,
                "rpe", 11), HttpStatus.BAD_REQUEST);

        assertThat(error.get("status").asInt()).isEqualTo(400);
        assertThat(error.get("fieldErrors").has("reps")).isTrue();
        assertThat(error.get("fieldErrors").has("rpe")).isTrue();
    }

    @Test
    void unknownWorkoutReturns404() throws Exception {
        JsonNode error = getJson("/api/workouts/999999", HttpStatus.NOT_FOUND);

        assertThat(error.get("message").asText()).contains("Workout session with id 999999");
    }

    private static Map<String, Object> strengthSet(long exerciseId, int setNumber, int reps, double weightKg) {
        return Map.of(
                "exerciseId", exerciseId,
                "setNumber", setNumber,
                "reps", reps,
                "weightKg", weightKg,
                "rpe", 8);
    }
}
