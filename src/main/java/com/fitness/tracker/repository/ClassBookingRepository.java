package com.fitness.tracker.repository;

import com.fitness.tracker.entity.ClassBooking;
import com.fitness.tracker.entity.enums.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassBookingRepository extends JpaRepository<ClassBooking, Long> {

    boolean existsByUserIdAndFitnessClassIdAndStatus(Long userId, Long fitnessClassId, BookingStatus status);

    @EntityGraph(attributePaths = "user")
    List<ClassBooking> findByFitnessClassIdAndStatus(Long fitnessClassId, BookingStatus status);

    @EntityGraph(attributePaths = "fitnessClass")
    List<ClassBooking> findByUserIdOrderByBookedAtDesc(Long userId);
}
