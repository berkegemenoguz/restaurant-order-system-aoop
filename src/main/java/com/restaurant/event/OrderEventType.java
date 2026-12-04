package com.restaurant.event;

/**
 * The things that can happen to an order and that other parts of the system
 * may want to know about.
 */
public enum OrderEventType {

    /** The order was paid; the amount of the event is the paid total. */
    ORDER_PAID,

    /** The order was cancelled; the amount of the event is the total it had. */
    ORDER_CANCELLED
}
