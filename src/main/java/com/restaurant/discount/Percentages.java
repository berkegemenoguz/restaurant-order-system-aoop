package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidDiscountException;

import java.math.BigDecimal;

/**
 * Shared percentage rules of the discount policies, so that every policy
 * validates and rounds a percentage in the same way.
 */
final class Percentages {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private Percentages() {
    }

    /**
     * Checks that the percentage is greater than 0 and at most 100.
     *
     * @return the same percentage
     * @throws InvalidDiscountException if the percentage is missing or out of range
     */
    static BigDecimal requireValid(BigDecimal percentage) {
        if (percentage == null) {
            throw new InvalidDiscountException("Discount percentage must not be null");
        }
        if (percentage.signum() <= 0 || percentage.compareTo(HUNDRED) > 0) {
            throw new InvalidDiscountException(
                    "Discount percentage must be greater than 0 and at most 100, but was " + percentage);
        }
        return percentage;
    }

    /**
     * Returns the given percentage of an amount, rounded with {@link Money#round}.
     */
    static BigDecimal of(BigDecimal amount, BigDecimal percentage) {
        return Money.round(amount.multiply(percentage).divide(HUNDRED));
    }
}
