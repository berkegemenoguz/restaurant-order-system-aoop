package com.restaurant.event;

import com.restaurant.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderEventTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    // --- success ---

    @Test
    void eventKeepsItsValues() {
        OrderEvent event = new OrderEvent("O-1", OrderEventType.ORDER_PAID, DATE, new BigDecimal("450.00"));
        assertEquals("O-1", event.getOrderId());
        assertEquals(OrderEventType.ORDER_PAID, event.getType());
        assertEquals(DATE, event.getDate());
        assertEquals(new BigDecimal("450.00"), event.getAmount());
    }

    @Test
    void amountIsRoundedToTwoDecimals() {
        OrderEvent event = new OrderEvent("O-1", OrderEventType.ORDER_PAID, DATE, new BigDecimal("10.005"));
        assertEquals(new BigDecimal("10.01"), event.getAmount());
    }

    @Test
    void zeroAmountIsAllowedForAnEmptyCancelledOrder() {
        OrderEvent event = new OrderEvent("O-1", OrderEventType.ORDER_CANCELLED, DATE, BigDecimal.ZERO);
        assertEquals(new BigDecimal("0.00"), event.getAmount());
    }

    @Test
    void thereAreTwoEventTypes() {
        assertEquals(2, OrderEventType.values().length);
        assertEquals(OrderEventType.ORDER_CANCELLED, OrderEventType.valueOf("ORDER_CANCELLED"));
    }

    // --- failure ---

    @Test
    void blankOrderIdThrowsInvalidOrderException() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> new OrderEvent(" ", OrderEventType.ORDER_PAID, DATE, BigDecimal.TEN));
        assertEquals("Event order id must not be blank", e.getMessage());
    }

    @Test
    void nullOrderIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class,
                () -> new OrderEvent(null, OrderEventType.ORDER_PAID, DATE, BigDecimal.TEN));
    }

    @Test
    void nullTypeThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> new OrderEvent("O-1", null, DATE, BigDecimal.TEN));
    }

    @Test
    void nullDateThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class,
                () -> new OrderEvent("O-1", OrderEventType.ORDER_PAID, null, BigDecimal.TEN));
    }

    @Test
    void nullAmountThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class,
                () -> new OrderEvent("O-1", OrderEventType.ORDER_PAID, DATE, null));
    }

    @Test
    void negativeAmountThrowsInvalidOrderException() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> new OrderEvent("O-1", OrderEventType.ORDER_PAID, DATE, new BigDecimal("-1")));
        assertEquals("Event amount must not be negative, but was -1", e.getMessage());
    }
}
