package com.restaurant.exception;

/**
 * Thrown when a payment is created with invalid input, such as a missing date,
 * a non-positive amount or invalid card or voucher data.
 */
public class InvalidPaymentException extends PaymentException {

    private static final long serialVersionUID = 1L;

    public InvalidPaymentException(String message) {
        super(message);
    }
}
