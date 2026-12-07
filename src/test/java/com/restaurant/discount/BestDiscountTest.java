package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.MenuCategory;
import com.restaurant.order.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static com.restaurant.TestData.ayran;
import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.baklava;
import static com.restaurant.TestData.burger;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BestDiscountTest {

    private static final LocalDate TUESDAY = LocalDate.of(2026, 12, 1);
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 2);

    private final DiscountPolicy fivePercent = new PercentageDiscount(new BigDecimal("5"));
    private final DiscountPolicy tenPercent = new PercentageDiscount(new BigDecimal("10"));
    private final DiscountPolicy dessertTuesday =
            new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, new BigDecimal("20"));

    /** Subtotal 390.00, of which 180.00 is dessert. */
    private Order orderOn(LocalDate date) {
        Customer customer = ayse();
        Order order = new Order("O-1", customer, date);
        order.addItem(burger(), 1);    // 180.00
        order.addItem(baklava(), 2);     // 180.00
        order.addItem(ayran(), 1);    //  30.00
        return order;
    }

    // --- success ---

    @Test
    void picksTheHighestDiscount() {
        // 5% of 390.00 = 19.50, 20% of desserts on Tuesday = 36.00
        BestDiscount best = new BestDiscount(fivePercent, dessertTuesday);
        assertEquals(new BigDecimal("36.00"), best.discountFor(orderOn(TUESDAY)));
    }

    @Test
    void picksAnotherPolicyWhenTheBestOneDoesNotApply() {
        BestDiscount best = new BestDiscount(fivePercent, dessertTuesday);
        assertEquals(new BigDecimal("19.50"), best.discountFor(orderOn(WEDNESDAY)));
    }

    @Test
    void discountsAreNotAddedTogether() {
        // 10% = 39.00 and dessert Tuesday = 36.00: the result is 39.00, not 75.00
        BestDiscount best = new BestDiscount(tenPercent, dessertTuesday);
        assertEquals(new BigDecimal("39.00"), best.discountFor(orderOn(TUESDAY)));
    }

    @Test
    void singlePolicyGivesItsOwnDiscount() {
        assertEquals(new BigDecimal("39.00"), new BestDiscount(tenPercent).discountFor(orderOn(TUESDAY)));
    }

    @Test
    void onlyNoDiscountGivesZero() {
        assertEquals(Money.ZERO, new BestDiscount(NoDiscount.INSTANCE).discountFor(orderOn(TUESDAY)));
    }

    @Test
    void bestDiscountCanContainAnotherBestDiscount() {
        DiscountPolicy inner = new BestDiscount(fivePercent, dessertTuesday);                  // 36.00
        DiscountPolicy outer = new BestDiscount(inner, new PercentageDiscount(new BigDecimal("15"))); // 58.50
        assertEquals(new BigDecimal("58.50"), outer.discountFor(orderOn(TUESDAY)));
        assertEquals(new BigDecimal("36.00"), new BestDiscount(inner).discountFor(orderOn(TUESDAY)));
    }

    @Test
    void discountOfAPartIsRoundedToTwoDecimals() {
        DiscountPolicy odd = order -> new BigDecimal("10.005");
        assertEquals(new BigDecimal("10.01"), new BestDiscount(odd).discountFor(orderOn(TUESDAY)));
    }

    @Test
    void orderTotalUsesTheBestDiscount() {
        Order order = orderOn(TUESDAY);
        order.applyDiscount(new BestDiscount(fivePercent, dessertTuesday));
        assertEquals(new BigDecimal("36.00"), order.getDiscount());
        assertEquals(new BigDecimal("354.00"), order.getTotal());
    }

    @Test
    void getPoliciesKeepsTheGivenOrder() {
        BestDiscount best = new BestDiscount(dessertTuesday, fivePercent);
        assertEquals(List.of(dessertTuesday, fivePercent), best.getPolicies());
    }

    @Test
    void getPoliciesIsReadOnly() {
        List<DiscountPolicy> policies = new BestDiscount(fivePercent).getPolicies();
        assertThrows(UnsupportedOperationException.class, () -> policies.add(tenPercent));
    }

    // --- failure ---

    @Test
    void noPoliciesThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class, BestDiscount::new);
        assertEquals("Best discount needs at least one policy", e.getMessage());
    }

    @Test
    void nullPolicyArrayThrowsInvalidDiscountException() {
        assertThrows(InvalidDiscountException.class, () -> new BestDiscount((DiscountPolicy[]) null));
    }

    @Test
    void nullPolicyThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> new BestDiscount(fivePercent, null));
        assertEquals("Best discount policies must not be null", e.getMessage());
    }

    @Test
    void discountForNullOrderThrowsInvalidOrderException() {
        BestDiscount best = new BestDiscount(fivePercent);
        assertThrows(InvalidOrderException.class, () -> best.discountFor(null));
    }

    @Test
    void partGivingNoDiscountValueThrowsInvalidDiscountException() {
        BestDiscount best = new BestDiscount(fivePercent, order -> null);
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> best.discountFor(orderOn(TUESDAY)));
        assertEquals("Discount must not be missing or negative, but was null", e.getMessage());
    }

    @Test
    void partGivingNegativeDiscountThrowsInvalidDiscountException() {
        BestDiscount best = new BestDiscount(fivePercent, order -> new BigDecimal("-5.00"));
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> best.discountFor(orderOn(TUESDAY)));
        assertEquals("Discount must not be missing or negative, but was -5.00", e.getMessage());
    }

    @Test
    void equalDiscountsAreGivenOnlyOnce() {
        DiscountPolicy anotherTenPercent = new PercentageDiscount(new BigDecimal("10"));
        BestDiscount best = new BestDiscount(tenPercent, anotherTenPercent);
        assertEquals(new BigDecimal("39.00"), best.discountFor(orderOn(TUESDAY)));
    }

    @Test
    void zeroWhenNoPolicyApplies() {
        assertEquals(Money.ZERO, new BestDiscount(dessertTuesday, NoDiscount.INSTANCE).discountFor(orderOn(WEDNESDAY)));
    }

    @Test
    void discountForEmptyOrderIsZero() {
        Order empty = new Order("O-2", ayse(), TUESDAY);
        assertEquals(Money.ZERO, new BestDiscount(tenPercent, dessertTuesday).discountFor(empty));
    }
}
