package com.fitness.tracker.service;

import com.fitness.tracker.calculation.CardioCalculator;
import com.fitness.tracker.calculation.StrengthCalculator;
import com.fitness.tracker.dto.request.CardioLogRequest;
import com.fitness.tracker.dto.request.CreateWorkoutRequest;
import com.fitness.tracker.dto.request.StrengthSetRequest;
import com.fitness.tracker.dto.response.CardioLogResponse;
import com.fitness.tracker.dto.response.StrengthSetResponse;
import com.fitness.tracker.dto.response.WorkoutSessionResponse;
import com.fitness.tracker.entity.CardioLog;
import com.fitness.tracker.entity.Exercise;
import com.fitness.tracker.entity.FitnessClass;
import com.fitness.tracker.entity.StrengthSet;
import com.fitness.tracker.entity.User;
import com.fitness.tracker.entity.WorkoutSession;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.WorkoutMapper;
import com.fitness.tracker.repository.CardioLogRepository;
import com.fitness.tracker.repository.StrengthSetRepository;
import com.fitness.tracker.repository.WorkoutSessionRepository;
import com.fitness.tracker.repository.projection.PersonalBest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkoutService {

    private final WorkoutSessionRepository workoutSessionRepository;
    private final StrengthSetRepository strengthSetRepository;
    private final CardioLogRepository cardioLogRepository;
    private final UserService userService;
    private final ExerciseService exerciseService;
    private final WorkoutMapper workoutMapper;

    @Transactional
    public WorkoutSessionResponse createWorkout(CreateWorkoutRequest request) {
        WorkoutSession session = workoutMapper.toSessionEntity(request);
        session.setUser(userService.getUserEntity(request.userId()));
        return workoutMapper.toSessionResponse(workoutSessionRepository.save(session));
    }

    public WorkoutSessionResponse getWorkout(Long workoutId) {
        return workoutMapper.toSessionResponse(getSessionEntity(workoutId));
    }

    public List<WorkoutSessionResponse> getUserWorkouts(Long userId, LocalDate from, LocalDate to) {
        DateRanges.requireValid(from, to);
        userService.ensureUserExists(userId);
        List<WorkoutSession> sessions =
                workoutSessionRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, from, to);
        return workoutMapper.toSessionResponses(sessions);
    }

    /**
     * Adds a strength set and flags it as a personal record when it beats the user's
     * previous best weight or estimated 1RM on the same exercise.
     */
    @Transactional
    public StrengthSetResponse addStrengthSet(Long workoutId, StrengthSetRequest request) {
        WorkoutSession session = getSessionEntity(workoutId);
        Exercise exercise = exerciseService.getExerciseEntity(request.exerciseId());

        StrengthSet strengthSet = workoutMapper.toStrengthSetEntity(request);
        strengthSet.setExercise(exercise);
        strengthSet.setPersonalRecord(isPersonalRecord(session.getUser(), exercise, strengthSet));

        session.addStrengthSet(strengthSet);
        return workoutMapper.toStrengthSetResponse(strengthSetRepository.save(strengthSet));
    }

    /**
     * Adds a cardio log. Missing heart-rate zone and average speed are derived when possible.
     */
    @Transactional
    public CardioLogResponse addCardioLog(Long workoutId, CardioLogRequest request) {
        WorkoutSession session = getSessionEntity(workoutId);

        CardioLog cardioLog = workoutMapper.toCardioLogEntity(request);
        cardioLog.setHeartRateZone(resolveHeartRateZone(request, session.getUser()));
        cardioLog.setAvgSpeedKmh(resolveAverageSpeed(request));

        session.addCardioLog(cardioLog);
        return workoutMapper.toCardioLogResponse(cardioLogRepository.save(cardioLog));
    }

    @Transactional
    public void deleteWorkout(Long workoutId) {
        workoutSessionRepository.delete(getSessionEntity(workoutId));
    }

    /**
     * Writes a finished group class into the attendee's training diary.
     *
     * @return id of the created workout session
     */
    @Transactional
    public Long logAttendedClass(User attendee, FitnessClass fitnessClass) {
        WorkoutSession session = WorkoutSession.fromAttendedClass(attendee, fitnessClass);
        return workoutSessionRepository.save(session).getId();
    }

    private boolean isPersonalRecord(User user, Exercise exercise, StrengthSet newSet) {
        PersonalBest previousBest = strengthSetRepository.findPersonalBest(user.getId(), exercise.getId());
        return StrengthCalculator.isPersonalRecord(
                previousBest.maxWeightKg(),
                previousBest.bestEstimatedOneRepMax(),
                newSet.getWeightKg(),
                newSet.getEstimatedOneRepMax());
    }

    private static Integer resolveHeartRateZone(CardioLogRequest request, User user) {
        if (request.heartRateZone() != null) {
            return request.heartRateZone();
        }
        if (request.avgHeartRate() != null && user.hasMaxHeartRate()) {
            return CardioCalculator.heartRateZone(request.avgHeartRate(), user.getMaxHeartRate());
        }
        return null;
    }

    private static Double resolveAverageSpeed(CardioLogRequest request) {
        if (request.avgSpeedKmh() != null) {
            return request.avgSpeedKmh();
        }
        return CardioCalculator.averageSpeedKmh(request.durationMinutes(), request.distanceKm());
    }

    private WorkoutSession getSessionEntity(Long workoutId) {
        return workoutSessionRepository.findById(workoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout session", workoutId));
    }
}
