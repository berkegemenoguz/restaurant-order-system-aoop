package com.restaurant.payment;

import com.restaurant.customer.Customer;
import com.restaurant.exception.CardExpiredException;
import com.restaurant.exception.CardLimitExceededException;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.menu.Food;
import com.restaurant.order.Order;
import com.restaurant.order.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void expiredCardThrowsCardExpiredException() {
        CreditCardPayment payment = new CreditCardPayment(card);
        assertThrows(CardExpiredException.class, () -> payment.pay(order, LocalDate.of(2027, 4, 1)));
    }

    @Test
    void expiredCardIsNotCharged() {
        CreditCardPayment payment = new CreditCardPayment(card);
        assertThrows(CardExpiredException.class, () -> payment.pay(order, LocalDate.of(2027, 4, 1)));
        assertEquals(new BigDecimal("1000.00"), card.getAvailableLimit());
    }

    @Test
    void expiredMessageShowsOnlyMaskedNumber() {
        CreditCardPayment payment = new CreditCardPayment(card);
        CardExpiredException ex = assertThrows(CardExpiredException.class,
                () -> payment.pay(order, LocalDate.of(2027, 4, 1)));
        assertTrue(ex.getMessage().contains("**** **** **** 4444"));
        assertFalse(ex.getMessage().contains("4111222233334444"));
    }

    @Test
    void totalAboveLimitThrowsCardLimitExceededException() {
        CreditCard smallCard = new CreditCard("Ayse", "4111222233334444", YearMonth.of(2027, 3),
                new BigDecimal("359.99"));
        CreditCardPayment payment = new CreditCardPayment(smallCard);
        assertThrows(CardLimitExceededException.class, () -> payment.pay(order, DATE));
    }

    @Test
    void secondPaymentAboveRemainingLimitThrowsCardLimitExceededException() {
        CreditCardPayment payment = new CreditCardPayment(card);
        payment.pay(order, DATE);                           // 640.00 left
        Order second = new Order("O-2", order.getCustomer(), DATE);
        second.addItem(new Food("F-2", "Steak", new BigDecimal("700.00"), 25, false), 1);
        assertThrows(CardLimitExceededException.class, () -> payment.pay(second, DATE));
    }

    @Test
    void nullCardThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CreditCardPayment(null));
    }

    @Test
    void payingEmptyOrderThrowsEmptyOrderException() {
        Order empty = new Order("O-3", order.getCustomer(), DATE);
        CreditCardPayment payment = new CreditCardPayment(card);
        assertThrows(EmptyOrderException.class, () -> payment.pay(empty, DATE));
    }

    @Test
    void payingWithoutDateThrowsInvalidPaymentException() {
        CreditCardPayment payment = new CreditCardPayment(card);
        assertThrows(InvalidPaymentException.class, () -> payment.pay(order, null));
    }
}
