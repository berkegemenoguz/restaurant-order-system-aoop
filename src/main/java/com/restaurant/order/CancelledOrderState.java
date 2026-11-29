package com.restaurant.order;

/**
 * The state of a cancelled order. A cancelled order is final: it cannot be
 * changed, paid or cancelled again.
 */
final class CancelledOrderState extends ClosedOrderState {

    static final CancelledOrderState INSTANCE = new CancelledOrderState();

    private CancelledOrderState() {
    }

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }
}
