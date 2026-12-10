package com.fitness.tracker.calculation;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Rounding {

    private Rounding() {
    }

    public static double toTwoDecimals(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
