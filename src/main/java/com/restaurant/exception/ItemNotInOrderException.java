package com.restaurant.exception;

/**
 * Thrown when removing an item that is not part of the order.
 */
public class ItemNotInOrderException extends RestaurantException {

    private static final long serialVersionUID = 1L;

    public ItemNotInOrderException(String message) {
        super(message);
    }
}
