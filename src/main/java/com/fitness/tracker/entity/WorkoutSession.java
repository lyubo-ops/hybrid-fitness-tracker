package com.fitness.tracker.entity;

import com.fitness.tracker.calculation.Rounding;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "workout_sessions")
@Getter
@Setter
@NoArgsConstructor
public class WorkoutSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "workout_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 1000)
    private String notes;

    private Integer totalDurationMinutes;

    @OneToMany(mappedBy = "workoutSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("setNumber ASC")
    private List<StrengthSet> strengthSets = new ArrayList<>();

    @OneToMany(mappedBy = "workoutSession", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CardioLog> cardioLogs = new ArrayList<>();

    /**
     * Creates the diary entry for a user who attended a completed group class.
     */
    public static WorkoutSession fromAttendedClass(User user, FitnessClass fitnessClass) {
        WorkoutSession session = new WorkoutSession();
        session.setUser(user);
        session.setDate(fitnessClass.getStartTime().toLocalDate());
        session.setTitle("Group class: " + fitnessClass.getTitle());
        session.setNotes("Automatically logged after class completion");
        session.setTotalDurationMinutes(fitnessClass.getDurationMinutes());
        session.addCardioLog(CardioLog.fromFitnessClass(fitnessClass));
        return session;
    }

    public void addStrengthSet(StrengthSet strengthSet) {
        strengthSet.setWorkoutSession(this);
        strengthSets.add(strengthSet);
    }

    public void addCardioLog(CardioLog cardioLog) {
        cardioLog.setWorkoutSession(this);
        cardioLogs.add(cardioLog);
    }

    public double getTotalVolumeKg() {
        double total = strengthSets.stream()
                .mapToDouble(StrengthSet::getVolumeKg)
                .sum();
        return Rounding.toTwoDecimals(total);
    }

    public Map<String, Double> getVolumeByExercise() {
        Map<String, Double> volumeByExercise = new LinkedHashMap<>();
        for (StrengthSet set : strengthSets) {
            volumeByExercise.merge(set.getExercise().getName(), set.getVolumeKg(), Double::sum);
        }
        volumeByExercise.replaceAll((exercise, volume) -> Rounding.toTwoDecimals(volume));
        return volumeByExercise;
    }
}
