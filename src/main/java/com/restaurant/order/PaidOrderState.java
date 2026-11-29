package com.restaurant.order;

/**
 * The state of a paid order. A paid order is final: it cannot be changed,
 * paid again or cancelled.
 */
final class PaidOrderState extends ClosedOrderState {

    static final PaidOrderState INSTANCE = new PaidOrderState();

    private PaidOrderState() {
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PAID;
    }
}
