package com.fitness.tracker.repository;

import com.fitness.tracker.entity.FoodLogEntry;
import com.fitness.tracker.repository.projection.MacroTotals;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FoodLogEntryRepository extends JpaRepository<FoodLogEntry, Long> {

    @EntityGraph(attributePaths = "food")
    List<FoodLogEntry> findByUserIdAndDateOrderByIdAsc(Long userId, LocalDate date);

    /**
     * Sums calories and macros for one user and day. Catalog values are per 100 g.
     */
    @Query("""
            SELECT new com.fitness.tracker.repository.projection.MacroTotals(
                SUM(e.grams * f.caloriesPer100g / 100),
                SUM(e.grams * f.proteinPer100g / 100),
                SUM(e.grams * f.carbsPer100g / 100),
                SUM(e.grams * f.fatPer100g / 100))
            FROM FoodLogEntry e
            JOIN e.food f
            WHERE e.user.id = :userId AND e.date = :date
            """)
    MacroTotals sumMacrosForDay(@Param("userId") Long userId, @Param("date") LocalDate date);
}
