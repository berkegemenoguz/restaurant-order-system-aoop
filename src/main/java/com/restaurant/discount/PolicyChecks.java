package com.restaurant.discount;

import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;

import java.math.BigDecimal;

/**
 * Checks that every discount policy does in the same way, so that all
 * policies report a missing order or a wrong discount with the same exception
 * and message.
 */
final class PolicyChecks {

    private PolicyChecks() {
    }

    /**
     * Returns the order when it is given.
     *
     * @throws InvalidOrderException if the order is null
     */
    static Order requireOrder(Order order) {
        if (order == null) {
            throw new InvalidOrderException("Order must not be null");
        }
        return order;
    }

    /**
     * Returns the discount when it is given and not negative. A composite policy
     * uses this for the discount of each of its parts, so a part is refused in
     * the same way as {@code Order} refuses its own policy.
     *
     * @throws InvalidDiscountException if the discount is null or negative
     */
    static BigDecimal requireValidDiscount(BigDecimal discount) {
        if (discount == null || discount.signum() < 0) {
            throw new InvalidDiscountException(
                    "Discount must not be missing or negative, but was " + discount);
        }
        return discount;
    }
}
