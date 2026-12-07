package com.restaurant.discount;

import com.restaurant.exception.RestaurantException;
import com.restaurant.order.Order;

import java.math.BigDecimal;

/**
 * A rule that decides how much discount an order gets (<b>Strategy</b> pattern).
 * <p>
 * Each policy has its own rule (no discount, a fixed percentage, a discount
 * on one category on a given weekday, ...). The order only depends on this
 * interface, so a new discount rule can be added without changing the order
 * (Open/Closed and Dependency Inversion principles).
 * <p>
 * A policy only calculates the discount amount; it does not change the order.
 * When a rule depends on a date, the order date is used, so the system clock
 * is never read.
 */
public interface DiscountPolicy {

    /**
     * Calculates the discount for the given order.
     *
     * @param order the order to calculate the discount for
     * @return the discount amount, never negative and never {@code null}
     * @throws com.restaurant.exception.InvalidOrderException if the order is {@code null}
     * @throws RestaurantException if the order is not valid for this policy
     */
    BigDecimal discountFor(Order order);
}
