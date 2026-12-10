package com.fitness.tracker.calculation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CardioCalculatorTest {

    @ParameterizedTest(name = "avg {0} bpm of max 200 -> zone {1}")
    @CsvSource({
            "100, 1",
            "119, 1",
            "120, 2",
            "130, 2",
            "139, 2",
            "140, 3",
            "159, 3",
            "160, 4",
            "179, 4",
            "180, 5",
            "200, 5"
    })
    void mapsPercentOfMaxHeartRateToZone(int averageHeartRate, int expectedZone) {
        assertThat(CardioCalculator.heartRateZone(averageHeartRate, 200)).isEqualTo(expectedZone);
    }

    @Test
    void rejectsNonPositiveMaxHeartRate() {
        assertThatThrownBy(() -> CardioCalculator.heartRateZone(120, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void paceIsMinutesPerKilometre() {
        assertThat(CardioCalculator.paceMinPerKm(30, 6.0)).isEqualTo(5.0);
    }

    @Test
    void paceIsNullWithoutDistance() {
        assertThat(CardioCalculator.paceMinPerKm(30, null)).isNull();
        assertThat(CardioCalculator.paceMinPerKm(30, 0.0)).isNull();
    }

    @Test
    void averageSpeedIsKilometresPerHour() {
        assertThat(CardioCalculator.averageSpeedKmh(30, 5.0)).isEqualTo(10.0);
    }
}
