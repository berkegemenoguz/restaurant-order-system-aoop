package com.restaurant.event;

/**
 * Observer of order events. Any part of the system that wants to react when an
 * order is paid or cancelled (a sales report, a kitchen screen, a loyalty
 * program, ...) implements this interface and subscribes to an
 * {@link OrderEventPublisher}; the code that publishes the events does not
 * need to know these classes (Observer pattern, Open/Closed principle).
 */
@FunctionalInterface
public interface OrderEventListener {

    /**
     * Called after something happened to an order.
     *
     * @param event what happened, never null
     */
    void onOrderEvent(OrderEvent event);
}
