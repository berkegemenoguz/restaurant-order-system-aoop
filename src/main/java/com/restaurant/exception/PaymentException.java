package com.restaurant.exception;

/**
 * Base exception for every payment failure.
 * <p>
 * The class is abstract: a caller can catch it to handle every payment problem
 * at once, but a payment always fails with a specific subclass.
 */
public abstract class PaymentException extends RestaurantException {

    private static final long serialVersionUID = 1L;

    protected PaymentException(String message) {
        super(message);
    }
}
