package com.fitness.tracker.repository;

import com.fitness.tracker.entity.FitnessClass;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FitnessClassRepository extends JpaRepository<FitnessClass, Long> {

    /**
     * Loads the class with a database row lock (SELECT ... FOR UPDATE), so concurrent
     * bookings and cancellations of the same class are serialized.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM FitnessClass c WHERE c.id = :id")
    Optional<FitnessClass> findByIdWithLock(@Param("id") Long id);

    @Query("""
            SELECT c FROM FitnessClass c
            WHERE c.status = com.fitness.tracker.entity.enums.ClassStatus.OPEN
              AND c.bookedCount < c.maxCapacity
              AND c.startTime > :now
            ORDER BY c.startTime ASC
            """)
    List<FitnessClass> findAvailableClasses(@Param("now") LocalDateTime now);
}
