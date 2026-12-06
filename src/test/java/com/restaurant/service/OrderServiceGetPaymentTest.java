package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.event.OrderEventPublisher;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.CreditCard;
import com.restaurant.payment.CreditCardPayment;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentType;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.repository.InMemoryPaymentRepository;
import com.restaurant.repository.OrderRepository;
import com.restaurant.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.menuOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceGetPaymentTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    private final OrderRepository orders = new InMemoryOrderRepository();
    private final PaymentRepository payments = new InMemoryPaymentRepository();
    private final Customer customer = ayse();

    private Menu menu;
    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        menu = menuOf(burger());
        service = new OrderService(menu, orders, payments, new SequentialOrderIdGenerator(),
                new OrderEventPublisher());
        order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 2); // 360.00
    }

    // --- success ---

    @Test
    void paymentOfPaidOrderCanBeReadAgain() {
        Payment receipt = service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), DATE);
        assertSame(receipt, service.getPaymentFor(order.getId()));
    }

    @Test
    void paymentIsStoredInThePaymentRepository() {
        Payment receipt = service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), DATE);
        assertEquals(Optional.of(receipt), payments.findByOrderId(order.getId()));
    }

    @Test
    void storedPaymentKeepsTypeAmountAndReference() {
        CreditCard card = new CreditCard("Ayse Yilmaz", "4111222233334444", YearMonth.of(2027, 3),
                new BigDecimal("1000"));
        service.payOrder(order.getId(), new CreditCardPayment(card), DATE);

        Payment stored = service.getPaymentFor(order.getId());
        assertEquals(PaymentType.CREDIT_CARD, stored.getType());
        assertEquals(new BigDecimal("360.00"), stored.getAmount());
        assertEquals(Optional.of("**** **** **** 4444"), stored.getReference());
    }

    @Test
    void eachPaidOrderHasItsOwnPayment() {
        Order other = service.createOrder(customer, DATE);
        service.addItem(other.getId(), "F-1", 1);
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), DATE);
        service.payOrder(other.getId(), new CashPayment(new BigDecimal("200")), DATE);

        assertEquals(new BigDecimal("360.00"), service.getPaymentFor(order.getId()).getAmount());
        assertEquals(new BigDecimal("180.00"), service.getPaymentFor(other.getId()).getAmount());
        assertEquals(2, payments.findAll().size());
    }

    @Test
    void shortConstructorStillStoresPayments() {
        OrderService plain = new OrderService(menu, orders, new SequentialOrderIdGenerator("P-", 1));
        Order plainOrder = plain.createOrder(customer, DATE);
        plain.addItem(plainOrder.getId(), "F-1", 1);
        Payment receipt = plain.payOrder(plainOrder.getId(), new CashPayment(new BigDecimal("200")), DATE);
        assertSame(receipt, plain.getPaymentFor(plainOrder.getId()));
    }

    // --- failure ---

    @Test
    void paymentOfOpenOrderThrowsInvalidOrderStateException() {
        InvalidOrderStateException e = assertThrows(InvalidOrderStateException.class,
                () -> service.getPaymentFor(order.getId()));
        assertEquals("Order O-1 has no payment because it is OPEN", e.getMessage());
    }

    @Test
    void paymentOfCancelledOrderThrowsInvalidOrderStateException() {
        service.cancelOrder(order.getId(), DATE);
        InvalidOrderStateException e = assertThrows(InvalidOrderStateException.class,
                () -> service.getPaymentFor(order.getId()));
        assertEquals("Order O-1 has no payment because it is CANCELLED", e.getMessage());
    }

    @Test
    void failedPaymentIsNotStored() {
        assertThrows(InsufficientPaymentException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("100")), DATE));
        assertTrue(payments.findAll().isEmpty());
        assertThrows(InvalidOrderStateException.class, () -> service.getPaymentFor(order.getId()));
    }

    @Test
    void paymentOfUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.getPaymentFor("O-99"));
    }

    @Test
    void secondPaymentAttemptDoesNotReplaceTheStoredPayment() {
        Payment receipt = service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), DATE);
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("500")), DATE));
        assertEquals(List.of(receipt), payments.findAll());
    }

    @Test
    void missingPaymentRepositoryThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(menu, orders, null, new SequentialOrderIdGenerator(),
                        new OrderEventPublisher()));
        assertEquals("Payment repository must not be null", e.getMessage());
    }
}
