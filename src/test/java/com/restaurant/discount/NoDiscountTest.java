package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.Food;
import com.restaurant.order.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoDiscountTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private Order newOrder() {
        Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));
        return new Order("O-1", customer, DATE);
    }

    @Test
    void discountForEmptyOrderIsZero() {
        assertEquals(Money.ZERO, NoDiscount.INSTANCE.discountFor(newOrder()));
    }

    @Test
    void discountForOrderWithItemsIsZero() {
        Order order = newOrder();
        order.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false), 2);
        assertEquals(Money.ZERO, NoDiscount.INSTANCE.discountFor(order));
    }

    @Test
    void discountForNullOrderThrowsInvalidOrderException() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> NoDiscount.INSTANCE.discountFor(null));
        assertEquals("Order must not be null", e.getMessage());
    }
}
