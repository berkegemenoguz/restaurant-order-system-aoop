package com.restaurant.exception;

/**
 * Thrown when a meal voucher is used after its expiry date.
 */
public class VoucherExpiredException extends PaymentException {

    private static final long serialVersionUID = 1L;

    public VoucherExpiredException(String message) {
        super(message);
    }
}
