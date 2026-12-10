package com.fitness.tracker.calculation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StrengthCalculatorTest {

    @Test
    @DisplayName("Epley 1RM: 100 kg x 5 reps = 116.67 kg")
    void estimatesOneRepMaxWithEpleyFormula() {
        assertThat(StrengthCalculator.estimateOneRepMax(100.0, 5)).isEqualTo(116.67);
    }

    @Test
    void oneRepMaxOfASingleIsSlightlyAboveTheLiftedWeight() {
        assertThat(StrengthCalculator.estimateOneRepMax(150.0, 1)).isEqualTo(155.0);
    }

    @Test
    void volumeIsRepsTimesWeight() {
        assertThat(StrengthCalculator.volume(8, 62.5)).isEqualTo(500.0);
    }

    @Test
    void firstSetEverIsAPersonalRecord() {
        assertThat(StrengthCalculator.isPersonalRecord(null, null, 60.0, 70.0)).isTrue();
    }

    @Test
    void heavierWeightIsAPersonalRecord() {
        assertThat(StrengthCalculator.isPersonalRecord(100.0, 116.67, 102.5, 105.92)).isTrue();
    }

    @Test
    void higherEstimatedOneRepMaxWithSameWeightIsAPersonalRecord() {
        double moreRepsOneRepMax = StrengthCalculator.estimateOneRepMax(100.0, 8);

        assertThat(StrengthCalculator.isPersonalRecord(100.0, 116.67, 100.0, moreRepsOneRepMax)).isTrue();
    }

    @Test
    @DisplayName("Repeating the exact same set is not a PR (no rounding false positives)")
    void repeatingTheSameSetIsNotAPersonalRecord() {
        double unroundedPreviousBest = 100.0 * (1 + 5 / 30.0);
        double sameSetOneRepMax = StrengthCalculator.estimateOneRepMax(100.0, 5);

        assertThat(StrengthCalculator.isPersonalRecord(100.0, unroundedPreviousBest, 100.0, sameSetOneRepMax))
                .isFalse();
    }

    @Test
    void weakerSetIsNotAPersonalRecord() {
        assertThat(StrengthCalculator.isPersonalRecord(100.0, 116.67, 80.0, 93.33)).isFalse();
    }
}
