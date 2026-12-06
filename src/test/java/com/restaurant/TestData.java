package com.restaurant;

import com.restaurant.customer.Customer;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.menu.Menu;
import com.restaurant.menu.MenuItem;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Shared test data, so the tests do not repeat the same customers and menu
 * items. Every method returns a new object, so one test can never change the
 * data of another test.
 */
public final class TestData {

    private TestData() {
    }

    /** An adult customer, id {@code C-1}, born on 10 March 1995. */
    public static Customer ayse() {
        return new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));
    }

    /** A second adult customer, id {@code C-2}, born on 1 January 1990. */
    public static Customer mehmet() {
        return new Customer("C-2", "Mehmet", LocalDate.of(1990, 1, 1));
    }

    /** Food {@code F-1}, 180.00. */
    public static Food burger() {
        return new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false);
    }

    /** Dessert {@code S-1} without ice cream, 90.00. */
    public static Dessert baklava() {
        return new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false);
    }

    /** Soft drink {@code D-1}, 40.00. */
    public static Drink cola() {
        return new Drink("D-1", "Cola", new BigDecimal("40.00"), 330, false);
    }

    /** Soft drink {@code D-1}, 30.00. */
    public static Drink ayran() {
        return new Drink("D-1", "Ayran", new BigDecimal("30.00"), 300, false);
    }

    /** Alcoholic drink {@code D-2}, base price 100.00 (120.00 with tax); only for customers aged 18 or more. */
    public static Drink beer() {
        return new Drink("D-2", "Beer", new BigDecimal("100.00"), 500, true);
    }

    /** A menu that holds the given items. */
    public static Menu menuOf(MenuItem... items) {
        Menu menu = new Menu();
        for (MenuItem item : items) {
            menu.addItem(item);
        }
        return menu;
    }
}
