package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.response.ExerciseProgressResponse;
import com.fitness.tracker.dto.response.MuscleGroupDistributionResponse;
import com.fitness.tracker.repository.projection.ExerciseProgressPoint;
import com.fitness.tracker.repository.projection.MuscleGroupSetCount;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = CentralMapperConfig.class)
public interface AnalyticsMapper {

    MuscleGroupDistributionResponse toDistributionResponse(MuscleGroupSetCount setCount);

    List<MuscleGroupDistributionResponse> toDistributionResponses(List<MuscleGroupSetCount> setCounts);

    ExerciseProgressResponse toProgressResponse(ExerciseProgressPoint progressPoint);

    List<ExerciseProgressResponse> toProgressResponses(List<ExerciseProgressPoint> progressPoints);
}
