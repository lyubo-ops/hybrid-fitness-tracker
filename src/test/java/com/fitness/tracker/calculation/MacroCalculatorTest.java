package com.fitness.tracker.calculation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MacroCalculatorTest {

    @Test
    void scalesPer100gValueToPortion() {
        assertThat(MacroCalculator.forPortion(31.0, 200)).isEqualTo(62.0);
    }

    @Test
    void roundsToTwoDecimals() {
        assertThat(MacroCalculator.forPortion(16.9, 45)).isEqualTo(7.61);
    }
}
