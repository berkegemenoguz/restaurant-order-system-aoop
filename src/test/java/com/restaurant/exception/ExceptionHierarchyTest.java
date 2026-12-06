package com.restaurant.exception;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExceptionHierarchyTest {

    @Test
    void baseExceptionIsUnchecked() {
        assertTrue(RuntimeException.class.isAssignableFrom(RestaurantException.class));
    }

    @Test
    void baseExceptionsAreAbstract() {
        assertTrue(Modifier.isAbstract(RestaurantException.class.getModifiers()));
        assertTrue(Modifier.isAbstract(PaymentException.class.getModifiers()));
    }

    @Test
    void baseExceptionKeepsMessageAndCause() {
        IllegalStateException cause = new IllegalStateException("root");
        RestaurantException ex = new RestaurantException("failed", cause) {
        };
        assertEquals("failed", ex.getMessage());
        assertEquals(cause, ex.getCause());
    }

    @Test
    void domainExceptionsExtendBaseException() {
        assertInstanceOf(RestaurantException.class, new MenuItemNotFoundException("m"));
        assertInstanceOf(RestaurantException.class, new DuplicateMenuItemException("m"));
        assertInstanceOf(RestaurantException.class, new InvalidMenuItemException("m"));
        assertInstanceOf(RestaurantException.class, new InvalidQuantityException("m"));
        assertInstanceOf(RestaurantException.class, new OrderNotFoundException("m"));
        assertInstanceOf(RestaurantException.class, new ItemNotInOrderException("m"));
        assertInstanceOf(RestaurantException.class, new ItemUnavailableException("m"));
        assertInstanceOf(RestaurantException.class, new InvalidReportException("m"));
        assertInstanceOf(RestaurantException.class, new InvalidOrderStateException("m"));
        assertInstanceOf(RestaurantException.class, new EmptyOrderException("m"));
        assertTrue(RestaurantException.class.isAssignableFrom(PaymentException.class));
        assertInstanceOf(RestaurantException.class, new InvalidCustomerException("m"));
        assertInstanceOf(RestaurantException.class, new InvalidOrderException("m"));
        assertInstanceOf(RestaurantException.class, new AgeRestrictionException("m"));
        assertInstanceOf(RestaurantException.class, new InvalidDiscountException("m"));
    }

    @Test
    void paymentExceptionsExtendPaymentException() {
        assertInstanceOf(PaymentException.class, new InsufficientPaymentException("m"));
        assertInstanceOf(PaymentException.class, new CardExpiredException("m"));
        assertInstanceOf(PaymentException.class, new CardLimitExceededException("m"));
        assertInstanceOf(PaymentException.class, new InvalidPaymentException("m"));
        assertInstanceOf(PaymentException.class, new VoucherExpiredException("m"));
        assertInstanceOf(PaymentException.class, new PaymentNotAllowedException("m"));
    }
}
