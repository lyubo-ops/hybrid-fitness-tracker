package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.request.CreateFitnessClassRequest;
import com.fitness.tracker.dto.response.FitnessClassResponse;
import com.fitness.tracker.entity.FitnessClass;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = CentralMapperConfig.class)
public interface FitnessClassMapper {

    FitnessClassResponse toResponse(FitnessClass fitnessClass);

    List<FitnessClassResponse> toResponses(List<FitnessClass> fitnessClasses);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookedCount", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    FitnessClass toEntity(CreateFitnessClassRequest request);
}
