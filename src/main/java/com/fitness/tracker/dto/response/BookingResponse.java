package com.fitness.tracker.dto.response;

import com.fitness.tracker.entity.enums.BookingStatus;

import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long userId,
        Long classId,
        String classTitle,
        LocalDateTime classStartTime,
        LocalDateTime bookedAt,
        BookingStatus status) {
}
