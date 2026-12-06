package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.baklava;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.mehmet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PercentageDiscountTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private Order order;

    @BeforeEach
    void setUp() {
        Customer customer = ayse();
        order = new Order("O-1", customer, DATE);
        order.addItem(burger(), 2); // 360.00
        order.addItem(baklava(), 1);  //  90.00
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
        Order empty = new Order("O-2", mehmet(), DATE);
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

    @Test
    void fractionalPercentageIsAccepted() {
        assertEquals(new BigDecimal("56.25"), new PercentageDiscount(new BigDecimal("12.5")).discountFor(order));
    }

    @Test
    void smallestPositivePercentageIsAccepted() {
        // 450.00 * 0.01% = 0.045, rounded half up to 0.05
        assertEquals(new BigDecimal("0.05"), new PercentageDiscount(new BigDecimal("0.01")).discountFor(order));
    }

    @Test
    void calculatingDiscountDoesNotApplyItToTheOrder() {
        new PercentageDiscount(new BigDecimal("10")).discountFor(order);
        assertEquals(NoDiscount.INSTANCE, order.getDiscountPolicy());
        assertEquals(new BigDecimal("450.00"), order.getTotal());
    }

    @Test
    void zeroPercentageMessageExplainsTheRange() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> new PercentageDiscount(BigDecimal.ZERO));
        assertEquals("Discount percentage must be greater than 0 and at most 100, but was 0", e.getMessage());
    }
}
