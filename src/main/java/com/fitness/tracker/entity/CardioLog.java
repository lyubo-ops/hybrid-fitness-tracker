package com.fitness.tracker.entity;

import com.fitness.tracker.calculation.CardioCalculator;
import com.fitness.tracker.entity.enums.CardioType;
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

@Entity
@Table(name = "cardio_logs")
@Getter
@Setter
@NoArgsConstructor
public class CardioLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_session_id", nullable = false)
    private WorkoutSession workoutSession;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardioType type;

    @Column(nullable = false)
    private Integer durationMinutes;

    private Double distanceKm;

    private Double avgSpeedKmh;

    private Double inclinePercent;

    private Integer avgHeartRate;

    private Integer heartRateZone;

    public static CardioLog fromFitnessClass(FitnessClass fitnessClass) {
        CardioLog cardioLog = new CardioLog();
        cardioLog.setType(fitnessClass.getCardioType());
        cardioLog.setDurationMinutes(fitnessClass.getDurationMinutes());
        cardioLog.setHeartRateZone(fitnessClass.getTargetHeartRateZone());
        return cardioLog;
    }

    public Double getPaceMinPerKm() {
        return CardioCalculator.paceMinPerKm(durationMinutes, distanceKm);
    }
}
