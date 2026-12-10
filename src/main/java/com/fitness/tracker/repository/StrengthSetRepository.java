package com.fitness.tracker.repository;

import com.fitness.tracker.entity.StrengthSet;
import com.fitness.tracker.repository.projection.PersonalBest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StrengthSetRepository extends JpaRepository<StrengthSet, Long> {

    /**
     * Heaviest weight and best Epley 1RM a user has logged so far for an exercise.
     */
    @Query("""
            SELECT new com.fitness.tracker.repository.projection.PersonalBest(
                MAX(s.weightKg),
                MAX(s.weightKg * (1 + s.reps / 30.0)))
            FROM StrengthSet s
            WHERE s.workoutSession.user.id = :userId
              AND s.exercise.id = :exerciseId
            """)
    PersonalBest findPersonalBest(@Param("userId") Long userId,
                                  @Param("exerciseId") Long exerciseId);
}
