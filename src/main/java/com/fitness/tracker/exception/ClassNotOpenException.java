package com.fitness.tracker.exception;

import com.fitness.tracker.entity.enums.ClassStatus;
import org.springframework.http.HttpStatus;

public class ClassNotOpenException extends ApiException {

    public ClassNotOpenException(Long classId, ClassStatus status) {
        super(HttpStatus.CONFLICT, "Fitness class " + classId + " is not open for booking (status: " + status + ")");
    }
}
