package com.fitness.tracker.exception;

import org.springframework.http.HttpStatus;

public class CancellationWindowExpiredException extends ApiException {

    public CancellationWindowExpiredException(Long bookingId, long minimumHoursBeforeStart) {
        super(HttpStatus.BAD_REQUEST, "Booking " + bookingId + " can only be cancelled more than "
                + minimumHoursBeforeStart + " hours before the class starts");
    }
}
