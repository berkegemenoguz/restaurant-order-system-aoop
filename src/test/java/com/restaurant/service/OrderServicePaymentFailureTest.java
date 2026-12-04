package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.exception.CardExpiredException;
import com.restaurant.exception.CardLimitExceededException;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.exception.PaymentNotAllowedException;
import com.restaurant.exception.VoucherExpiredException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.OrderStatus;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.CreditCard;
import com.restaurant.payment.CreditCardPayment;
import com.restaurant.payment.MealVoucher;
import com.restaurant.payment.MealVoucherPayment;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A payment that fails must not change anything: the order stays open, no money
 * is taken from the card or the voucher, and the order can be paid again.
 */
class OrderServicePaymentFailureTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    private final OrderRepository repository = new InMemoryOrderRepository();
    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private Menu menu;
    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        menu.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false));
        menu.addItem(new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false));
        service = new OrderService(menu, repository, new SequentialOrderIdGenerator());
        order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 2); // 360.00
        service.addItem(order.getId(), "S-1", 1); //  90.00
    }

    private CreditCard card(String limit, YearMonth expiry) {
        return new CreditCard("Ayse Yilmaz", "4111222233334444", expiry, new BigDecimal(limit));
    }

    private OrderStatus statusOfOrder() {
        return repository.findById(order.getId()).getStatus();
    }

    @Test
    void notEnoughCashKeepsOrderOpen() {
        assertThrows(InsufficientPaymentException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), DATE));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
    }

    @Test
    void cardOverLimitKeepsOrderOpenAndLimitUnchanged() {
        CreditCard card = card("300", YearMonth.of(2027, 3));
        assertThrows(CardLimitExceededException.class,
                () -> service.payOrder(order.getId(), new CreditCardPayment(card), DATE));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
        assertEquals(new BigDecimal("300.00"), card.getAvailableLimit());
    }

    @Test
    void expiredCardKeepsOrderOpenAndLimitUnchanged() {
        CreditCard card = card("1000", YearMonth.of(2026, 11));
        assertThrows(CardExpiredException.class,
                () -> service.payOrder(order.getId(), new CreditCardPayment(card), DATE));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
        assertEquals(new BigDecimal("1000.00"), card.getAvailableLimit());
    }

    @Test
    void voucherWithoutEnoughBalanceKeepsOrderOpenAndBalanceUnchanged() {
        MealVoucher voucher = new MealVoucher("MV-1", new BigDecimal("200"), LocalDate.of(2027, 1, 31));
        assertThrows(InsufficientPaymentException.class,
                () -> service.payOrder(order.getId(), new MealVoucherPayment(voucher), DATE));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
        assertEquals(new BigDecimal("200.00"), voucher.getBalance());
    }

    @Test
    void expiredVoucherKeepsOrderOpenAndBalanceUnchanged() {
        MealVoucher voucher = new MealVoucher("MV-1", new BigDecimal("500"), LocalDate.of(2026, 12, 3));
        assertThrows(VoucherExpiredException.class,
                () -> service.payOrder(order.getId(), new MealVoucherPayment(voucher), DATE));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
        assertEquals(new BigDecimal("500.00"), voucher.getBalance());
    }

    @Test
    void voucherCannotPayForAlcoholAndOrderStaysOpen() {
        menu.addItem(new Drink("D-2", "Beer", new BigDecimal("100.00"), 500, true));
        service.addItem(order.getId(), "D-2", 1);
        MealVoucher voucher = new MealVoucher("MV-1", new BigDecimal("1000"), LocalDate.of(2027, 1, 31));
        assertThrows(PaymentNotAllowedException.class,
                () -> service.payOrder(order.getId(), new MealVoucherPayment(voucher), DATE));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
        assertEquals(new BigDecimal("1000.00"), voucher.getBalance());
    }

    @Test
    void orderCanBePaidWithAnotherMethodAfterAFailedPayment() {
        CreditCard card = card("300", YearMonth.of(2027, 3));
        assertThrows(CardLimitExceededException.class,
                () -> service.payOrder(order.getId(), new CreditCardPayment(card), DATE));

        service.payOrder(order.getId(), new CashPayment(new BigDecimal("450")), DATE);

        assertEquals(OrderStatus.PAID, statusOfOrder());
    }

    @Test
    void paidOrderCannotBePaidAgainAndCardIsNotCharged() {
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("450")), DATE);
        CreditCard card = card("1000", YearMonth.of(2027, 3));
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new CreditCardPayment(card), DATE));
        assertEquals(new BigDecimal("1000.00"), card.getAvailableLimit());
    }

    @Test
    void cancelledOrderCannotBePaidAndVoucherIsNotRedeemed() {
        repository.findById(order.getId()).cancel();
        MealVoucher voucher = new MealVoucher("MV-1", new BigDecimal("500"), LocalDate.of(2027, 1, 31));
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new MealVoucherPayment(voucher), DATE));
        assertEquals(OrderStatus.CANCELLED, statusOfOrder());
        assertEquals(new BigDecimal("500.00"), voucher.getBalance());
    }

    @Test
    void nullPaymentMethodIsRejected() {
        assertThrows(InvalidPaymentException.class, () -> service.payOrder(order.getId(), null, DATE));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
    }

    @Test
    void nullPaymentDateIsRejected() {
        assertThrows(InvalidPaymentException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("450")), null));
        assertEquals(OrderStatus.OPEN, statusOfOrder());
    }

    @Test
    void emptyOrderCannotBePaid() {
        Order empty = service.createOrder(customer, DATE);
        assertThrows(EmptyOrderException.class,
                () -> service.payOrder(empty.getId(), new CashPayment(new BigDecimal("100")), DATE));
        assertEquals(OrderStatus.OPEN, repository.findById(empty.getId()).getStatus());
    }

    @Test
    void unknownOrderCannotBePaid() {
        assertThrows(OrderNotFoundException.class,
                () -> service.payOrder("O-99", new CashPayment(new BigDecimal("100")), DATE));
    }
}
