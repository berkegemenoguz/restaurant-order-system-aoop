package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.burger;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoDiscountTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private Order newOrder() {
        Customer customer = ayse();
        return new Order("O-1", customer, DATE);
    }

    @Test
    void discountForEmptyOrderIsZero() {
        assertEquals(Money.ZERO, NoDiscount.INSTANCE.discountFor(newOrder()));
    }

    @Test
    void discountForOrderWithItemsIsZero() {
        Order order = newOrder();
        order.addItem(burger(), 2);
        assertEquals(Money.ZERO, NoDiscount.INSTANCE.discountFor(order));
    }

    @Test
    void discountForNullOrderThrowsInvalidOrderException() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> NoDiscount.INSTANCE.discountFor(null));
        assertEquals("Order must not be null", e.getMessage());
    }
}
