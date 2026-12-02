package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;
import com.restaurant.order.OrderLine;

import java.math.BigDecimal;

/**
 * A discount of a fixed percentage on the whole order, for example 10%.
 * <p>
 * The percentage must be greater than 0 and at most 100. The discount is
 * rounded to 2 decimals with the rounding rule of {@link Money}.
 */
public final class PercentageDiscount implements DiscountPolicy {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final BigDecimal percentage;

    /**
     * @param percentage the discount percentage, greater than 0 and at most 100
     * @throws InvalidDiscountException if the percentage is missing or out of range
     */
    public PercentageDiscount(BigDecimal percentage) {
        if (percentage == null) {
            throw new InvalidDiscountException("Discount percentage must not be null");
        }
        if (percentage.signum() <= 0 || percentage.compareTo(HUNDRED) > 0) {
            throw new InvalidDiscountException(
                    "Discount percentage must be greater than 0 and at most 100, but was " + percentage);
        }
        this.percentage = percentage;
    }

    /**
     * Returns the percentage of the order subtotal.
     *
     * @throws InvalidOrderException if the order is {@code null}
     */
    @Override
    public BigDecimal discountFor(Order order) {
        if (order == null) {
            throw new InvalidOrderException("Order must not be null");
        }
        BigDecimal subtotal = order.getLines().stream()
                .map(OrderLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Money.round(subtotal.multiply(percentage).divide(HUNDRED));
    }

    public BigDecimal getPercentage() {
        return percentage;
    }
}
