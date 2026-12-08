package com.restaurant.exception;

/**
 * Thrown when the order total is above the available credit card limit.
 */
public class CardLimitExceededException extends PaymentException {

    private static final long serialVersionUID = 1L;

    public CardLimitExceededException(String message) {
        super(message);
    }
}
