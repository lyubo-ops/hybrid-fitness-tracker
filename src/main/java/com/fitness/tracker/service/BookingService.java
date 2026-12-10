package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.BookClassRequest;
import com.fitness.tracker.dto.response.BookingResponse;
import com.fitness.tracker.entity.ClassBooking;
import com.fitness.tracker.entity.FitnessClass;
import com.fitness.tracker.entity.User;
import com.fitness.tracker.entity.enums.BookingStatus;
import com.fitness.tracker.exception.CancellationWindowExpiredException;
import com.fitness.tracker.exception.DuplicateBookingException;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.BookingMapper;
import com.fitness.tracker.repository.ClassBookingRepository;
import com.fitness.tracker.repository.FitnessClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {

    static final long CANCELLATION_CUTOFF_HOURS = 2;

    private final ClassBookingRepository bookingRepository;
    private final FitnessClassRepository fitnessClassRepository;
    private final UserService userService;
    private final BookingMapper bookingMapper;
    private final Clock clock;

    /**
     * Books a spot in a class. The class row is locked (PESSIMISTIC_WRITE) for the whole
     * transaction, so two users can never take the same last spot.
     */
    @Transactional
    public BookingResponse bookClass(Long classId, BookClassRequest request) {
        FitnessClass fitnessClass = lockClass(classId);
        User user = userService.getUserEntity(request.userId());

        ensureNoActiveBooking(user.getId(), classId);
        fitnessClass.reserveSpot();

        ClassBooking booking = ClassBooking.confirmed(user, fitnessClass, LocalDateTime.now(clock));
        return bookingMapper.toResponse(bookingRepository.save(booking));
    }

    /**
     * Cancels a booking (allowed only more than two hours before the class starts) and frees the spot.
     */
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        ClassBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        FitnessClass fitnessClass = lockClass(booking.getFitnessClass().getId());

        ensureCancellationWindowIsOpen(bookingId, fitnessClass.getStartTime());
        booking.cancel();
        fitnessClass.releaseSpot();

        return bookingMapper.toResponse(booking);
    }

    public List<BookingResponse> getUserBookings(Long userId) {
        userService.ensureUserExists(userId);
        return bookingMapper.toResponses(bookingRepository.findByUserIdOrderByBookedAtDesc(userId));
    }

    private FitnessClass lockClass(Long classId) {
        return fitnessClassRepository.findByIdWithLock(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Fitness class", classId));
    }

    private void ensureNoActiveBooking(Long userId, Long classId) {
        if (bookingRepository.existsByUserIdAndFitnessClassIdAndStatus(userId, classId, BookingStatus.CONFIRMED)) {
            throw new DuplicateBookingException(userId, classId);
        }
    }

    private void ensureCancellationWindowIsOpen(Long bookingId, LocalDateTime classStartTime) {
        LocalDateTime cancellationDeadline = classStartTime.minusHours(CANCELLATION_CUTOFF_HOURS);
        if (!LocalDateTime.now(clock).isBefore(cancellationDeadline)) {
            throw new CancellationWindowExpiredException(bookingId, CANCELLATION_CUTOFF_HOURS);
        }
    }
}
