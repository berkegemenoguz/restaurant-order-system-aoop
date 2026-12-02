package com.restaurant.order;

import com.restaurant.discount.DiscountPolicy;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.menu.MenuItem;

/**
 * Base class of the final states (paid, cancelled): an order in such a state
 * cannot be changed anymore, so every operation throws
 * {@link InvalidOrderStateException}.
 */
abstract class ClosedOrderState implements OrderState {

    @Override
    public void addItem(Order order, MenuItem item, int quantity) {
        throw rejected(order, "add an item to");
    }

    @Override
    public void removeItem(Order order, String itemId, int quantity) {
        throw rejected(order, "remove an item from");
    }

    @Override
    public void removeLine(Order order, String itemId) {
        throw rejected(order, "remove an item from");
    }

    @Override
    public void applyDiscount(Order order, DiscountPolicy policy) {
        throw rejected(order, "apply a discount to");
    }

    @Override
    public void markAsPaid(Order order) {
        throw rejected(order, "pay");
    }

    @Override
    public void cancel(Order order) {
        throw rejected(order, "cancel");
    }

    private InvalidOrderStateException rejected(Order order, String action) {
        return new InvalidOrderStateException("Cannot " + action + " order " + order.getId()
                + " because it is " + getStatus());
    }
}
