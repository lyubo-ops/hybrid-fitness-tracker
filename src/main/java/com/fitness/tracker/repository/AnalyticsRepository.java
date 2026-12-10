package com.fitness.tracker.repository;

import com.fitness.tracker.entity.WorkoutSession;
import com.fitness.tracker.repository.projection.ExerciseProgressPoint;
import com.fitness.tracker.repository.projection.MuscleGroupSetCount;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Read-only reporting queries over a user's training diary.
 * Each aggregate is a separate query so joins never multiply the sums.
 */
public interface AnalyticsRepository extends Repository<WorkoutSession, Long> {

    @Query("""
            SELECT COUNT(w) FROM WorkoutSession w
            WHERE w.user.id = :userId AND w.date BETWEEN :from AND :to
            """)
    Long countWorkouts(@Param("userId") Long userId,
                       @Param("from") LocalDate from,
                       @Param("to") LocalDate to);

    @Query("""
            SELECT SUM(s.reps * s.weightKg) FROM StrengthSet s
            WHERE s.workoutSession.user.id = :userId
              AND s.workoutSession.date BETWEEN :from AND :to
            """)
    Double sumStrengthVolume(@Param("userId") Long userId,
                             @Param("from") LocalDate from,
                             @Param("to") LocalDate to);

    @Query("""
            SELECT SUM(c.durationMinutes) FROM CardioLog c
            WHERE c.workoutSession.user.id = :userId
              AND c.workoutSession.date BETWEEN :from AND :to
            """)
    Long sumCardioMinutes(@Param("userId") Long userId,
                          @Param("from") LocalDate from,
                          @Param("to") LocalDate to);

    @Query("""
            SELECT SUM(c.durationMinutes) FROM CardioLog c
            WHERE c.workoutSession.user.id = :userId
              AND c.workoutSession.date BETWEEN :from AND :to
              AND c.heartRateZone = :zone
            """)
    Long sumCardioMinutesInZone(@Param("userId") Long userId,
                                @Param("from") LocalDate from,
                                @Param("to") LocalDate to,
                                @Param("zone") Integer zone);

    @Query("""
            SELECT new com.fitness.tracker.repository.projection.MuscleGroupSetCount(mg.name, COUNT(s))
            FROM StrengthSet s
            JOIN s.exercise e
            JOIN e.muscleGroups mg
            WHERE s.workoutSession.user.id = :userId
              AND s.workoutSession.date BETWEEN :from AND :to
            GROUP BY mg.name
            ORDER BY COUNT(s) DESC, mg.name ASC
            """)
    List<MuscleGroupSetCount> countSetsByMuscleGroup(@Param("userId") Long userId,
                                                     @Param("from") LocalDate from,
                                                     @Param("to") LocalDate to);

    @Query("""
            SELECT new com.fitness.tracker.repository.projection.ExerciseProgressPoint(
                w.date, MAX(s.weightKg), SUM(s.reps * s.weightKg))
            FROM StrengthSet s
            JOIN s.workoutSession w
            WHERE w.user.id = :userId
              AND s.exercise.id = :exerciseId
            GROUP BY w.date
            ORDER BY w.date ASC
            """)
    List<ExerciseProgressPoint> findExerciseProgress(@Param("userId") Long userId,
                                                     @Param("exerciseId") Long exerciseId);
}
