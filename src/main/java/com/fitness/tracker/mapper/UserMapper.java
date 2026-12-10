package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.request.CreateUserRequest;
import com.fitness.tracker.dto.request.UpdateUserRequest;
import com.fitness.tracker.dto.response.UserResponse;
import com.fitness.tracker.entity.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(config = CentralMapperConfig.class)
public interface UserMapper {

    UserResponse toResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "workoutSessions", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    User toEntity(CreateUserRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "workoutSessions", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    void updateEntity(UpdateUserRequest request, @MappingTarget User user);
}
