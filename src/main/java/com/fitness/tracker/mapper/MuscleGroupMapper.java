package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.response.MuscleGroupResponse;
import com.fitness.tracker.entity.MuscleGroup;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = CentralMapperConfig.class)
public interface MuscleGroupMapper {

    MuscleGroupResponse toResponse(MuscleGroup muscleGroup);

    List<MuscleGroupResponse> toResponses(List<MuscleGroup> muscleGroups);
}
