package com.fitness.tracker.entity;

import com.fitness.tracker.entity.enums.BookingStatus;
import com.fitness.tracker.exception.InvalidStateException;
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

import java.time.LocalDateTime;

@Entity
@Table(name = "class_bookings")
@Getter
@Setter
@NoArgsConstructor
public class ClassBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fitness_class_id", nullable = false)
    private FitnessClass fitnessClass;

    @Column(nullable = false)
    private LocalDateTime bookedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    public static ClassBooking confirmed(User user, FitnessClass fitnessClass, LocalDateTime bookedAt) {
        ClassBooking booking = new ClassBooking();
        booking.setUser(user);
        booking.setFitnessClass(fitnessClass);
        booking.setBookedAt(bookedAt);
        booking.setStatus(BookingStatus.CONFIRMED);
        return booking;
    }

    public void cancel() {
        ensureConfirmed();
        status = BookingStatus.CANCELLED;
    }

    public void markAttended() {
        ensureConfirmed();
        status = BookingStatus.ATTENDED;
    }

    private void ensureConfirmed() {
        if (status != BookingStatus.CONFIRMED) {
            throw new InvalidStateException("Booking " + id + " is " + status + ", expected CONFIRMED");
        }
    }
}
