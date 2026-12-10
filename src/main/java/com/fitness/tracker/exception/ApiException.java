package com.fitness.tracker.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base class for business exceptions. Each subclass declares the HTTP status it maps to,
 * so the global handler needs a single method for all of them.
 */
@Getter
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
