package com.fitness.tracker.entity;

import com.fitness.tracker.calculation.StrengthCalculator;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Entity
@Table(name = "strength_sets")
@Getter
@Setter
@NoArgsConstructor
public class StrengthSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_session_id", nullable = false)
    private WorkoutSession workoutSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Column(nullable = false)
    private Integer setNumber;

    @Column(nullable = false)
    private Integer reps;

    @Column(nullable = false)
    private Double weightKg;

    private Integer rpe;

    /**
     * Whether this set was a personal record at the moment it was logged.
     */
    @Column(nullable = false)
    private boolean personalRecord;

    public double getVolumeKg() {
        return StrengthCalculator.volume(reps, weightKg);
    }

    public double getEstimatedOneRepMax() {
        return StrengthCalculator.estimateOneRepMax(weightKg, reps);
    }
}
