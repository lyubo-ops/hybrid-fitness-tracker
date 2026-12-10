package com.fitness.tracker.service;

import com.fitness.tracker.dto.request.FoodLogEntryRequest;
import com.fitness.tracker.dto.response.DailyNutritionResponse;
import com.fitness.tracker.dto.response.FoodLogEntryResponse;
import com.fitness.tracker.entity.FoodLogEntry;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.NutritionMapper;
import com.fitness.tracker.repository.FoodLogEntryRepository;
import com.fitness.tracker.repository.projection.MacroTotals;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Daily food diary: the user picks a food from the catalog, enters the grams eaten,
 * and the service tracks calories, protein, carbs and fat.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NutritionService {

    private final FoodLogEntryRepository foodLogEntryRepository;
    private final UserService userService;
    private final FoodService foodService;
    private final NutritionMapper nutritionMapper;
    private final Clock clock;

    @Transactional
    public FoodLogEntryResponse logFood(FoodLogEntryRequest request) {
        FoodLogEntry entry = nutritionMapper.toEntity(request);
        entry.setUser(userService.getUserEntity(request.userId()));
        entry.setFood(foodService.getFoodEntity(request.foodId()));
        entry.setDate(request.date() != null ? request.date() : LocalDate.now(clock));
        return nutritionMapper.toEntryResponse(foodLogEntryRepository.save(entry));
    }

    @Transactional
    public void deleteEntry(Long entryId) {
        FoodLogEntry entry = foodLogEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("Food log entry", entryId));
        foodLogEntryRepository.delete(entry);
    }

    public DailyNutritionResponse getDailySummary(Long userId, LocalDate date) {
        userService.ensureUserExists(userId);
        LocalDate day = date != null ? date : LocalDate.now(clock);

        List<FoodLogEntry> entries = foodLogEntryRepository.findByUserIdAndDateOrderByIdAsc(userId, day);
        MacroTotals totals = foodLogEntryRepository.sumMacrosForDay(userId, day);

        return new DailyNutritionResponse(
                userId,
                day,
                nutritionMapper.toTotalsResponse(totals),
                nutritionMapper.toEntryResponses(entries));
    }
}
