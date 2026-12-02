package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuCategory;
import com.restaurant.order.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeekdayCategoryDiscountTest {

    private static final LocalDate TUESDAY = LocalDate.of(2026, 12, 1);
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 2);

    private final DiscountPolicy dessertTuesday =
            new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, new BigDecimal("20"));

    private Order orderOn(LocalDate date) {
        Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));
        Order order = new Order("O-1", customer, date);
        order.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false), 1);    // 180.00
        order.addItem(new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false), 2);     // 180.00
        order.addItem(new Drink("D-1", "Ayran", new BigDecimal("30.00"), 300, false), 1);    //  30.00
        return order;
    }

    @Test
    void discountsOnlyCategoryLinesOnDiscountDay() {
        assertEquals(new BigDecimal("36.00"), dessertTuesday.discountFor(orderOn(TUESDAY)));
    }

    @Test
    void noDiscountOnOtherDays() {
        assertEquals(Money.ZERO, dessertTuesday.discountFor(orderOn(WEDNESDAY)));
    }

    @Test
    void noDiscountWhenOrderHasNoItemOfCategory() {
        Order order = new Order("O-2", new Customer("C-2", "Mehmet", LocalDate.of(1990, 1, 1)), TUESDAY);
        order.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false), 1);
        assertEquals(Money.ZERO, dessertTuesday.discountFor(order));
    }

    @Test
    void gettersReturnGivenValues() {
        WeekdayCategoryDiscount discount =
                new WeekdayCategoryDiscount(DayOfWeek.FRIDAY, MenuCategory.DRINK, new BigDecimal("15"));
        assertEquals(DayOfWeek.FRIDAY, discount.getDay());
        assertEquals(MenuCategory.DRINK, discount.getCategory());
        assertEquals(new BigDecimal("15"), discount.getPercentage());
    }

    @Test
    void nullDayThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> new WeekdayCategoryDiscount(null, MenuCategory.DESSERT, new BigDecimal("20")));
        assertEquals("Discount day must not be null", e.getMessage());
    }

    @Test
    void nullCategoryThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, null, new BigDecimal("20")));
        assertEquals("Discount category must not be null", e.getMessage());
    }

    @Test
    void percentageOutOfRangeThrowsInvalidDiscountException() {
        assertThrows(InvalidDiscountException.class,
                () -> new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, new BigDecimal("150")));
    }

    @Test
    void discountForNullOrderThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> dessertTuesday.discountFor(null));
    }
}
