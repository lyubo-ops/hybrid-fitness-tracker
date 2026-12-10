package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.MuscleGroupRequest;
import com.fitness.tracker.dto.response.MuscleGroupResponse;
import com.fitness.tracker.entity.MuscleGroup;
import com.fitness.tracker.exception.DuplicateResourceException;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.MuscleGroupMapper;
import com.fitness.tracker.repository.MuscleGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MuscleGroupService {

    private final MuscleGroupRepository muscleGroupRepository;
    private final MuscleGroupMapper muscleGroupMapper;

    @Transactional
    public MuscleGroupResponse createMuscleGroup(MuscleGroupRequest request) {
        String name = normalizeName(request.name());
        if (muscleGroupRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Muscle group", "name", name);
        }
        MuscleGroup saved = muscleGroupRepository.save(new MuscleGroup(name));
        return muscleGroupMapper.toResponse(saved);
    }

    public List<MuscleGroupResponse> getAllMuscleGroups() {
        return muscleGroupMapper.toResponses(muscleGroupRepository.findAllByOrderByNameAsc());
    }

    public MuscleGroupResponse getMuscleGroup(Long muscleGroupId) {
        return muscleGroupMapper.toResponse(getMuscleGroupEntity(muscleGroupId));
    }

    @Transactional
    public void deleteMuscleGroup(Long muscleGroupId) {
        MuscleGroup muscleGroup = getMuscleGroupEntity(muscleGroupId);
        muscleGroup.getExercises().forEach(exercise -> exercise.getMuscleGroups().remove(muscleGroup));
        muscleGroupRepository.delete(muscleGroup);
    }

    /**
     * Loads all requested muscle groups and fails if any id does not exist.
     */
    public Set<MuscleGroup> getMuscleGroupEntities(Set<Long> muscleGroupIds) {
        if (muscleGroupIds == null || muscleGroupIds.isEmpty()) {
            return new HashSet<>();
        }
        List<MuscleGroup> found = muscleGroupRepository.findAllById(muscleGroupIds);
        Set<Long> foundIds = found.stream().map(MuscleGroup::getId).collect(Collectors.toSet());
        muscleGroupIds.stream()
                .filter(id -> !foundIds.contains(id))
                .findFirst()
                .ifPresent(missingId -> {
                    throw new ResourceNotFoundException("Muscle group", missingId);
                });
        return new HashSet<>(found);
    }

    private MuscleGroup getMuscleGroupEntity(Long muscleGroupId) {
        return muscleGroupRepository.findById(muscleGroupId)
                .orElseThrow(() -> new ResourceNotFoundException("Muscle group", muscleGroupId));
    }

    private static String normalizeName(String name) {
        return name.trim().toUpperCase();
    }
}
