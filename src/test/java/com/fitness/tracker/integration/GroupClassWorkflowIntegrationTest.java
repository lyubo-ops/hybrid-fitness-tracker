package com.fitness.tracker.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Booking, cancellation and class completion through the REST API.
 */
class GroupClassWorkflowIntegrationTest extends ApiTestSupport {

    @Test
    void completingAClassLogsAWorkoutForEveryAttendee() throws Exception {
        LocalDateTime startTime = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MINUTES);
        long classId = createClass(startTime, 10);
        long attendeeId = createUser(190);
        long cancellingUserId = createUser(190);

        bookClass(classId, attendeeId, HttpStatus.CREATED);
        long cancelledBookingId = bookClass(classId, cancellingUserId, HttpStatus.CREATED).get("id").asLong();
        bookClass(classId, attendeeId, HttpStatus.CONFLICT);

        JsonNode cancelled = postJson("/api/bookings/" + cancelledBookingId + "/cancel", Map.of(), HttpStatus.OK);
        assertThat(cancelled.get("status").asText()).isEqualTo("CANCELLED");

        JsonNode completion = postJson("/api/classes/" + classId + "/complete", Map.of(), HttpStatus.OK);
        assertThat(completion.at("/fitnessClass/status").asText()).isEqualTo("COMPLETED");
        assertThat(completion.get("attendeesCount").asInt()).isEqualTo(1);

        long sessionId = completion.at("/createdWorkoutSessionIds/0").asLong();
        JsonNode session = getJson("/api/workouts/" + sessionId);
        assertThat(session.get("userId").asLong()).isEqualTo(attendeeId);
        assertThat(session.at("/cardioLogs/0/type").asText()).isEqualTo("BIKE");
        assertThat(session.at("/cardioLogs/0/durationMinutes").asInt()).isEqualTo(45);
        assertThat(session.at("/cardioLogs/0/heartRateZone").asInt()).isEqualTo(3);

        JsonNode bookings = getJson("/api/users/" + attendeeId + "/bookings");
        assertThat(bookings.at("/0/status").asText()).isEqualTo("ATTENDED");
    }

    @Test
    void cancellingLessThanTwoHoursBeforeStartIsRejected() throws Exception {
        long classId = createClass(LocalDateTime.now().plusMinutes(90), 5);
        long userId = createUser(190);
        long bookingId = bookClass(classId, userId, HttpStatus.CREATED).get("id").asLong();

        JsonNode error = postJson("/api/bookings/" + bookingId + "/cancel", Map.of(), HttpStatus.BAD_REQUEST);

        assertThat(error.get("message").asText()).contains("2 hours");
    }

    @Test
    void completedClassCannotBeBooked() throws Exception {
        long classId = createClass(LocalDateTime.now().plusDays(2), 5);
        postJson("/api/classes/" + classId + "/complete", Map.of(), HttpStatus.OK);

        bookClass(classId, createUser(190), HttpStatus.CONFLICT);
    }

    private long createClass(LocalDateTime startTime, int capacity) throws Exception {
        return postJson("/api/classes", Map.of(
                "title", "Spin Endurance",
                "startTime", startTime.toString(),
                "durationMinutes", 45,
                "maxCapacity", capacity,
                "cardioType", "BIKE",
                "targetHeartRateZone", 3), HttpStatus.CREATED).get("id").asLong();
    }

    private JsonNode bookClass(long classId, long userId, HttpStatus expectedStatus) throws Exception {
        return postJson("/api/classes/" + classId + "/book", Map.of("userId", userId), expectedStatus);
    }
}
