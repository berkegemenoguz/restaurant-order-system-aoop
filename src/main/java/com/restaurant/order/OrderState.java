package com.restaurant.order;

import com.restaurant.discount.DiscountPolicy;
import com.restaurant.menu.MenuItem;

/**
 * The state of an order (<b>State</b> pattern).
 * <p>
 * {@link Order} delegates every operation that depends on its status to its
 * current state. Each state decides whether the operation is allowed and which
 * state comes next, so {@code Order} has no {@code if (status == ...)} checks.
 */
public interface OrderState {

    void addItem(Order order, MenuItem item, int quantity);

    void removeItem(Order order, String itemId, int quantity);

    void removeLine(Order order, String itemId);

    void applyDiscount(Order order, DiscountPolicy policy);

    void markAsPaid(Order order);

    void cancel(Order order);

    OrderStatus getStatus();
}
