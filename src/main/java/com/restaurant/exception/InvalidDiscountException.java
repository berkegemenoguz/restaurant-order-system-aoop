package com.restaurant.exception;

/**
 * Thrown when a discount policy is created with invalid data, such as a
 * percentage that is not between 0 and 100.
 */
public class InvalidDiscountException extends RestaurantException {

    private static final long serialVersionUID = 1L;

    public InvalidDiscountException(String message) {
        super(message);
    }
}
