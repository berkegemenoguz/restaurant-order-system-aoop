package com.restaurant.exception;

/**
 * Base exception of the restaurant ordering domain.
 * <p>
 * Every business rule violation in this project is reported with a subclass of
 * this exception. It is unchecked because the caller cannot usually recover from
 * a broken business rule at the call site; the message explains what went wrong.
 * <p>
 * The class is abstract: callers may catch it to handle every domain error at
 * once, but the code always throws a specific subclass, so the type alone
 * already tells which rule was broken.
 */
public abstract class RestaurantException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected RestaurantException(String message) {
        super(message);
    }

    protected RestaurantException(String message, Throwable cause) {
        super(message, cause);
    }
}
