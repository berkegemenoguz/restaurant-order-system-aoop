package com.restaurant.payment;

import com.restaurant.customer.Customer;
import com.restaurant.menu.Food;
import com.restaurant.order.Order;
import com.restaurant.order.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreditCardPaymentTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private CreditCard card;
    private Order order;

    @BeforeEach
    void setUp() {
        card = new CreditCard("Ayse Yilmaz", "4111222233334444", YearMonth.of(2027, 3), new BigDecimal("1000"));
        Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));
        order = new Order("O-1", customer, DATE);
        order.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false), 2); // 360.00
    }

    @Test
    void paymentAmountIsOrderTotal() {
        Payment payment = new CreditCardPayment(card).pay(order, DATE);
        assertEquals(new BigDecimal("360.00"), payment.getAmount());
    }

    @Test
    void receiptHasCreditCardType() {
        Payment payment = new CreditCardPayment(card).pay(order, DATE);
        assertEquals(PaymentType.CREDIT_CARD, payment.getType());
    }

    @Test
    void receiptReferenceIsMaskedCardNumber() {
        Payment payment = new CreditCardPayment(card).pay(order, DATE);
        assertEquals("**** **** **** 4444", payment.getReference().orElseThrow());
    }

    @Test
    void cardPaymentGivesNoChange() {
        Payment payment = new CreditCardPayment(card).pay(order, DATE);
        assertEquals(new BigDecimal("0.00"), payment.getChange());
    }

    @Test
    void paymentReducesAvailableLimit() {
        new CreditCardPayment(card).pay(order, DATE);
        assertEquals(new BigDecimal("640.00"), card.getAvailableLimit());
    }

    @Test
    void paymentOnLastDayOfExpiryMonthSucceeds() {
        CreditCard expiringCard = new CreditCard("Ayse", "4111222233334444", YearMonth.of(2026, 12),
                new BigDecimal("1000"));
        Payment payment = new CreditCardPayment(expiringCard).pay(order, LocalDate.of(2026, 12, 31));
        assertEquals(new BigDecimal("360.00"), payment.getAmount());
    }

    @Test
    void paymentOfExactlyTheAvailableLimitSucceeds() {
        CreditCard smallCard = new CreditCard("Ayse", "4111222233334444", YearMonth.of(2027, 3),
                new BigDecimal("360.00"));
        new CreditCardPayment(smallCard).pay(order, DATE);
        assertEquals(new BigDecimal("0.00"), smallCard.getAvailableLimit());
    }

    @Test
    void paymentMethodTypeIsCreditCard() {
        assertEquals(PaymentType.CREDIT_CARD, new CreditCardPayment(card).getType());
    }

    @Test
    void payingDoesNotChangeOrderStatus() {
        new CreditCardPayment(card).pay(order, DATE);
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }
}
