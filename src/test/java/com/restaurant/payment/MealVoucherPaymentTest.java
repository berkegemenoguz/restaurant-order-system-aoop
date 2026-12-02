package com.restaurant.payment;

import com.restaurant.customer.Customer;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.exception.PaymentNotAllowedException;
import com.restaurant.exception.VoucherExpiredException;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MealVoucherPaymentTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 2);

    private MealVoucher voucher;
    private Customer customer;
    private Order order;

    @BeforeEach
    void setUp() {
        voucher = new MealVoucher("MV-100", new BigDecimal("500"), LocalDate.of(2026, 12, 31));
        customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));
        order = new Order("O-1", customer, DATE);
        order.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false), 2); // 360.00
    }

    @Test
    void paymentAmountIsOrderTotal() {
        Payment payment = new MealVoucherPayment(voucher).pay(order, DATE);
        assertEquals(new BigDecimal("360.00"), payment.getAmount());
    }

    @Test
    void receiptHasMealVoucherTypeAndCode() {
        Payment payment = new MealVoucherPayment(voucher).pay(order, DATE);
        assertEquals(PaymentType.MEAL_VOUCHER, payment.getType());
        assertEquals("MV-100", payment.getReference().orElseThrow());
    }

    @Test
    void paymentReducesVoucherBalance() {
        new MealVoucherPayment(voucher).pay(order, DATE);
        assertEquals(new BigDecimal("140.00"), voucher.getBalance());
    }

    @Test
    void paymentOnExpiryDateSucceeds() {
        Payment payment = new MealVoucherPayment(voucher).pay(order, LocalDate.of(2026, 12, 31));
        assertEquals(new BigDecimal("360.00"), payment.getAmount());
    }

    @Test
    void orderWithNonAlcoholicDrinkCanBePaid() {
        order.addItem(new Drink("D-1", "Cola", new BigDecimal("40.00"), 330, false), 1);
        Payment payment = new MealVoucherPayment(voucher).pay(order, DATE);
        assertEquals(new BigDecimal("400.00"), payment.getAmount());
    }

    @Test
    void expiredVoucherThrowsVoucherExpiredException() {
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(VoucherExpiredException.class, () -> payment.pay(order, LocalDate.of(2027, 1, 1)));
    }

    @Test
    void notEnoughBalanceThrowsInsufficientPaymentException() {
        MealVoucher small = new MealVoucher("MV-2", new BigDecimal("359.99"), LocalDate.of(2026, 12, 31));
        MealVoucherPayment payment = new MealVoucherPayment(small);
        assertThrows(InsufficientPaymentException.class, () -> payment.pay(order, DATE));
    }

    @Test
    void orderWithAlcoholThrowsPaymentNotAllowedException() {
        order.addItem(new Drink("D-2", "Beer", new BigDecimal("100.00"), 500, true), 1);
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(PaymentNotAllowedException.class, () -> payment.pay(order, DATE));
    }

    @Test
    void refusedAlcoholOrderDoesNotTouchBalance() {
        order.addItem(new Drink("D-2", "Beer", new BigDecimal("100.00"), 500, true), 1);
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(PaymentNotAllowedException.class, () -> payment.pay(order, DATE));
        assertEquals(new BigDecimal("500.00"), voucher.getBalance());
    }

    @Test
    void nullVoucherThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new MealVoucherPayment(null));
    }

    @Test
    void payingEmptyOrderThrowsEmptyOrderException() {
        Order empty = new Order("O-2", customer, DATE);
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(EmptyOrderException.class, () -> payment.pay(empty, DATE));
    }
}
