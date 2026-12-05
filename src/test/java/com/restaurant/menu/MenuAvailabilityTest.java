package com.restaurant.menu;

import com.restaurant.exception.MenuItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuAvailabilityTest {

    private Menu menu;
    private MenuItem burger;
    private MenuItem cola;
    private MenuItem baklava;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        burger = new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false);
        cola = new Drink("D-1", "Cola", new BigDecimal("40.00"), 330, false);
        baklava = new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false);
        menu.addItem(burger);
        menu.addItem(cola);
        menu.addItem(baklava);
    }

    // --- success ---

    @Test
    void newItemIsAvailable() {
        assertTrue(menu.isAvailable("F-1"));
    }

    @Test
    void markedItemIsUnavailable() {
        menu.markUnavailable("F-1");
        assertFalse(menu.isAvailable("F-1"));
    }

    @Test
    void unavailableItemStaysOnTheMenu() {
        menu.markUnavailable("F-1");
        assertTrue(menu.contains("F-1"));
        assertEquals(List.of(burger, cola, baklava), menu.getItems());
    }

    @Test
    void itemCanBeMarkedAvailableAgain() {
        menu.markUnavailable("F-1");
        menu.markAvailable("F-1");
        assertTrue(menu.isAvailable("F-1"));
    }

    @Test
    void markingTwiceChangesNothing() {
        menu.markUnavailable("D-1");
        menu.markUnavailable("D-1");
        assertFalse(menu.isAvailable("D-1"));
        menu.markAvailable("D-1");
        menu.markAvailable("D-1");
        assertTrue(menu.isAvailable("D-1"));
    }

    @Test
    void availableItemsLeaveOutUnavailableOnesAndKeepMenuOrder() {
        menu.markUnavailable("D-1");
        assertEquals(List.of(burger, baklava), menu.getAvailableItems());
    }

    @Test
    void availableItemsIsReadOnly() {
        List<MenuItem> available = menu.getAvailableItems();
        assertThrows(UnsupportedOperationException.class, () -> available.add(cola));
    }

    @Test
    void otherItemsAreNotAffected() {
        menu.markUnavailable("F-1");
        assertTrue(menu.isAvailable("D-1"));
        assertTrue(menu.isAvailable("S-1"));
    }

    @Test
    void removedAndAddedAgainItemIsAvailable() {
        menu.markUnavailable("F-1");
        menu.removeItem("F-1");
        menu.addItem(burger);
        assertTrue(menu.isAvailable("F-1"));
    }

    // --- failure ---

    @Test
    void unknownItemCannotBeMarkedUnavailable() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.markUnavailable("X-99"));
    }

    @Test
    void unknownItemCannotBeMarkedAvailable() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.markAvailable("X-99"));
    }

    @Test
    void availabilityOfUnknownItemCannotBeChecked() {
        MenuItemNotFoundException e = assertThrows(MenuItemNotFoundException.class,
                () -> menu.isAvailable("X-99"));
        assertEquals("No menu item with id X-99", e.getMessage());
    }

    @Test
    void removedItemHasNoAvailability() {
        menu.removeItem("S-1");
        assertThrows(MenuItemNotFoundException.class, () -> menu.isAvailable("S-1"));
    }
}
