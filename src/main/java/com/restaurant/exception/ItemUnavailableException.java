package com.restaurant.exception;

/**
 * Thrown when ordering a menu item that is on the menu but marked as
 * unavailable at the moment (for example the kitchen has run out of it).
 */
public class ItemUnavailableException extends RestaurantException {

    private static final long serialVersionUID = 1L;

    public ItemUnavailableException(String message) {
        super(message);
    }
}
