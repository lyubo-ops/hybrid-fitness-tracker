package com.fitness.tracker.controller;

import com.fitness.tracker.dto.request.BookClassRequest;
import com.fitness.tracker.dto.request.CreateFitnessClassRequest;
import com.fitness.tracker.dto.response.BookingResponse;
import com.fitness.tracker.dto.response.ClassCompletionResponse;
import com.fitness.tracker.dto.response.FitnessClassResponse;
import com.fitness.tracker.service.BookingService;
import com.fitness.tracker.service.FitnessClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
@Tag(name = "Fitness Classes", description = "Group classes with limited capacity")
public class FitnessClassController {

    private final FitnessClassService fitnessClassService;
    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a group class")
    public FitnessClassResponse createClass(@Valid @RequestBody CreateFitnessClassRequest request) {
        return fitnessClassService.createClass(request);
    }

    @GetMapping("/available")
    @Operation(summary = "Upcoming open classes with free spots, earliest first")
    public List<FitnessClassResponse> getAvailableClasses() {
        return fitnessClassService.getAvailableClasses();
    }

    @GetMapping("/{classId}")
    @Operation(summary = "Get a class")
    public FitnessClassResponse getFitnessClass(@PathVariable Long classId) {
        return fitnessClassService.getFitnessClass(classId);
    }

    @PostMapping("/{classId}/book")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Book a spot (concurrency-safe via a pessimistic row lock)")
    public BookingResponse bookClass(@PathVariable Long classId, @Valid @RequestBody BookClassRequest request) {
        return bookingService.bookClass(classId, request);
    }

    @PostMapping("/{classId}/complete")
    @Operation(summary = "Complete the class and log a workout for every attendee")
    public ClassCompletionResponse completeClass(@PathVariable Long classId) {
        return fitnessClassService.completeClass(classId);
    }
}
