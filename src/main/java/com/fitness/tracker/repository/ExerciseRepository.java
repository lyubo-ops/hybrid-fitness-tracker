package com.fitness.tracker.repository;

import com.fitness.tracker.entity.Exercise;
import com.fitness.tracker.entity.enums.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    boolean existsByNameIgnoreCase(String name);

    /**
     * Filters the exercise catalog. Each filter is optional (null means "any").
     */
    @Query("""
            SELECT DISTINCT e FROM Exercise e
            LEFT JOIN e.muscleGroups mg
            WHERE (:equipment IS NULL OR e.equipment = :equipment)
              AND (:muscleGroupId IS NULL OR mg.id = :muscleGroupId)
            ORDER BY e.name ASC
            """)
    List<Exercise> search(@Param("equipment") Equipment equipment,
                          @Param("muscleGroupId") Long muscleGroupId);
}
