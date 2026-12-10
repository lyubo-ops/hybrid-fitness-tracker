package com.fitness.tracker.service;

import com.fitness.tracker.calculation.Rounding;
import com.fitness.tracker.dto.response.AnalyticsSummaryResponse;
import com.fitness.tracker.dto.response.ExerciseProgressResponse;
import com.fitness.tracker.dto.response.MuscleGroupDistributionResponse;
import com.fitness.tracker.mapper.AnalyticsMapper;
import com.fitness.tracker.repository.AnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final int ENDURANCE_ZONE = 2;

    private final AnalyticsRepository analyticsRepository;
    private final UserService userService;
    private final ExerciseService exerciseService;
    private final AnalyticsMapper analyticsMapper;

    public AnalyticsSummaryResponse getSummary(Long userId, LocalDate from, LocalDate to) {
        DateRanges.requireValid(from, to);
        userService.ensureUserExists(userId);

        long totalWorkouts = zeroIfNull(analyticsRepository.countWorkouts(userId, from, to));
        double strengthVolume = zeroIfNull(analyticsRepository.sumStrengthVolume(userId, from, to));
        long cardioMinutes = zeroIfNull(analyticsRepository.sumCardioMinutes(userId, from, to));
        long zone2Minutes = zeroIfNull(analyticsRepository.sumCardioMinutesInZone(userId, from, to, ENDURANCE_ZONE));

        return new AnalyticsSummaryResponse(
                userId, from, to, totalWorkouts, Rounding.toTwoDecimals(strengthVolume), cardioMinutes, zone2Minutes);
    }

    public List<MuscleGroupDistributionResponse> getMuscleGroupDistribution(Long userId, LocalDate from, LocalDate to) {
        DateRanges.requireValid(from, to);
        userService.ensureUserExists(userId);
        return analyticsMapper.toDistributionResponses(analyticsRepository.countSetsByMuscleGroup(userId, from, to));
    }

    public List<ExerciseProgressResponse> getExerciseProgress(Long userId, Long exerciseId) {
        userService.ensureUserExists(userId);
        exerciseService.getExerciseEntity(exerciseId);
        return analyticsMapper.toProgressResponses(analyticsRepository.findExerciseProgress(userId, exerciseId));
    }

    private static long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }

    private static double zeroIfNull(Double value) {
        return value == null ? 0.0 : value;
    }
}
