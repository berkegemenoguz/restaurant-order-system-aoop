package com.restaurant.menu;

import com.restaurant.exception.InvalidMenuItemException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DessertTest {

    @Test
    void dessertWithoutIceCreamPriceEqualsBasePrice() {
        Dessert baklava = new Dessert("S1", "Baklava", new BigDecimal("90.00"), false);
        assertEquals(new BigDecimal("90.00"), baklava.getPrice());
    }

    @Test
    void dessertWithIceCreamPriceIncludesIceCreamPrice() {
        Dessert baklava = new Dessert("S1", "Baklava", new BigDecimal("90.00"), true);
        assertEquals(new BigDecimal("105.00"), baklava.getPrice());
    }

    @Test
    void dessertCategoryIsDessert() {
        assertEquals(MenuCategory.DESSERT, new Dessert("S1", "Baklava", BigDecimal.TEN, false).getCategory());
    }

    @Test
    void dessertWithNegativePriceThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Dessert("S1", "Baklava", new BigDecimal("-1.00"), false));
    }

    @Test
    void dessertWithBlankIdThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class,
                () -> new Dessert(" ", "Baklava", new BigDecimal("90.00"), true));
    }
}
