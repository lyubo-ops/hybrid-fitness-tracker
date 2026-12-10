package com.fitness.tracker.mapper;

import com.fitness.tracker.dto.response.BookingResponse;
import com.fitness.tracker.entity.ClassBooking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = CentralMapperConfig.class)
public interface BookingMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "classId", source = "fitnessClass.id")
    @Mapping(target = "classTitle", source = "fitnessClass.title")
    @Mapping(target = "classStartTime", source = "fitnessClass.startTime")
    BookingResponse toResponse(ClassBooking booking);

    List<BookingResponse> toResponses(List<ClassBooking> bookings);
}
