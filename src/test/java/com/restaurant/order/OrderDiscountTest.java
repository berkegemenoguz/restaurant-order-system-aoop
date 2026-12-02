package com.restaurant.order;

import com.restaurant.customer.Customer;
import com.restaurant.discount.DiscountPolicy;
import com.restaurant.discount.NoDiscount;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.discount.WeekdayCategoryDiscount;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Food;
import com.restaurant.menu.MenuCategory;
import com.restaurant.menu.MenuItem;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderDiscountTest {

    /** A Tuesday. */
    private static final LocalDate ORDER_DATE = LocalDate.of(2026, 12, 1);

    private final MenuItem burger = new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false);
    private final MenuItem baklava = new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false);

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("O-1", new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10)), ORDER_DATE);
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
}
