package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;

import java.math.BigDecimal;

/**
 * A discount of a fixed percentage on the whole order, for example 10%.
 * <p>
 * The percentage must be greater than 0 and at most 100. The discount is
 * rounded to 2 decimals with the rounding rule of {@link Money}.
 */
public final class PercentageDiscount implements DiscountPolicy {

    private final BigDecimal percentage;

    /**
     * Creates a discount of the given percentage, for example {@code 10} for 10%.
     *
     * @param percentage the discount percentage, greater than 0 and at most 100
     * @throws InvalidDiscountException if the percentage is missing or out of range
     */
    public PercentageDiscount(BigDecimal percentage) {
        this.percentage = Percentages.requireValid(percentage);
    }

    /**
     * Returns the percentage of the order subtotal.
     *
     * @param order the order to calculate the discount for
     * @return the discount, rounded to 2 decimals; zero for an empty order
     * @throws InvalidOrderException if the order is {@code null}
     */
    @Override
    public BigDecimal discountFor(Order order) {
        PolicyChecks.requireOrder(order);
        return Percentages.of(order.getSubtotal(), percentage);
    }

    /**
     * Returns the discount percentage.
     *
     * @return the percentage, for example {@code 10} for 10%
     */
    public BigDecimal getPercentage() {
        return percentage;
    }
}
