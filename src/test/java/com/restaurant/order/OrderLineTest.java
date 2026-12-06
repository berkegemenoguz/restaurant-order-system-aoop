package com.restaurant.order;

import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.menu.MenuItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.restaurant.TestData.beer;
import static com.restaurant.TestData.burger;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderLineTest {

    private final MenuItem burger = burger();

    @Test
    void lineTotalIsUnitPriceTimesQuantity() {
        assertEquals(new BigDecimal("540.00"), new OrderLine(burger, 3).getLineTotal());
    }

    @Test
    void zeroQuantityThrowsInvalidQuantityException() {
        assertThrows(InvalidQuantityException.class, () -> new OrderLine(burger, 0));
    }

    @Test
    void negativeQuantityThrowsInvalidQuantityException() {
        assertThrows(InvalidQuantityException.class, () -> new OrderLine(burger, -2));
    }

    @Test
    void nullItemThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class, () -> new OrderLine(null, 1));
    }

    @Test
    void withQuantityReturnsLineWithNewQuantity() {
        OrderLine line = new OrderLine(burger, 1).withQuantity(4);
        assertEquals(4, line.getQuantity());
    }

    @Test
    void withQuantityDoesNotChangeOriginalLine() {
        OrderLine original = new OrderLine(burger, 1);
        original.withQuantity(4);
        assertEquals(1, original.getQuantity());
    }

    @Test
    void withZeroQuantityThrowsInvalidQuantityException() {
        OrderLine line = new OrderLine(burger, 2);
        assertThrows(InvalidQuantityException.class, () -> line.withQuantity(0));
    }

    @Test
    void lineTotalUsesPriceWithAlcoholTax() {
        assertEquals(new BigDecimal("240.00"), new OrderLine(beer(), 2).getLineTotal());
    }

    @Test
    void lineKeepsGivenItemAndQuantity() {
        OrderLine line = new OrderLine(burger, 4);
        assertEquals(burger, line.getItem());
        assertEquals(4, line.getQuantity());
    }
}
