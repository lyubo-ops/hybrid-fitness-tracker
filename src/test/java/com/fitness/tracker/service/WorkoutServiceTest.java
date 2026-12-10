package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.CardioLogRequest;
import com.fitness.tracker.dto.request.StrengthSetRequest;
import com.fitness.tracker.entity.CardioLog;
import com.fitness.tracker.entity.Exercise;
import com.fitness.tracker.entity.StrengthSet;
import com.fitness.tracker.entity.User;
import com.fitness.tracker.entity.WorkoutSession;
import com.fitness.tracker.entity.enums.CardioType;
import com.fitness.tracker.mapper.WorkoutMapper;
import com.fitness.tracker.mapper.WorkoutMapperImpl;
import com.fitness.tracker.repository.CardioLogRepository;
import com.fitness.tracker.repository.StrengthSetRepository;
import com.fitness.tracker.repository.WorkoutSessionRepository;
import com.fitness.tracker.repository.projection.PersonalBest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutServiceTest {

    private static final Long WORKOUT_ID = 5L;
    private static final Long USER_ID = 1L;
    private static final Long EXERCISE_ID = 7L;

    @Mock
    private WorkoutSessionRepository workoutSessionRepository;
    @Mock
    private StrengthSetRepository strengthSetRepository;
    @Mock
    private CardioLogRepository cardioLogRepository;
    @Mock
    private UserService userService;
    @Mock
    private ExerciseService exerciseService;

    private final WorkoutMapper workoutMapper = new WorkoutMapperImpl();
    private WorkoutService workoutService;
    private WorkoutSession session;

    @BeforeEach
    void setUp() {
        workoutService = new WorkoutService(workoutSessionRepository, strengthSetRepository, cardioLogRepository,
                userService, exerciseService, workoutMapper);
        session = sessionOwnedBy(userWithMaxHeartRate(200));
        when(workoutSessionRepository.findById(WORKOUT_ID)).thenReturn(Optional.of(session));
    }

    @Test
    void firstSetForAnExerciseIsAPersonalRecord() {
        stubStrengthSetPersistence(new PersonalBest(null, null));

        StrengthSet saved = addSet(5, 100.0);

        assertThat(saved.isPersonalRecord()).isTrue();
    }

    @Test
    void heavierSetThanPreviousBestIsAPersonalRecord() {
        stubStrengthSetPersistence(new PersonalBest(100.0, 116.67));

        assertThat(addSet(3, 105.0).isPersonalRecord()).isTrue();
    }

    @Test
    void lighterSetThanPreviousBestIsNotAPersonalRecord() {
        stubStrengthSetPersistence(new PersonalBest(100.0, 116.67));

        assertThat(addSet(5, 90.0).isPersonalRecord()).isFalse();
    }

    @Test
    void heartRateZoneIsDerivedWhenNotProvided() {
        when(cardioLogRepository.save(any(CardioLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        workoutService.addCardioLog(WORKOUT_ID,
                new CardioLogRequest(CardioType.TREADMILL, 30, 5.0, null, 1.0, 130, null));

        CardioLog saved = session.getCardioLogs().get(0);
        assertThat(saved.getHeartRateZone()).isEqualTo(2);
        assertThat(saved.getAvgSpeedKmh()).isEqualTo(10.0);
    }

    @Test
    void explicitHeartRateZoneIsKept() {
        when(cardioLogRepository.save(any(CardioLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        workoutService.addCardioLog(WORKOUT_ID,
                new CardioLogRequest(CardioType.BIKE, 45, null, null, null, 130, 4));

        assertThat(session.getCardioLogs().get(0).getHeartRateZone()).isEqualTo(4);
    }

    private StrengthSet addSet(int reps, double weightKg) {
        workoutService.addStrengthSet(WORKOUT_ID, new StrengthSetRequest(EXERCISE_ID, 1, reps, weightKg, 8));
        return session.getStrengthSets().get(0);
    }

    private void stubStrengthSetPersistence(PersonalBest previousBest) {
        Exercise exercise = new Exercise();
        exercise.setId(EXERCISE_ID);
        exercise.setName("Barbell Back Squat");
        when(exerciseService.getExerciseEntity(EXERCISE_ID)).thenReturn(exercise);
        when(strengthSetRepository.findPersonalBest(USER_ID, EXERCISE_ID)).thenReturn(previousBest);
        when(strengthSetRepository.save(any(StrengthSet.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static WorkoutSession sessionOwnedBy(User user) {
        WorkoutSession workoutSession = new WorkoutSession();
        workoutSession.setId(WORKOUT_ID);
        workoutSession.setUser(user);
        return workoutSession;
    }

    private static User userWithMaxHeartRate(int maxHeartRate) {
        User user = new User();
        user.setId(USER_ID);
        user.setMaxHeartRate(maxHeartRate);
        return user;
    }
}
