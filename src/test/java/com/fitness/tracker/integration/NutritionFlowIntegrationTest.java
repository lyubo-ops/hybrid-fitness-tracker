package com.fitness.tracker.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Food diary: pick foods from the seeded catalog, enter grams, get daily macro totals.
 */
class NutritionFlowIntegrationTest extends ApiTestSupport {

    @Test
    void dailyTotalsSumTheMacrosOfAllLoggedPortions() throws Exception {
        long userId = createUser(null);
        LocalDate today = LocalDate.now();
        long chickenId = findFoodId("Chicken breast (cooked)");
        long riceId = findFoodId("White rice (cooked)");

        JsonNode chicken = postJson("/api/nutrition/entries", Map.of(
                "userId", userId,
                "foodId", chickenId,
                "grams", 200,
                "mealType", "LUNCH"), HttpStatus.CREATED);
        assertThat(chicken.get("proteinG").asDouble()).isEqualTo(62.0);
        assertThat(chicken.get("calories").asDouble()).isEqualTo(330.0);

        postJson("/api/nutrition/entries", Map.of(
                "userId", userId,
                "foodId", riceId,
                "grams", 150,
                "mealType", "LUNCH",
                "date", today.toString()), HttpStatus.CREATED);

        JsonNode daily = getJson("/api/nutrition/daily?userId=" + userId + "&date=" + today);
        assertThat(daily.get("entries")).hasSize(2);
        assertThat(daily.at("/totals/calories").asDouble()).isEqualTo(525.0);
        assertThat(daily.at("/totals/proteinG").asDouble()).isEqualTo(66.05);
        assertThat(daily.at("/totals/carbsG").asDouble()).isEqualTo(42.3);
        assertThat(daily.at("/totals/fatG").asDouble()).isEqualTo(7.65);
    }

    @Test
    void emptyDayHasZeroTotals() throws Exception {
        long userId = createUser(null);

        JsonNode daily = getJson("/api/nutrition/daily?userId=" + userId);

        assertThat(daily.get("entries")).isEmpty();
        assertThat(daily.at("/totals/calories").asDouble()).isZero();
    }

    @Test
    void foodCatalogCanBeFilteredByCategory() throws Exception {
        JsonNode proteins = getJson("/api/foods?category=PROTEIN");

        assertThat(proteins).isNotEmpty();
        assertThat(proteins).allSatisfy(food -> assertThat(food.get("category").asText()).isEqualTo("PROTEIN"));
    }

    private long findFoodId(String name) throws Exception {
        JsonNode foods = getJson("/api/foods");
        return StreamSupport.stream(foods.spliterator(), false)
                .filter(food -> food.get("name").asText().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Food not seeded: " + name))
                .get("id").asLong();
    }
}
