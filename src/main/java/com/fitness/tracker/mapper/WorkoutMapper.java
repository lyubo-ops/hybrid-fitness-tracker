package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.request.CardioLogRequest;
import com.fitness.tracker.dto.request.CreateWorkoutRequest;
import com.fitness.tracker.dto.request.StrengthSetRequest;
import com.fitness.tracker.dto.response.CardioLogResponse;
import com.fitness.tracker.dto.response.StrengthSetResponse;
import com.fitness.tracker.dto.response.WorkoutSessionResponse;
import com.fitness.tracker.entity.CardioLog;
import com.fitness.tracker.entity.StrengthSet;
import com.fitness.tracker.entity.WorkoutSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = CentralMapperConfig.class)
public interface WorkoutMapper {

    @Mapping(target = "userId", source = "user.id")
    WorkoutSessionResponse toSessionResponse(WorkoutSession session);


    List<WorkoutSessionResponse> toSessionResponses(List<WorkoutSession> sessions);

    @Mapping(target = "exerciseId", source = "exercise.id")
    @Mapping(target = "exerciseName", source = "exercise.name")
    StrengthSetResponse toStrengthSetResponse(StrengthSet strengthSet);

    CardioLogResponse toCardioLogResponse(CardioLog cardioLog);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "strengthSets", ignore = true)
    @Mapping(target = "cardioLogs", ignore = true)
    @Mapping(target = "volumeByExercise", ignore = true)
    WorkoutSession toSessionEntity(CreateWorkoutRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "workoutSession", ignore = true)
    @Mapping(target = "exercise", ignore = true)
    @Mapping(target = "personalRecord", ignore = true)
    StrengthSet toStrengthSetEntity(StrengthSetRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "workoutSession", ignore = true)
    CardioLog toCardioLogEntity(CardioLogRequest request);
}
