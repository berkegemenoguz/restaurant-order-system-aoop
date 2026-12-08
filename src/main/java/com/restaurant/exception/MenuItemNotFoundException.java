package com.restaurant.exception;

/**
 * Thrown when a menu item with the requested id does not exist on the menu.
 */
public class MenuItemNotFoundException extends RestaurantException {

    private static final long serialVersionUID = 1L;

    public MenuItemNotFoundException(String message) {
        super(message);
    }
}
