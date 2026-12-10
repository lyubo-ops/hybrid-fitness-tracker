package com.fitness.tracker.controller;

import com.fitness.tracker.dto.request.MuscleGroupRequest;
import com.fitness.tracker.dto.response.MuscleGroupResponse;
import com.fitness.tracker.service.MuscleGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/muscle-groups")
@RequiredArgsConstructor
@Tag(name = "Muscle Groups", description = "Muscle group catalog")
public class MuscleGroupController {

    private final MuscleGroupService muscleGroupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a muscle group")
    public MuscleGroupResponse createMuscleGroup(@Valid @RequestBody MuscleGroupRequest request) {
        return muscleGroupService.createMuscleGroup(request);
    }

    @GetMapping
    @Operation(summary = "List all muscle groups")
    public List<MuscleGroupResponse> getAllMuscleGroups() {
        return muscleGroupService.getAllMuscleGroups();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a muscle group")
    public MuscleGroupResponse getMuscleGroup(@PathVariable Long id) {
        return muscleGroupService.getMuscleGroup(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a muscle group (it is detached from all exercises)")
    public void deleteMuscleGroup(@PathVariable Long id) {
        muscleGroupService.deleteMuscleGroup(id);
    }
}
