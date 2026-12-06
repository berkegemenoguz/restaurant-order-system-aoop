package com.restaurant.order;

import com.restaurant.discount.DiscountPolicy;
import com.restaurant.discount.NoDiscount;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.discount.WeekdayCategoryDiscount;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.menu.MenuCategory;
import com.restaurant.menu.MenuItem;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.baklava;
import static com.restaurant.TestData.burger;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderDiscountTest {

    /** A Tuesday. */
    private static final LocalDate ORDER_DATE = LocalDate.of(2026, 12, 1);

    private final MenuItem burger = burger();
    private final MenuItem baklava = baklava();

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("O-1", ayse(), ORDER_DATE);
        order.addItem(burger, 2);  // 360.00
        order.addItem(baklava, 1); //  90.00
    }

    @Test
    void totalEqualsSubtotalWithoutDiscount() {
        assertEquals(order.getSubtotal(), order.getTotal());
    }

    @Test
    void weekdayCategoryDiscountReducesTotalOnDiscountDay() {
        order.applyDiscount(new WeekdayCategoryDiscount(DayOfWeek.TUESDAY, MenuCategory.DESSERT, new BigDecimal("50")));
        assertEquals(new BigDecimal("405.00"), order.getTotal());
    }

    @Test
    void newPolicyReplacesOldPolicy() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        order.applyDiscount(NoDiscount.INSTANCE);
        assertEquals(new BigDecimal("450.00"), order.getTotal());
    }

    @Test
    void discountFollowsItemChanges() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        order.removeItem("S-1");
        assertEquals(new BigDecimal("36.00"), order.getDiscount());
        assertEquals(new BigDecimal("324.00"), order.getTotal());
    }

    @Test
    void discountIsCappedAtSubtotal() {
        DiscountPolicy tooLarge = o -> new BigDecimal("1000.00");
        order.applyDiscount(tooLarge);
        assertEquals(new BigDecimal("450.00"), order.getDiscount());
        assertEquals(new BigDecimal("0.00"), order.getTotal());
    }

    @Test
    void paymentChargesDiscountedTotal() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("20")));
        Payment payment = new CashPayment(new BigDecimal("400.00")).pay(order, ORDER_DATE);
        assertEquals(new BigDecimal("360.00"), payment.getAmount());
        assertEquals(new BigDecimal("40.00"), payment.getChange());
    }

    @Test
    void applyNullPolicyThrowsInvalidDiscountException() {
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class,
                () -> order.applyDiscount(null));
        assertEquals("Discount policy must not be null", e.getMessage());
    }

    @Test
    void applyDiscountToPaidOrderThrowsInvalidOrderStateException() {
        order.markAsPaid();
        InvalidOrderStateException e = assertThrows(InvalidOrderStateException.class,
                () -> order.applyDiscount(new PercentageDiscount(new BigDecimal("10"))));
        assertEquals("Cannot apply a discount to order O-1 because it is PAID", e.getMessage());
    }

    @Test
    void applyDiscountToCancelledOrderThrowsInvalidOrderStateException() {
        order.cancel();
        assertThrows(InvalidOrderStateException.class,
                () -> order.applyDiscount(new PercentageDiscount(new BigDecimal("10"))));
    }

    @Test
    void failedApplyKeepsPreviousPolicy() {
        PercentageDiscount tenPercent = new PercentageDiscount(new BigDecimal("10"));
        order.applyDiscount(tenPercent);
        order.markAsPaid();
        assertThrows(InvalidOrderStateException.class, () -> order.applyDiscount(NoDiscount.INSTANCE));
        assertEquals(tenPercent, order.getDiscountPolicy());
    }

    @Test
    void appliedPolicyIsReturnedByGetter() {
        PercentageDiscount tenPercent = new PercentageDiscount(new BigDecimal("10"));
        order.applyDiscount(tenPercent);
        assertEquals(tenPercent, order.getDiscountPolicy());
    }

    @Test
    void discountIncludesItemsAddedAfterApplying() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        order.addItem(burger, 1); // subtotal 630.00
        assertEquals(new BigDecimal("63.00"), order.getDiscount());
    }

    @Test
    void weekdayDiscountGivesNothingOnAnotherDay() {
        order.applyDiscount(new WeekdayCategoryDiscount(DayOfWeek.MONDAY, MenuCategory.DESSERT, new BigDecimal("50")));
        assertEquals(new BigDecimal("0.00"), order.getDiscount());
        assertEquals(new BigDecimal("450.00"), order.getTotal());
    }

    @Test
    void discountOfOrderWithoutItemsIsZero() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        order.removeItem("F-1");
        order.removeItem("S-1");
        assertEquals(new BigDecimal("0.00"), order.getDiscount());
        assertEquals(new BigDecimal("0.00"), order.getTotal());
    }

    @Test
    void discountOfPolicyIsRoundedHalfUpToTwoDecimals() {
        order.applyDiscount(o -> new BigDecimal("10.005"));
        assertEquals(new BigDecimal("10.01"), order.getDiscount());
        assertEquals(new BigDecimal("439.99"), order.getTotal());
    }

    @Test
    void policyGivingNegativeDiscountThrowsInvalidDiscountException() {
        order.applyDiscount(o -> new BigDecimal("-5.00"));
        InvalidDiscountException e = assertThrows(InvalidDiscountException.class, order::getTotal);
        assertEquals("Discount must not be missing or negative, but was -5.00", e.getMessage());
    }

    @Test
    void policyGivingNoDiscountValueThrowsInvalidDiscountException() {
        order.applyDiscount(o -> null);
        assertThrows(InvalidDiscountException.class, order::getDiscount);
    }
}
