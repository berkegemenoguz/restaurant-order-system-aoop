package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Food;
import com.restaurant.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PercentageDiscountTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private Order order;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));
        order = new Order("O-1", customer, DATE);
        order.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false), 2); // 360.00
        order.addItem(new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false), 1);  //  90.00
    }

    @Test
    void tenPercentOfSubtotalIsDiscounted() {
        assertEquals(new BigDecimal("45.00"), new PercentageDiscount(new BigDecimal("10")).discountFor(order));
    }

    @Test
    void hundredPercentDiscountsWholeSubtotal() {
        assertEquals(new BigDecimal("450.00"), new PercentageDiscount(new BigDecimal("100")).discountFor(order));
    }

    @Test
    void discountIsRoundedHalfUpToTwoDecimals() {
        // 450.00 * 0.15% = 0.675, rounded half up to 0.68
        assertEquals(new BigDecimal("0.68"), new PercentageDiscount(new BigDecimal("0.15")).discountFor(order));
    }

    @Test
    void discountForEmptyOrderIsZero() {
        Order empty = new Order("O-2", new Customer("C-2", "Mehmet", LocalDate.of(1990, 1, 1)), DATE);
        assertEquals(Money.ZERO, new PercentageDiscount(new BigDecimal("10")).discountFor(empty));
    }

    @Test
    void getPercentageReturnsGivenValue() {
        assertEquals(new BigDecimal("15"), new PercentageDiscount(new BigDecimal("15")).getPercentage());
    }

    @Test
    void nullPercentageThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> new PercentageDiscount(null));
        assertEquals("Discount percentage must not be null", e.getMessage());
    }

    @Test
    void zeroPercentageThrowsInvalidDiscountException() {
        assertThrows(InvalidDiscountException.class, () -> new PercentageDiscount(BigDecimal.ZERO));
    }

    @Test
    void negativePercentageThrowsInvalidDiscountException() {
        assertThrows(InvalidDiscountException.class, () -> new PercentageDiscount(new BigDecimal("-5")));
    }

    @Test
    void percentageAboveHundredThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> new PercentageDiscount(new BigDecimal("100.01")));
        assertEquals("Discount percentage must be greater than 0 and at most 100, but was 100.01", e.getMessage());
    }

    @Test
    void discountForNullOrderThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class,
                () -> new PercentageDiscount(new BigDecimal("10")).discountFor(null));
    }
}
