package com.fitness.tracker.dto.response;

import com.fitness.tracker.entity.enums.Equipment;

import java.util.List;

public record ExerciseResponse(
        Long id,
        String name,
        String description,
        Equipment equipment,
        List<MuscleGroupResponse> muscleGroups) {
}
