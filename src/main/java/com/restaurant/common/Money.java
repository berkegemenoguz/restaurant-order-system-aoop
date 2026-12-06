package com.restaurant.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Helper for money amounts. Every amount in the project is a {@link BigDecimal}
 * with 2 decimals, rounded half up. Keeping the rounding rule in one place
 * means prices, totals and payments are always rounded the same way.
 */
public final class Money {

    /** Number of decimals of every money amount. */
    public static final int SCALE = 2;

    /** Rounding rule of every money amount. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    /** Zero with 2 decimals. */
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, ROUNDING);

    private Money() {
    }

    /**
     * Rounds an amount to 2 decimals, half up.
     * <p>
     * Every caller checks its amounts before rounding them, so a missing amount
     * is a programming error and is reported with a {@link NullPointerException}.
     *
     * @throws NullPointerException if the amount is null
     */
    public static BigDecimal round(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount to round must not be null");
        return amount.setScale(SCALE, ROUNDING);
    }

    /**
     * Returns whether the amount is greater than zero.
     */
    public static boolean isPositive(BigDecimal amount) {
        return amount != null && amount.signum() > 0;
    }
}
