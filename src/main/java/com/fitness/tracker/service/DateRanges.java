package com.fitness.tracker.service;

import java.time.LocalDate;

final class DateRanges {

    private DateRanges() {
    }

    static void requireValid(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' date (" + from + ") must not be after 'to' date (" + to + ")");
        }
    }
}
