package com.restaurant.exception;

/**
 * Thrown when a payment method may not be used for an order, such as a meal
 * voucher for an order that contains alcoholic drinks.
 */
public class PaymentNotAllowedException extends PaymentException {

    private static final long serialVersionUID = 1L;

    public PaymentNotAllowedException(String message) {
        super(message);
    }
}
