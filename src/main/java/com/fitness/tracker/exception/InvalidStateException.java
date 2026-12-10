package com.fitness.tracker.exception;

import org.springframework.http.HttpStatus;

public class InvalidStateException extends ApiException {

    public InvalidStateException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
