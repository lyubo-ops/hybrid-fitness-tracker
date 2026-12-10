package com.fitness.tracker.controller;

import com.fitness.tracker.dto.request.AssignMuscleGroupsRequest;
import com.fitness.tracker.dto.request.ExerciseRequest;
import com.fitness.tracker.dto.response.ExerciseResponse;
import com.fitness.tracker.entity.enums.Equipment;
import com.fitness.tracker.service.ExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
@Tag(name = "Exercises", description = "Exercise catalog and its muscle groups")
public class ExerciseController {

    private final ExerciseService exerciseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an exercise (optionally linked to muscle groups)")
    public ExerciseResponse createExercise(@Valid @RequestBody ExerciseRequest request) {
        return exerciseService.createExercise(request);
    }

    @GetMapping
    @Operation(summary = "List exercises, optionally filtered by equipment and/or muscle group")
    public List<ExerciseResponse> searchExercises(@RequestParam(required = false) Equipment equipment,
                                                  @RequestParam(required = false) Long muscleGroupId) {
        return exerciseService.searchExercises(equipment, muscleGroupId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an exercise")
    public ExerciseResponse getExercise(@PathVariable Long id) {
        return exerciseService.getExercise(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an exercise")
    public ExerciseResponse updateExercise(@PathVariable Long id, @Valid @RequestBody ExerciseRequest request) {
        return exerciseService.updateExercise(id, request);
    }

    @PutMapping("/{id}/muscle-groups")
    @Operation(summary = "Replace the muscle groups an exercise targets")
    public ExerciseResponse assignMuscleGroups(@PathVariable Long id,
                                               @Valid @RequestBody AssignMuscleGroupsRequest request) {
        return exerciseService.assignMuscleGroups(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an exercise (fails with 409 if it is used in logged sets)")
    public void deleteExercise(@PathVariable Long id) {
        exerciseService.deleteExercise(id);
    }
}
