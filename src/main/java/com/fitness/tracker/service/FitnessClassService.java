package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.CreateFitnessClassRequest;
import com.fitness.tracker.dto.response.ClassCompletionResponse;
import com.fitness.tracker.dto.response.FitnessClassResponse;
import com.fitness.tracker.entity.ClassBooking;
import com.fitness.tracker.entity.FitnessClass;
import com.fitness.tracker.entity.enums.BookingStatus;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.FitnessClassMapper;
import com.fitness.tracker.repository.ClassBookingRepository;
import com.fitness.tracker.repository.FitnessClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FitnessClassService {

    private final FitnessClassRepository fitnessClassRepository;
    private final ClassBookingRepository bookingRepository;
    private final WorkoutService workoutService;
    private final FitnessClassMapper fitnessClassMapper;
    private final Clock clock;

    @Transactional
    public FitnessClassResponse createClass(CreateFitnessClassRequest request) {
        FitnessClass saved = fitnessClassRepository.save(fitnessClassMapper.toEntity(request));
        return fitnessClassMapper.toResponse(saved);
    }

    public FitnessClassResponse getFitnessClass(Long classId) {
        return fitnessClassMapper.toResponse(getClassEntity(classId));
    }

    public List<FitnessClassResponse> getAvailableClasses() {
        LocalDateTime now = LocalDateTime.now(clock);
        return fitnessClassMapper.toResponses(fitnessClassRepository.findAvailableClasses(now));
    }

    /**
     * Completes the class, marks every confirmed booking as attended and writes
     * an automatic workout session (with a cardio log) into each attendee's diary.
     */
    @Transactional
    public ClassCompletionResponse completeClass(Long classId) {
        FitnessClass fitnessClass = fitnessClassRepository.findByIdWithLock(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Fitness class", classId));
        fitnessClass.complete();

        List<ClassBooking> attendees = bookingRepository.findByFitnessClassIdAndStatus(classId, BookingStatus.CONFIRMED);
        List<Long> createdSessionIds = new ArrayList<>();
        for (ClassBooking booking : attendees) {
            booking.markAttended();
            createdSessionIds.add(workoutService.logAttendedClass(booking.getUser(), fitnessClass));
        }

        return new ClassCompletionResponse(
                fitnessClassMapper.toResponse(fitnessClass), attendees.size(), createdSessionIds);
    }

    private FitnessClass getClassEntity(Long classId) {
        return fitnessClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Fitness class", classId));
    }
}
