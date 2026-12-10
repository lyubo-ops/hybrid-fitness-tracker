package com.fitness.tracker.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String resourceName, String field, String value) {
        super(HttpStatus.CONFLICT, resourceName + " with " + field + " '" + value + "' already exists");
    }
}
