package com.fitness.tracker.entity;

import com.fitness.tracker.entity.enums.CardioType;
import com.fitness.tracker.entity.enums.ClassStatus;
import com.fitness.tracker.exception.ClassFullException;
import com.fitness.tracker.exception.ClassNotOpenException;
import com.fitness.tracker.exception.InvalidStateException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fitness_classes")
@Getter
@Setter
@NoArgsConstructor
public class FitnessClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false)
    private Integer maxCapacity;

    @Column(nullable = false)
    private Integer bookedCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClassStatus status = ClassStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardioType cardioType;

    @Column(nullable = false)
    private Integer targetHeartRateZone;

    @Version
    private Long version;

    @OneToMany(mappedBy = "fitnessClass")
    private List<ClassBooking> bookings = new ArrayList<>();

    public boolean hasFreeSpots() {
        return bookedCount < maxCapacity;
    }

    /**
     * Takes one spot in the class. Moves the class to FULL when the last spot is taken.
     */
    public void reserveSpot() {
        if (status == ClassStatus.FULL || !hasFreeSpots()) {
            throw new ClassFullException(id);
        }
        if (status != ClassStatus.OPEN) {
            throw new ClassNotOpenException(id, status);
        }
        bookedCount++;
        if (!hasFreeSpots()) {
            status = ClassStatus.FULL;
        }
    }

    /**
     * Frees one spot in the class. A FULL class becomes OPEN again.
     */
    public void releaseSpot() {
        if (status != ClassStatus.OPEN && status != ClassStatus.FULL) {
            throw new InvalidStateException("Cannot release a spot in a class with status " + status);
        }
        if (bookedCount > 0) {
            bookedCount--;
        }
        if (status == ClassStatus.FULL) {
            status = ClassStatus.OPEN;
        }
    }

    public void complete() {
        if (status == ClassStatus.COMPLETED || status == ClassStatus.CANCELLED) {
            throw new InvalidStateException("Class " + id + " is already " + status);
        }
        status = ClassStatus.COMPLETED;
    }
}
