package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.BookClassRequest;
import com.fitness.tracker.entity.ClassBooking;
import com.fitness.tracker.entity.FitnessClass;
import com.fitness.tracker.entity.User;
import com.fitness.tracker.entity.enums.BookingStatus;
import com.fitness.tracker.entity.enums.ClassStatus;
import com.fitness.tracker.exception.CancellationWindowExpiredException;
import com.fitness.tracker.exception.DuplicateBookingException;
import com.fitness.tracker.mapper.BookingMapper;
import com.fitness.tracker.repository.ClassBookingRepository;
import com.fitness.tracker.repository.FitnessClassRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    private static final Long CLASS_ID = 10L;
    private static final Long USER_ID = 1L;
    private static final Long BOOKING_ID = 100L;
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 10, 12, 0);

    @Mock
    private ClassBookingRepository bookingRepository;
    @Mock
    private FitnessClassRepository fitnessClassRepository;
    @Mock
    private UserService userService;
    @Mock
    private BookingMapper bookingMapper;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        bookingService = new BookingService(
                bookingRepository, fitnessClassRepository, userService, bookingMapper, fixedClock);
    }

    @Test
    void bookingTheLastSpotConfirmsTheBookingAndFillsTheClass() {
        FitnessClass fitnessClass = fitnessClass(1, NOW.plusDays(1));
        when(fitnessClassRepository.findByIdWithLock(CLASS_ID)).thenReturn(Optional.of(fitnessClass));
        when(userService.getUserEntity(USER_ID)).thenReturn(user());
        when(bookingRepository.save(any(ClassBooking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        bookingService.bookClass(CLASS_ID, new BookClassRequest(USER_ID));

        assertThat(fitnessClass.getBookedCount()).isEqualTo(1);
        assertThat(fitnessClass.getStatus()).isEqualTo(ClassStatus.FULL);
    }

    @Test
    void userCannotBookTheSameClassTwice() {
        FitnessClass fitnessClass = fitnessClass(5, NOW.plusDays(1));
        when(fitnessClassRepository.findByIdWithLock(CLASS_ID)).thenReturn(Optional.of(fitnessClass));
        when(userService.getUserEntity(USER_ID)).thenReturn(user());
        when(bookingRepository.existsByUserIdAndFitnessClassIdAndStatus(USER_ID, CLASS_ID, BookingStatus.CONFIRMED))
                .thenReturn(true);

        assertThatThrownBy(() -> bookingService.bookClass(CLASS_ID, new BookClassRequest(USER_ID)))
                .isInstanceOf(DuplicateBookingException.class);
        assertThat(fitnessClass.getBookedCount()).isZero();
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancellationLessThanTwoHoursBeforeStartIsRejected() {
        FitnessClass fitnessClass = fitnessClass(5, NOW.plusMinutes(90));
        ClassBooking booking = confirmedBookingFor(fitnessClass);
        stubBookingAndLock(booking, fitnessClass);

        assertThatThrownBy(() -> bookingService.cancelBooking(BOOKING_ID))
                .isInstanceOf(CancellationWindowExpiredException.class);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(fitnessClass.getBookedCount()).isEqualTo(1);
    }

    @Test
    void cancellationExactlyTwoHoursBeforeStartIsRejected() {
        FitnessClass fitnessClass = fitnessClass(5, NOW.plusHours(2));
        stubBookingAndLock(confirmedBookingFor(fitnessClass), fitnessClass);

        assertThatThrownBy(() -> bookingService.cancelBooking(BOOKING_ID))
                .isInstanceOf(CancellationWindowExpiredException.class);
    }

    @Test
    void cancellationInTimeFreesTheSpotAndReopensAFullClass() {
        FitnessClass fitnessClass = fitnessClass(1, NOW.plusHours(3));
        ClassBooking booking = confirmedBookingFor(fitnessClass);
        stubBookingAndLock(booking, fitnessClass);
        assertThat(fitnessClass.getStatus()).isEqualTo(ClassStatus.FULL);

        bookingService.cancelBooking(BOOKING_ID);

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(fitnessClass.getBookedCount()).isZero();
        assertThat(fitnessClass.getStatus()).isEqualTo(ClassStatus.OPEN);
    }

    private void stubBookingAndLock(ClassBooking booking, FitnessClass fitnessClass) {
        when(bookingRepository.findById(BOOKING_ID)).thenReturn(Optional.of(booking));
        when(fitnessClassRepository.findByIdWithLock(CLASS_ID)).thenReturn(Optional.of(fitnessClass));
    }

    private static ClassBooking confirmedBookingFor(FitnessClass fitnessClass) {
        fitnessClass.reserveSpot();
        ClassBooking booking = ClassBooking.confirmed(user(), fitnessClass, NOW.minusDays(1));
        booking.setId(BOOKING_ID);
        return booking;
    }

    private static FitnessClass fitnessClass(int capacity, LocalDateTime startTime) {
        FitnessClass fitnessClass = new FitnessClass();
        fitnessClass.setId(CLASS_ID);
        fitnessClass.setMaxCapacity(capacity);
        fitnessClass.setStartTime(startTime);
        return fitnessClass;
    }

    private static User user() {
        User user = new User();
        user.setId(USER_ID);
        return user;
    }
}
