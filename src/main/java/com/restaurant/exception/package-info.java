/**
 * The exception hierarchy of the project.
 * <p>
 * Every exception extends {@link com.restaurant.exception.RestaurantException}, which is
 * <b>unchecked</b> (it extends {@link java.lang.RuntimeException}): the errors here are
 * broken business rules or invalid input that the caller can avoid by checking first,
 * so forcing every caller to catch them would only add noise.
 * Payment errors are grouped under {@link com.restaurant.exception.PaymentException},
 * so a caller can catch all payment problems at once.
 * <p>
 * The two base exceptions are abstract and are only used in {@code catch} blocks;
 * the code always throws one of the specific exceptions.
 */
package com.restaurant.exception;
