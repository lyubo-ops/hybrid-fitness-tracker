package com.fitness.tracker.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    private Double bodyWeightKg;

    private Integer maxHeartRate;

    @OneToMany(mappedBy = "user")
    private List<WorkoutSession> workoutSessions = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<ClassBooking> bookings = new ArrayList<>();

    public boolean hasMaxHeartRate() {
        return maxHeartRate != null && maxHeartRate > 0;
    }
}
