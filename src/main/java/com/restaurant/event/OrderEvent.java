package com.restaurant.event;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidOrderException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Something that happened to an order: which order, what happened, on which
 * date and for which amount. An event is immutable, so a listener cannot
 * change what other listeners receive.
 */
public final class OrderEvent {

    private final String orderId;
    private final OrderEventType type;
    private final LocalDate date;
    private final BigDecimal amount;

    /**
     * @param orderId the id of the order
     * @param type    what happened to the order
     * @param date    the day it happened; the system clock is never read
     * @param amount  the order total at that moment, zero or more
     * @throws InvalidOrderException if a value is missing or the amount is negative
     */
    public OrderEvent(String orderId, OrderEventType type, LocalDate date, BigDecimal amount) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("Event order id must not be blank");
        }
        if (type == null) {
            throw new InvalidOrderException("Event type must not be null");
        }
        if (date == null) {
            throw new InvalidOrderException("Event date must not be null");
        }
        if (amount == null || amount.signum() < 0) {
            throw new InvalidOrderException("Event amount must not be negative, but was " + amount);
        }
        this.orderId = orderId;
        this.type = type;
        this.date = date;
        this.amount = Money.round(amount);
    }

    public String getOrderId() {
        return orderId;
    }

    public OrderEventType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
