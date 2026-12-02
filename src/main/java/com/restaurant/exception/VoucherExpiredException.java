package com.restaurant.exception;

/**
 * Thrown when a meal voucher is used after its expiry date.
 */
public class VoucherExpiredException extends PaymentException {

    public VoucherExpiredException(String message) {
        super(message);
    }
}
