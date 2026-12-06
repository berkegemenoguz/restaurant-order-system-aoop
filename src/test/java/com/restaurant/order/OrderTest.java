package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.discount.NoDiscount;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.exception.AgeRestrictionException;
import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.beer;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.cola;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTest {

    private static final LocalDate ORDER_DATE = LocalDate.of(2026, 11, 28);

    private final Customer adult = ayse();
    private final Customer minor = new Customer("C-2", "Can", LocalDate.of(2012, 5, 1));

    private final MenuItem burger = burger();
    private final MenuItem cola = cola();
    private final MenuItem beer = beer();
    private final MenuItem baklava = new Dessert("S-1", "Baklava", new BigDecimal("90.00"), true);

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("O-1", adult, ORDER_DATE);
    }

    @Test
    void newOrderIsEmpty() {
        assertTrue(order.isEmpty());
    }

    @Test
    void newOrderTotalIsZero() {
        assertEquals(new BigDecimal("0.00"), order.getTotal());
    }

    @Test
    void blankIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> new Order(" ", adult, ORDER_DATE));
    }

    @Test
    void nullDateThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> new Order("O-2", adult, null));
    }

    @Test
    void nullCustomerThrowsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> new Order("O-2", null, ORDER_DATE));
    }

    @Test
    void addItemCreatesLineWithQuantity() {
        order.addItem(burger, 2);
        assertEquals(2, order.getQuantityOf("F-1"));
    }

    @Test
    void addingSameItemTwiceIncreasesQuantity() {
        order.addItem(burger, 2);
        order.addItem(burger, 1);
        assertEquals(1, order.getLines().size());
        assertEquals(3, order.getQuantityOf("F-1"));
    }

    @Test
    void addItemWithZeroQuantityThrowsInvalidQuantityException() {
        assertThrows(InvalidQuantityException.class, () -> order.addItem(burger, 0));
    }

    @Test
    void addNullItemThrowsInvalidMenuItemException() {
        assertThrows(InvalidMenuItemException.class, () -> order.addItem(null, 1));
    }

    @Test
    void totalIsSumOfLineTotals() {
        order.addItem(burger, 2);   // 360.00
        order.addItem(cola, 3);     // 120.00
        order.addItem(baklava, 1);  // 105.00 (with ice cream)
        assertEquals(new BigDecimal("585.00"), order.getTotal());
    }

    @Test
    void totalIncludesAlcoholTax() {
        order.addItem(beer, 2);     // 2 x 120.00
        assertEquals(new BigDecimal("240.00"), order.getTotal());
    }

    @Test
    void adultCanOrderAlcoholicDrink() {
        order.addItem(beer, 1);
        assertEquals(1, order.getQuantityOf("D-2"));
    }

    @Test
    void minorOrderingAlcoholicDrinkThrowsAgeRestrictionException() {
        Order minorOrder = new Order("O-2", minor, ORDER_DATE);
        assertThrows(AgeRestrictionException.class, () -> minorOrder.addItem(beer, 1));
    }

    @Test
    void minorCanOrderNonAlcoholicDrink() {
        Order minorOrder = new Order("O-2", minor, ORDER_DATE);
        minorOrder.addItem(cola, 1);
        assertEquals(1, minorOrder.getQuantityOf("D-1"));
    }

    @Test
    void ageIsCheckedOnOrderDateNotToday() {
        Order futureOrder = new Order("O-3", minor, LocalDate.of(2030, 5, 1));
        futureOrder.addItem(beer, 1);
        assertEquals(1, futureOrder.getQuantityOf("D-2"));
    }

    @Test
    void removeItemDeletesWholeLine() {
        order.addItem(burger, 3);
        order.removeItem("F-1");
        assertEquals(0, order.getQuantityOf("F-1"));
        assertTrue(order.isEmpty());
    }

    @Test
    void removeItemNotInOrderThrowsItemNotInOrderException() {
        assertThrows(ItemNotInOrderException.class, () -> order.removeItem("F-1"));
    }

    @Test
    void removePartOfQuantityKeepsRemainingQuantity() {
        order.addItem(burger, 3);
        order.removeItem("F-1", 2);
        assertEquals(1, order.getQuantityOf("F-1"));
    }

    @Test
    void removeWholeQuantityRemovesLine() {
        order.addItem(burger, 3);
        order.removeItem("F-1", 3);
        assertFalse(order.getLines().stream().anyMatch(l -> l.getItem().equals(burger)));
    }

    @Test
    void removeMoreThanOrderedThrowsInvalidQuantityException() {
        order.addItem(burger, 1);
        assertThrows(InvalidQuantityException.class, () -> order.removeItem("F-1", 2));
    }

    @Test
    void removeZeroQuantityThrowsInvalidQuantityException() {
        order.addItem(burger, 1);
        assertThrows(InvalidQuantityException.class, () -> order.removeItem("F-1", 0));
    }

    @Test
    void removeQuantityOfItemNotInOrderThrowsItemNotInOrderException() {
        assertThrows(ItemNotInOrderException.class, () -> order.removeItem("F-1", 1));
    }

    @Test
    void totalIsUpdatedAfterRemovingItem() {
        order.addItem(burger, 1);
        order.addItem(cola, 1);
        order.removeItem("D-1");
        assertEquals(new BigDecimal("180.00"), order.getTotal());
    }

    @Test
    void getLinesReturnsReadOnlyList() {
        order.addItem(burger, 1);
        assertThrows(UnsupportedOperationException.class, () -> order.getLines().clear());
    }

    @Test
    void orderWithAlcoholicDrinkHasAgeRestrictedItems() {
        order.addItem(burger, 1);
        order.addItem(beer, 1);
        assertTrue(order.hasAgeRestrictedItems());
    }

    @Test
    void orderWithoutAlcoholHasNoAgeRestrictedItems() {
        order.addItem(burger, 1);
        order.addItem(cola, 1);
        assertFalse(order.hasAgeRestrictedItems());
    }

    @Test
    void newOrderHasNoDiscount() {
        assertEquals(NoDiscount.INSTANCE, order.getDiscountPolicy());
    }

    @Test
    void appliedDiscountReducesTotalButNotSubtotal() {
        order.addItem(burger, 2); // 360.00
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        assertEquals(new BigDecimal("360.00"), order.getSubtotal());
        assertEquals(new BigDecimal("36.00"), order.getDiscount());
        assertEquals(new BigDecimal("324.00"), order.getTotal());
    }

    @Test
    void nullIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> new Order(null, adult, ORDER_DATE));
    }

    @Test
    void newOrderKeepsGivenIdCustomerAndDate() {
        assertEquals("O-1", order.getId());
        assertEquals(adult, order.getCustomer());
        assertEquals(ORDER_DATE, order.getOrderDate());
    }

    @Test
    void addItemWithNegativeQuantityThrowsInvalidQuantityException() {
        assertThrows(InvalidQuantityException.class, () -> order.addItem(burger, -1));
    }

    @Test
    void failedAddKeepsQuantityOfExistingLine() {
        order.addItem(burger, 2);
        assertThrows(InvalidQuantityException.class, () -> order.addItem(burger, 0));
        assertEquals(2, order.getQuantityOf("F-1"));
    }

    @Test
    void rejectedAlcoholicDrinkIsNotAddedToOrder() {
        Order minorOrder = new Order("O-2", minor, ORDER_DATE);
        assertThrows(AgeRestrictionException.class, () -> minorOrder.addItem(beer, 1));
        assertTrue(minorOrder.isEmpty());
    }

    @Test
    void customerTurningEighteenOnOrderDateCanOrderAlcohol() {
        Customer eighteenToday = new Customer("C-3", "Deniz", ORDER_DATE.minusYears(18));
        Order birthdayOrder = new Order("O-2", eighteenToday, ORDER_DATE);
        birthdayOrder.addItem(beer, 1);
        assertEquals(1, birthdayOrder.getQuantityOf("D-2"));
    }

    @Test
    void customerTurningEighteenDayAfterOrderDateCannotOrderAlcohol() {
        Customer almostEighteen = new Customer("C-3", "Deniz", ORDER_DATE.minusYears(18).plusDays(1));
        Order eveOrder = new Order("O-2", almostEighteen, ORDER_DATE);
        assertThrows(AgeRestrictionException.class, () -> eveOrder.addItem(beer, 1));
    }

    @Test
    void ageRestrictionMessageNamesCustomerAndItem() {
        Order minorOrder = new Order("O-2", minor, ORDER_DATE);
        AgeRestrictionException e = assertThrows(AgeRestrictionException.class,
                () -> minorOrder.addItem(beer, 1));
        assertEquals("Customer C-2 is under 18 and cannot order Beer", e.getMessage());
    }

    @Test
    void quantityOfItemNotInOrderIsZero() {
        assertEquals(0, order.getQuantityOf("F-1"));
    }

    @Test
    void linesKeepTheOrderInWhichItemsWereFirstAdded() {
        order.addItem(cola, 1);
        order.addItem(burger, 1);
        order.addItem(cola, 1);
        List<String> ids = order.getLines().stream().map(line -> line.getItem().getId()).toList();
        assertEquals(List.of("D-1", "F-1"), ids);
    }

    @Test
    void itemCanBeAddedAgainAfterItsLineWasRemoved() {
        order.addItem(burger, 2);
        order.removeItem("F-1");
        order.addItem(burger, 1);
        assertEquals(1, order.getQuantityOf("F-1"));
    }

    @Test
    void removeNegativeQuantityThrowsInvalidQuantityException() {
        order.addItem(burger, 2);
        assertThrows(InvalidQuantityException.class, () -> order.removeItem("F-1", -1));
    }

    @Test
    void failedRemoveKeepsQuantity() {
        order.addItem(burger, 2);
        assertThrows(InvalidQuantityException.class, () -> order.removeItem("F-1", 3));
        assertEquals(2, order.getQuantityOf("F-1"));
    }

    @Test
    void removeTooManyMessageNamesItemAndOrderedQuantity() {
        order.addItem(burger, 2);
        InvalidQuantityException e = assertThrows(InvalidQuantityException.class,
                () -> order.removeItem("F-1", 3));
        assertEquals("Cannot remove 3 of F-1, the order has 2", e.getMessage());
    }

    @Test
    void itemNotInOrderMessageNamesItemAndOrder() {
        ItemNotInOrderException e = assertThrows(ItemNotInOrderException.class,
                () -> order.removeItem("F-9"));
        assertEquals("Item F-9 is not in order O-1", e.getMessage());
    }

    @Test
    void removingLastQuantityMakesOrderEmpty() {
        order.addItem(burger, 1);
        order.removeItem("F-1", 1);
        assertTrue(order.isEmpty());
        assertEquals(new BigDecimal("0.00"), order.getTotal());
    }
}
