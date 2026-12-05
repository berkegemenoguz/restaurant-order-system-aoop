package com.restaurant.exception;

/**
 * Thrown when a report is asked for with invalid input, such as a missing
 * date or a date range that starts after it ends.
 */
public class InvalidReportException extends RestaurantException {

    public InvalidReportException(String message) {
        super(message);
    }
}
