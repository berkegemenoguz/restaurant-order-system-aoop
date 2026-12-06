package com.restaurant.discount;

import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;

/**
 * Checks that every discount policy does in the same way, so that all
 * policies report a missing order with the same exception and message.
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
}
