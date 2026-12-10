package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.request.ExerciseRequest;
import com.fitness.tracker.dto.response.ExerciseResponse;
import com.fitness.tracker.entity.Exercise;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = CentralMapperConfig.class, uses = MuscleGroupMapper.class)
public interface ExerciseMapper {

    ExerciseResponse toResponse(Exercise exercise);

    List<ExerciseResponse> toResponses(List<Exercise> exercises);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "muscleGroups", ignore = true)
    Exercise toEntity(ExerciseRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "muscleGroups", ignore = true)
    void updateEntity(ExerciseRequest request, @MappingTarget Exercise exercise);
}
