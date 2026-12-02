package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;

import java.math.BigDecimal;

/**
 * The default discount policy: the order pays its full total.
 * <p>
 * Using this policy instead of a {@code null} discount means the code that
 * calculates the total never has to check for a missing policy
 * (<b>Null Object</b> idea).
 */
public final class NoDiscount implements DiscountPolicy {

    /** The only instance; the class has no state. */
    public static final NoDiscount INSTANCE = new NoDiscount();

    private NoDiscount() {
    }

    /**
     * Always returns zero.
     *
     * @throws InvalidOrderException if the order is {@code null}
     */
    @Override
    public BigDecimal discountFor(Order order) {
        if (order == null) {
            throw new InvalidOrderException("Order must not be null");
        }
        return Money.ZERO;
    }
}
