package com.fitness.tracker.repository;

import com.fitness.tracker.entity.Food;
import com.fitness.tracker.entity.enums.FoodCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findAllByOrderByNameAsc();

    List<Food> findByCategoryOrderByNameAsc(FoodCategory category);
}
