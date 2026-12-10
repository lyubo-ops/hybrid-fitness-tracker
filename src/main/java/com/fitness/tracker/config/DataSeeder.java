package com.fitness.tracker.config;

import com.fitness.tracker.entity.Exercise;
import com.fitness.tracker.entity.Food;
import com.fitness.tracker.entity.MuscleGroup;
import com.fitness.tracker.entity.enums.Equipment;
import com.fitness.tracker.entity.enums.FoodCategory;
import com.fitness.tracker.repository.ExerciseRepository;
import com.fitness.tracker.repository.FoodRepository;
import com.fitness.tracker.repository.MuscleGroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.fitness.tracker.entity.enums.FoodCategory.CARBOHYDRATE;
import static com.fitness.tracker.entity.enums.FoodCategory.DAIRY;
import static com.fitness.tracker.entity.enums.FoodCategory.FAT;
import static com.fitness.tracker.entity.enums.FoodCategory.FRUIT;
import static com.fitness.tracker.entity.enums.FoodCategory.PROTEIN;
import static com.fitness.tracker.entity.enums.FoodCategory.SUPPLEMENT;
import static com.fitness.tracker.entity.enums.FoodCategory.VEGETABLE;

/**
 * Seeds reference data (muscle groups, a starter exercise catalog and the food catalog)
 * on an empty database. Running it again is a no-op.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final List<String> MUSCLE_GROUPS = List.of(
            "CHEST", "BACK", "QUADS", "HAMSTRINGS", "SHOULDERS", "BICEPS", "TRICEPS", "CORE");

    private static final List<ExerciseSeed> EXERCISES = List.of(
            new ExerciseSeed("Barbell Bench Press", Equipment.BARBELL, List.of("CHEST", "TRICEPS", "SHOULDERS")),
            new ExerciseSeed("Barbell Back Squat", Equipment.BARBELL, List.of("QUADS", "HAMSTRINGS", "CORE")),
            new ExerciseSeed("Conventional Deadlift", Equipment.BARBELL, List.of("BACK", "HAMSTRINGS", "CORE")),
            new ExerciseSeed("Overhead Press", Equipment.BARBELL, List.of("SHOULDERS", "TRICEPS")),
            new ExerciseSeed("Pull-up", Equipment.BODYWEIGHT, List.of("BACK", "BICEPS")),
            new ExerciseSeed("Dumbbell Curl", Equipment.DUMBBELL, List.of("BICEPS")),
            new ExerciseSeed("Cable Triceps Pushdown", Equipment.CABLE, List.of("TRICEPS")),
            new ExerciseSeed("Leg Press", Equipment.MACHINE, List.of("QUADS")));

    /** Values per 100 g: calories, protein, carbs, fat. */
    private static final List<FoodSeed> FOODS = List.of(
            new FoodSeed("Chicken breast (cooked)", PROTEIN, 165, 31.0, 0.0, 3.6),
            new FoodSeed("Turkey breast (cooked)", PROTEIN, 135, 30.0, 0.0, 1.0),
            new FoodSeed("Lean ground beef 5% (raw)", PROTEIN, 137, 21.4, 0.0, 5.0),
            new FoodSeed("Salmon (raw)", PROTEIN, 208, 20.0, 0.0, 13.0),
            new FoodSeed("Tuna in water (canned)", PROTEIN, 116, 25.5, 0.0, 0.8),
            new FoodSeed("Whole egg", PROTEIN, 143, 12.6, 0.7, 9.5),
            new FoodSeed("Egg white", PROTEIN, 52, 10.9, 0.7, 0.2),
            new FoodSeed("Tofu (firm)", PROTEIN, 144, 15.8, 2.8, 8.7),
            new FoodSeed("Greek yogurt 0%", DAIRY, 59, 10.3, 3.6, 0.4),
            new FoodSeed("Cottage cheese (low fat)", DAIRY, 72, 12.4, 2.7, 1.0),
            new FoodSeed("Milk 1.5%", DAIRY, 46, 3.4, 4.8, 1.5),
            new FoodSeed("Whey protein powder", SUPPLEMENT, 400, 80.0, 8.0, 6.0),
            new FoodSeed("Rolled oats", CARBOHYDRATE, 389, 16.9, 66.3, 6.9),
            new FoodSeed("White rice (cooked)", CARBOHYDRATE, 130, 2.7, 28.2, 0.3),
            new FoodSeed("Brown rice (cooked)", CARBOHYDRATE, 123, 2.7, 25.6, 1.0),
            new FoodSeed("Sweet potato (baked)", CARBOHYDRATE, 90, 2.0, 20.7, 0.2),
            new FoodSeed("Potato (boiled)", CARBOHYDRATE, 87, 1.9, 20.1, 0.1),
            new FoodSeed("Whole wheat pasta (cooked)", CARBOHYDRATE, 149, 5.8, 30.0, 1.7),
            new FoodSeed("Quinoa (cooked)", CARBOHYDRATE, 120, 4.4, 21.3, 1.9),
            new FoodSeed("Whole grain bread", CARBOHYDRATE, 247, 13.0, 41.0, 3.4),
            new FoodSeed("Lentils (cooked)", CARBOHYDRATE, 116, 9.0, 20.1, 0.4),
            new FoodSeed("Banana", FRUIT, 89, 1.1, 22.8, 0.3),
            new FoodSeed("Apple", FRUIT, 52, 0.3, 13.8, 0.2),
            new FoodSeed("Blueberries", FRUIT, 57, 0.7, 14.5, 0.3),
            new FoodSeed("Broccoli", VEGETABLE, 34, 2.8, 6.6, 0.4),
            new FoodSeed("Spinach", VEGETABLE, 23, 2.9, 3.6, 0.4),
            new FoodSeed("Avocado", FAT, 160, 2.0, 8.5, 14.7),
            new FoodSeed("Almonds", FAT, 579, 21.2, 21.6, 49.9),
            new FoodSeed("Peanut butter", FAT, 588, 25.1, 20.0, 50.4),
            new FoodSeed("Olive oil", FAT, 884, 0.0, 0.0, 100.0));

    private final MuscleGroupRepository muscleGroupRepository;
    private final ExerciseRepository exerciseRepository;
    private final FoodRepository foodRepository;

    @Override
    @Transactional
    public void run(String... args) {
        seedMuscleGroupsAndExercises();
        seedFoods();
    }

    private void seedMuscleGroupsAndExercises() {
        if (muscleGroupRepository.count() > 0) {
            return;
        }
        List<MuscleGroup> muscleGroups = muscleGroupRepository.saveAll(
                MUSCLE_GROUPS.stream().map(MuscleGroup::new).toList());
        Map<String, MuscleGroup> byName = muscleGroups.stream()
                .collect(Collectors.toMap(MuscleGroup::getName, Function.identity()));

        exerciseRepository.saveAll(EXERCISES.stream().map(seed -> seed.toEntity(byName)).toList());
        log.info("Seeded {} muscle groups and {} exercises", muscleGroups.size(), EXERCISES.size());
    }

    private void seedFoods() {
        if (foodRepository.count() > 0) {
            return;
        }
        foodRepository.saveAll(FOODS.stream().map(FoodSeed::toEntity).toList());
        log.info("Seeded {} foods", FOODS.size());
    }

    private record ExerciseSeed(String name, Equipment equipment, List<String> muscleGroups) {

        Exercise toEntity(Map<String, MuscleGroup> muscleGroupsByName) {
            Exercise exercise = new Exercise();
            exercise.setName(name);
            exercise.setEquipment(equipment);
            exercise.replaceMuscleGroups(muscleGroups.stream().map(muscleGroupsByName::get).toList());
            return exercise;
        }
    }

    private record FoodSeed(String name, FoodCategory category,
                            double calories, double protein, double carbs, double fat) {

        Food toEntity() {
            Food food = new Food();
            food.setName(name);
            food.setCategory(category);
            food.setCaloriesPer100g(calories);
            food.setProteinPer100g(protein);
            food.setCarbsPer100g(carbs);
            food.setFatPer100g(fat);
            return food;
        }
    }
}
