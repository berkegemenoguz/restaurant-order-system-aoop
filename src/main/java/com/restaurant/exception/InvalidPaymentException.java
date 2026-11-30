package com.restaurant.exception;

/**
 * Thrown when a payment is created with invalid input, such as a missing date,
 * a non-positive amount or invalid card or voucher data.
 */
public class InvalidPaymentException extends PaymentException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}
