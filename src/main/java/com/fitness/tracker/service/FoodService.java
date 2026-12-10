package com.fitness.tracker.service;

import com.fitness.tracker.dto.response.FoodResponse;
import com.fitness.tracker.entity.Food;
import com.fitness.tracker.entity.enums.FoodCategory;
import com.fitness.tracker.exception.ResourceNotFoundException;
import com.fitness.tracker.mapper.FoodMapper;
import com.fitness.tracker.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read-only access to the built-in catalog of common fitness foods.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FoodService {

    private final FoodRepository foodRepository;
    private final FoodMapper foodMapper;

    public List<FoodResponse> getFoods(FoodCategory category) {
        List<Food> foods = category == null
                ? foodRepository.findAllByOrderByNameAsc()
                : foodRepository.findByCategoryOrderByNameAsc(category);
        return foodMapper.toResponses(foods);
    }

    public FoodResponse getFood(Long foodId) {
        return foodMapper.toResponse(getFoodEntity(foodId));
    }

    public Food getFoodEntity(Long foodId) {
        return foodRepository.findById(foodId)
                .orElseThrow(() -> new ResourceNotFoundException("Food", foodId));
    }
}
