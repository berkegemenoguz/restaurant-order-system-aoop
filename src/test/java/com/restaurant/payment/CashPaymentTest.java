package com.restaurant.payment;

import com.restaurant.customer.Customer;
import com.restaurant.menu.Food;
import com.restaurant.order.Order;
import com.restaurant.order.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CashPaymentTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 30);

    private Order order;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));
        order = new Order("O-1", customer, DATE);
        order.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false), 2); // 360.00
    }

    @Test
    void paymentAmountIsOrderTotal() {
        Payment payment = new CashPayment(new BigDecimal("400.00")).pay(order, DATE);
        assertEquals(new BigDecimal("360.00"), payment.getAmount());
    }

    @Test
    void changeIsTenderedMinusTotal() {
        Payment payment = new CashPayment(new BigDecimal("400.00")).pay(order, DATE);
        assertEquals(new BigDecimal("40.00"), payment.getChange());
    }

    @Test
    void exactAmountGivesNoChange() {
        Payment payment = new CashPayment(new BigDecimal("360.00")).pay(order, DATE);
        assertEquals(new BigDecimal("0.00"), payment.getChange());
    }

    @Test
    void receiptHasCashTypeOrderIdAndDate() {
        Payment payment = new CashPayment(new BigDecimal("500")).pay(order, DATE);
        assertEquals(PaymentType.CASH, payment.getType());
        assertEquals("O-1", payment.getOrderId());
        assertEquals(DATE, payment.getDate());
    }

    @Test
    void paymentMethodTypeIsCash() {
        assertEquals(PaymentType.CASH, new CashPayment(BigDecimal.TEN).getType());
    }

    @Test
    void tenderedAmountIsRoundedToTwoDecimals() {
        assertEquals(new BigDecimal("10.50"), new CashPayment(new BigDecimal("10.5")).getTenderedAmount());
    }

    @Test
    void payingDoesNotChangeOrderStatus() {
        new CashPayment(new BigDecimal("400.00")).pay(order, DATE);
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }
}
