package com.fitness.tracker.controller;

import com.fitness.tracker.dto.response.BookingResponse;
import com.fitness.tracker.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Class bookings and cancellations")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/bookings/{bookingId}/cancel")
    @Operation(summary = "Cancel a booking (only more than 2 hours before the class starts)")
    public BookingResponse cancelBooking(@PathVariable Long bookingId) {
        return bookingService.cancelBooking(bookingId);
    }

    @GetMapping("/users/{userId}/bookings")
    @Operation(summary = "All bookings of a user, newest first")
    public List<BookingResponse> getUserBookings(@PathVariable Long userId) {
        return bookingService.getUserBookings(userId);
    }
}
