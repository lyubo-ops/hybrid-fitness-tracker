package com.fitness.tracker.controller;

import com.fitness.tracker.dto.request.CardioLogRequest;
import com.fitness.tracker.dto.request.CreateWorkoutRequest;
import com.fitness.tracker.dto.request.StrengthSetRequest;
import com.fitness.tracker.dto.response.CardioLogResponse;
import com.fitness.tracker.dto.response.StrengthSetResponse;
import com.fitness.tracker.dto.response.WorkoutSessionResponse;
import com.fitness.tracker.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/workouts")
@RequiredArgsConstructor
@Tag(name = "Workouts", description = "Training diary: sessions, strength sets and cardio logs")
public class WorkoutController {

    private final WorkoutService workoutService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Start a new workout session")
    public WorkoutSessionResponse createWorkout(@Valid @RequestBody CreateWorkoutRequest request) {
        return workoutService.createWorkout(request);
    }

    @GetMapping
    @Operation(summary = "Workout history of a user between two dates (inclusive)")
    public List<WorkoutSessionResponse> getUserWorkouts(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return workoutService.getUserWorkouts(userId, from, to);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Workout details with calculated training volume")
    public WorkoutSessionResponse getWorkout(@PathVariable Long id) {
        return workoutService.getWorkout(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a workout session with all its sets and cardio logs")
    public void deleteWorkout(@PathVariable Long id) {
        workoutService.deleteWorkout(id);
    }

    @PostMapping("/{id}/strength-sets")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a strength set (returns estimated 1RM and personal record flag)")
    public StrengthSetResponse addStrengthSet(@PathVariable Long id, @Valid @RequestBody StrengthSetRequest request) {
        return workoutService.addStrengthSet(id, request);
    }

    @PostMapping("/{id}/cardio-logs")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a cardio log (heart-rate zone is derived automatically when omitted)")
    public CardioLogResponse addCardioLog(@PathVariable Long id, @Valid @RequestBody CardioLogRequest request) {
        return workoutService.addCardioLog(id, request);
    }
}
