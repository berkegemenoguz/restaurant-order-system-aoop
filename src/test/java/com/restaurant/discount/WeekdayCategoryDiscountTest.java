package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.MenuCategory;
import com.restaurant.order.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

import static com.restaurant.TestData.ayran;
import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.baklava;
import static com.restaurant.TestData.beer;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.mehmet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeekdayCategoryDiscountTest {

    private static final LocalDate TUESDAY = LocalDate.of(2026, 12, 1);
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 2);

    private final DiscountPolicy dessertTuesday =
            new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, new BigDecimal("20"));

    private Order orderOn(LocalDate date) {
        Customer customer = ayse();
        Order order = new Order("O-1", customer, date);
        order.addItem(burger(), 1);    // 180.00
        order.addItem(baklava(), 2);     // 180.00
        order.addItem(ayran(), 1);    //  30.00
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
        Order order = new Order("O-2", mehmet(), TUESDAY);
        order.addItem(burger(), 1);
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

    @Test
    void discountAppliesOnSameWeekdayOfAnotherWeek() {
        assertEquals(new BigDecimal("36.00"), dessertTuesday.discountFor(orderOn(TUESDAY.plusWeeks(1))));
    }

    @Test
    void allLinesOfCategoryAreDiscounted() {
        Order order = orderOn(TUESDAY);
        order.addItem(new Dessert("S-2", "Sutlac", new BigDecimal("60.00"), false), 1);
        // desserts: 180.00 + 60.00 = 240.00, 20% = 48.00
        assertEquals(new BigDecimal("48.00"), dessertTuesday.discountFor(order));
    }

    @Test
    void hundredPercentDiscountsWholeCategory() {
        DiscountPolicy freeDessert =
                new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, new BigDecimal("100"));
        assertEquals(new BigDecimal("180.00"), freeDessert.discountFor(orderOn(TUESDAY)));
    }

    @Test
    void drinkDiscountIsCalculatedOnPriceWithAlcoholTax() {
        DiscountPolicy drinkTuesday =
                new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DRINK, new BigDecimal("10"));
        Order order = new Order("O-2", ayse(), TUESDAY);
        order.addItem(beer(), 1); // 120.00 with tax
        assertEquals(new BigDecimal("12.00"), drinkTuesday.discountFor(order));
    }

    @Test
    void discountForEmptyOrderOnDiscountDayIsZero() {
        Order empty = new Order("O-2", mehmet(), TUESDAY);
        assertEquals(Money.ZERO, dessertTuesday.discountFor(empty));
    }

    @Test
    void nullPercentageThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, null));
        assertEquals("Discount percentage must not be null", e.getMessage());
    }

    @Test
    void zeroPercentageThrowsInvalidDiscountException() {
        assertThrows(InvalidDiscountException.class,
                () -> new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, BigDecimal.ZERO));
    }
}
