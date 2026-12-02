package com.restaurant.order;

import com.restaurant.discount.DiscountPolicy;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.menu.MenuItem;

/**
 * The state of a new order: items can be added and removed, a discount can be
 * applied, and the order can be paid (if it is not empty) or cancelled.
 */
final class OpenOrderState implements OrderState {

    static final OpenOrderState INSTANCE = new OpenOrderState();

    private OpenOrderState() {
    }

    @Override
    public void addItem(Order order, MenuItem item, int quantity) {
        order.doAddItem(item, quantity);
    }

    @Override
    public void removeItem(Order order, String itemId, int quantity) {
        order.doRemoveItem(itemId, quantity);
    }

    @Override
    public void removeLine(Order order, String itemId) {
        order.doRemoveLine(itemId);
    }

    @Override
    public void applyDiscount(Order order, DiscountPolicy policy) {
        order.doApplyDiscount(policy);
    }

    @Override
    public void markAsPaid(Order order) {
        if (order.isEmpty()) {
            throw new EmptyOrderException("Order " + order.getId() + " has no items and cannot be paid");
        }
        order.changeState(PaidOrderState.INSTANCE);
    }

    @Override
    public void cancel(Order order) {
        order.changeState(CancelledOrderState.INSTANCE);
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.OPEN;
    }
}
