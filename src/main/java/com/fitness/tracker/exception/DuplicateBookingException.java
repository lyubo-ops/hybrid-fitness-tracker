package com.fitness.tracker.exception;

import org.springframework.http.HttpStatus;

public class DuplicateBookingException extends ApiException {

    public DuplicateBookingException(Long userId, Long classId) {
        super(HttpStatus.CONFLICT, "User " + userId + " already has a confirmed booking for class " + classId);
    }
}
