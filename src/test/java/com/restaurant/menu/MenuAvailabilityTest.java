package com.restaurant.menu;

import com.restaurant.exception.MenuItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.restaurant.TestData.baklava;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.cola;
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
        burger = burger();
        cola = cola();
        baklava = baklava();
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
    void markingUnknownItemUnavailableThrowsMenuItemNotFoundException() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.markUnavailable("X-99"));
    }

    @Test
    void markingUnknownItemAvailableThrowsMenuItemNotFoundException() {
        assertThrows(MenuItemNotFoundException.class, () -> menu.markAvailable("X-99"));
    }

    @Test
    void availabilityOfUnknownItemThrowsMenuItemNotFoundException() {
        MenuItemNotFoundException e = assertThrows(MenuItemNotFoundException.class,
                () -> menu.isAvailable("X-99"));
        assertEquals("No menu item with id X-99", e.getMessage());
    }

    @Test
    void availabilityOfRemovedItemThrowsMenuItemNotFoundException() {
        menu.removeItem("S-1");
        assertThrows(MenuItemNotFoundException.class, () -> menu.isAvailable("S-1"));
    }
}
