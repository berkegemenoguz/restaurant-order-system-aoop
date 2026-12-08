package com.restaurant.exception;

/**
 * Thrown when an order without any items is paid.
 */
public class EmptyOrderException extends RestaurantException {

    private static final long serialVersionUID = 1L;

    public EmptyOrderException(String message) {
        super(message);
    }
}
