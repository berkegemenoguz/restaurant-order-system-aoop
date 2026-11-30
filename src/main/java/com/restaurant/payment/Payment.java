package com.restaurant.payment;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The receipt of a successful payment: which order was paid, how, how much and
 * on which date. A payment is immutable.
 */
public final class Payment {

    private final String orderId;
    private final PaymentType type;
    private final BigDecimal amount;
    private final LocalDate date;

    public Payment(String orderId, PaymentType type, BigDecimal amount, LocalDate date) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidPaymentException("Payment order id must not be blank");
        }
        if (type == null) {
            throw new InvalidPaymentException("Payment type must not be null");
        }
        if (!Money.isPositive(amount)) {
            throw new InvalidPaymentException("Payment amount must be greater than zero, but was " + amount);
        }
        if (date == null) {
            throw new InvalidPaymentException("Payment date must not be null");
        }
        this.orderId = orderId;
        this.type = type;
        this.amount = Money.round(amount);
        this.date = date;
    }

    public String getOrderId() {
        return orderId;
    }

    public PaymentType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }
}
