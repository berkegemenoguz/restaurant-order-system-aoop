package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.burger;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the order life cycle: OPEN -> PAID and OPEN -> CANCELLED,
 * and that a paid or cancelled order cannot be changed.
 */
class OrderStateTest {

    private static final LocalDate ORDER_DATE = LocalDate.of(2026, 11, 29);

    private final Customer customer = ayse();
    private final MenuItem burger = burger();
    private final MenuItem pizza = new Food("F-2", "Pizza", new BigDecimal("220.00"), 20, true);

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("O-1", customer, ORDER_DATE);
    }

    private Order paidOrder() {
        order.addItem(burger, 1);
        order.markAsPaid();
        return order;
    }

    private Order cancelledOrder() {
        order.addItem(burger, 1);
        order.cancel();
        return order;
    }

    @Test
    void newOrderIsOpen() {
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void payingOpenOrderMakesItPaid() {
        order.addItem(burger, 1);
        order.markAsPaid();
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void payingEmptyOrderThrowsEmptyOrderException() {
        assertThrows(EmptyOrderException.class, () -> order.markAsPaid());
    }

    @Test
    void failedPaymentOfEmptyOrderKeepsItOpen() {
        assertThrows(EmptyOrderException.class, () -> order.markAsPaid());
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void cancellingOpenOrderMakesItCancelled() {
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void addingItemToPaidOrderThrowsInvalidOrderStateException() {
        Order paid = paidOrder();
        assertThrows(InvalidOrderStateException.class, () -> paid.addItem(pizza, 1));
    }

    @Test
    void removingItemFromPaidOrderThrowsInvalidOrderStateException() {
        Order paid = paidOrder();
        assertThrows(InvalidOrderStateException.class, () -> paid.removeItem("F-1"));
    }

    @Test
    void removingQuantityFromPaidOrderThrowsInvalidOrderStateException() {
        Order paid = paidOrder();
        assertThrows(InvalidOrderStateException.class, () -> paid.removeItem("F-1", 1));
    }

    @Test
    void payingPaidOrderAgainThrowsInvalidOrderStateException() {
        Order paid = paidOrder();
        assertThrows(InvalidOrderStateException.class, paid::markAsPaid);
    }

    @Test
    void cancellingPaidOrderThrowsInvalidOrderStateException() {
        Order paid = paidOrder();
        assertThrows(InvalidOrderStateException.class, paid::cancel);
    }

    @Test
    void addingItemToCancelledOrderThrowsInvalidOrderStateException() {
        Order cancelled = cancelledOrder();
        assertThrows(InvalidOrderStateException.class, () -> cancelled.addItem(pizza, 1));
    }

    @Test
    void removingItemFromCancelledOrderThrowsInvalidOrderStateException() {
        Order cancelled = cancelledOrder();
        assertThrows(InvalidOrderStateException.class, () -> cancelled.removeItem("F-1"));
    }

    @Test
    void payingCancelledOrderThrowsInvalidOrderStateException() {
        Order cancelled = cancelledOrder();
        assertThrows(InvalidOrderStateException.class, cancelled::markAsPaid);
    }

    @Test
    void cancellingCancelledOrderThrowsInvalidOrderStateException() {
        Order cancelled = cancelledOrder();
        assertThrows(InvalidOrderStateException.class, cancelled::cancel);
    }

    @Test
    void rejectedOperationDoesNotChangeOrderLines() {
        Order paid = paidOrder();
        assertThrows(InvalidOrderStateException.class, () -> paid.addItem(pizza, 2));
        assertEquals(0, paid.getQuantityOf("F-2"));
        assertEquals(new BigDecimal("180.00"), paid.getTotal());
    }

    @Test
    void stateErrorMessageNamesOrderAndStatus() {
        Order paid = paidOrder();
        InvalidOrderStateException ex = assertThrows(InvalidOrderStateException.class, paid::cancel);
        assertTrue(ex.getMessage().contains("O-1"));
        assertTrue(ex.getMessage().contains("PAID"));
    }

    @Test
    void cancellingEmptyOrderIsAllowed() {
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void removingQuantityFromCancelledOrderThrowsInvalidOrderStateException() {
        Order cancelled = cancelledOrder();
        assertThrows(InvalidOrderStateException.class, () -> cancelled.removeItem("F-1", 1));
    }

    @Test
    void failedCancelKeepsOrderPaid() {
        Order paid = paidOrder();
        assertThrows(InvalidOrderStateException.class, paid::cancel);
        assertEquals(OrderStatus.PAID, paid.getStatus());
    }

    @Test
    void paidOrderKeepsItsLinesAndTotal() {
        Order paid = paidOrder();
        assertEquals(1, paid.getQuantityOf("F-1"));
        assertEquals(new BigDecimal("180.00"), paid.getTotal());
    }

    @Test
    void cancelledOrderKeepsItsLinesAndTotal() {
        Order cancelled = cancelledOrder();
        assertEquals(1, cancelled.getQuantityOf("F-1"));
        assertEquals(new BigDecimal("180.00"), cancelled.getTotal());
    }

    @Test
    void emptyOrderMessageNamesOrder() {
        EmptyOrderException e = assertThrows(EmptyOrderException.class, order::markAsPaid);
        assertEquals("Order O-1 has no items and cannot be paid", e.getMessage());
    }

    @Test
    void cancelledStateMessageNamesActionAndStatus() {
        Order cancelled = cancelledOrder();
        InvalidOrderStateException e = assertThrows(InvalidOrderStateException.class,
                () -> cancelled.addItem(pizza, 1));
        assertEquals("Cannot add an item to order O-1 because it is CANCELLED", e.getMessage());
    }
}
