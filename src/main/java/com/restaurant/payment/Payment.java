package com.restaurant.payment;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The receipt of a successful payment: which order was paid, how, how much,
 * on which date and how much change was given back. A payment is immutable.
 */
public final class Payment {

    private final String orderId;
    private final PaymentType type;
    private final BigDecimal amount;
    private final LocalDate date;
    private final BigDecimal change;

    /**
     * Creates a payment without change.
     */
    public Payment(String orderId, PaymentType type, BigDecimal amount, LocalDate date) {
        this(orderId, type, amount, date, Money.ZERO);
    }

    /**
     * Creates a payment with the change given back to the customer.
     *
     * @throws InvalidPaymentException if any value is missing, the amount is not
     *                                 positive or the change is negative
     */
    public Payment(String orderId, PaymentType type, BigDecimal amount, LocalDate date, BigDecimal change) {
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
        if (change == null || change.signum() < 0) {
            throw new InvalidPaymentException("Payment change must not be negative, but was " + change);
        }
        this.orderId = orderId;
        this.type = type;
        this.amount = Money.round(amount);
        this.date = date;
        this.change = Money.round(change);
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

    public BigDecimal getChange() {
        return change;
    }
}
