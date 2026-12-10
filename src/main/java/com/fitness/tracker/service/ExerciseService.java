package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.AssignMuscleGroupsRequest;
import com.fitness.tracker.dto.request.ExerciseRequest;
import com.fitness.tracker.dto.response.ExerciseResponse;
import com.fitness.tracker.entity.Exercise;
import com.fitness.tracker.entity.enums.Equipment;
import com.fitness.tracker.exception.DuplicateResourceException;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.ExerciseMapper;
import com.fitness.tracker.repository.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final MuscleGroupService muscleGroupService;
    private final ExerciseMapper exerciseMapper;

    @Transactional
    public ExerciseResponse createExercise(ExerciseRequest request) {
        ensureNameIsFree(request.name());
        Exercise exercise = exerciseMapper.toEntity(request);
        exercise.replaceMuscleGroups(muscleGroupService.getMuscleGroupEntities(request.muscleGroupIds()));
        return exerciseMapper.toResponse(exerciseRepository.save(exercise));
    }

    public List<ExerciseResponse> searchExercises(Equipment equipment, Long muscleGroupId) {
        return exerciseMapper.toResponses(exerciseRepository.search(equipment, muscleGroupId));
    }

    public ExerciseResponse getExercise(Long exerciseId) {
        return exerciseMapper.toResponse(getExerciseEntity(exerciseId));
    }

    @Transactional
    public ExerciseResponse updateExercise(Long exerciseId, ExerciseRequest request) {
        Exercise exercise = getExerciseEntity(exerciseId);
        if (!exercise.getName().equalsIgnoreCase(request.name())) {
            ensureNameIsFree(request.name());
        }
        exerciseMapper.updateEntity(request, exercise);
        if (request.muscleGroupIds() != null) {
            exercise.replaceMuscleGroups(muscleGroupService.getMuscleGroupEntities(request.muscleGroupIds()));
        }
        return exerciseMapper.toResponse(exercise);
    }

    @Transactional
    public ExerciseResponse assignMuscleGroups(Long exerciseId, AssignMuscleGroupsRequest request) {
        Exercise exercise = getExerciseEntity(exerciseId);
        exercise.replaceMuscleGroups(muscleGroupService.getMuscleGroupEntities(request.muscleGroupIds()));
        return exerciseMapper.toResponse(exercise);
    }

    @Transactional
    public void deleteExercise(Long exerciseId) {
        exerciseRepository.delete(getExerciseEntity(exerciseId));
        exerciseRepository.flush();
    }

    public Exercise getExerciseEntity(Long exerciseId) {
        return exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise", exerciseId));
    }

    private void ensureNameIsFree(String name) {
        if (exerciseRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Exercise", "name", name);
        }
    }
}
