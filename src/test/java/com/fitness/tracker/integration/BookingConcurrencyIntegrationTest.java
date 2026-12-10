package com.fitness.tracker.integration;

import com.fitness.tracker.entity.FitnessClass;
import com.fitness.tracker.entity.enums.ClassStatus;
import com.fitness.tracker.repository.ClassBookingRepository;
import com.fitness.tracker.repository.FitnessClassRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration Test 2: five users race for the last spot over real HTTP connections.
 * The pessimistic row lock must let exactly one of them in.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookingConcurrencyIntegrationTest {

    private static final int CONCURRENT_USERS = 5;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FitnessClassRepository fitnessClassRepository;

    @Autowired
    private ClassBookingRepository bookingRepository;

    @Test
    @DisplayName("5 parallel bookings for 1 spot: exactly one 201, four 409, class FULL")
    void onlyOneOfManyConcurrentBookingsGetsTheLastSpot() throws Exception {
        long classId = createClassWithCapacity(1);
        List<Long> userIds = createUsers(CONCURRENT_USERS);

        List<HttpStatusCode> statuses = bookConcurrently(classId, userIds);

        assertThat(statuses).filteredOn(status -> status.equals(HttpStatus.CREATED)).hasSize(1);
        assertThat(statuses).filteredOn(status -> status.equals(HttpStatus.CONFLICT)).hasSize(CONCURRENT_USERS - 1);

        FitnessClass fitnessClass = fitnessClassRepository.findById(classId).orElseThrow();
        assertThat(fitnessClass.getBookedCount()).isEqualTo(1);
        assertThat(fitnessClass.getStatus()).isEqualTo(ClassStatus.FULL);
        assertThat(bookingRepository.findAll())
                .filteredOn(booking -> booking.getFitnessClass().getId().equals(classId))
                .hasSize(1);
    }

    private List<HttpStatusCode> bookConcurrently(long classId, List<Long> userIds) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(userIds.size());
        CountDownLatch readyLatch = new CountDownLatch(userIds.size());
        CountDownLatch startLatch = new CountDownLatch(1);

        try {
            List<Future<HttpStatusCode>> futures = new ArrayList<>();
            for (Long userId : userIds) {
                futures.add(executor.submit(bookingTask(classId, userId, readyLatch, startLatch)));
            }
            readyLatch.await(10, TimeUnit.SECONDS);
            startLatch.countDown();

            List<HttpStatusCode> statuses = new ArrayList<>();
            for (Future<HttpStatusCode> future : futures) {
                statuses.add(future.get(30, TimeUnit.SECONDS));
            }
            return statuses;
        } finally {
            executor.shutdownNow();
        }
    }

    private Callable<HttpStatusCode> bookingTask(long classId, long userId,
                                                 CountDownLatch readyLatch, CountDownLatch startLatch) {
        return () -> {
            readyLatch.countDown();
            startLatch.await();
            ResponseEntity<String> response = restTemplate.postForEntity(
                    "/api/classes/" + classId + "/book", Map.of("userId", userId), String.class);
            return response.getStatusCode();
        };
    }

    private long createClassWithCapacity(int capacity) {
        Map<String, Object> request = Map.of(
                "title", "Last Spot HIIT Row",
                "startTime", LocalDateTime.now().plusDays(1).withNano(0).toString(),
                "durationMinutes", 30,
                "maxCapacity", capacity,
                "cardioType", "ROWER",
                "targetHeartRateZone", 4);
        return extractId(restTemplate.postForEntity("/api/classes", request, Map.class));
    }

    private List<Long> createUsers(int count) {
        List<Long> userIds = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String suffix = UUID.randomUUID().toString().substring(0, 8);
            Map<String, Object> request = Map.of(
                    "username", "racer_" + suffix,
                    "email", "racer_" + suffix + "@test.com");
            userIds.add(extractId(restTemplate.postForEntity("/api/users", request, Map.class)));
        }
        return userIds;
    }

    @SuppressWarnings("rawtypes")
    private static long extractId(ResponseEntity<Map> response) {
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return ((Number) response.getBody().get("id")).longValue();
    }
}
