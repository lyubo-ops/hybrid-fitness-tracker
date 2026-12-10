package com.fitness.tracker.exception;

import org.springframework.http.HttpStatus;

public class ClassFullException extends ApiException {

    public ClassFullException(Long classId) {
        super(HttpStatus.CONFLICT, "Fitness class " + classId + " has no free spots left");
    }
}
