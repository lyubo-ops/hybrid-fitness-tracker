package com.fitness.tracker.entity;

import com.fitness.tracker.calculation.MacroCalculator;
import com.fitness.tracker.entity.enums.MealType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * One eaten portion of a catalog food on a given day.
 */
@Entity
@Table(name = "food_log_entries")
@Getter
@Setter
@NoArgsConstructor
public class FoodLogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    @Column(name = "entry_date", nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MealType mealType;

    @Column(nullable = false)
    private Double grams;

    public double getCalories() {
        return MacroCalculator.forPortion(food.getCaloriesPer100g(), grams);
    }

    public double getProteinG() {
        return MacroCalculator.forPortion(food.getProteinPer100g(), grams);
    }

    public double getCarbsG() {
        return MacroCalculator.forPortion(food.getCarbsPer100g(), grams);
    }

    public double getFatG() {
        return MacroCalculator.forPortion(food.getFatPer100g(), grams);
    }
}
