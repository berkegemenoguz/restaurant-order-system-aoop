package com.restaurant.payment;

import com.restaurant.customer.Customer;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.exception.PaymentNotAllowedException;
import com.restaurant.exception.VoucherExpiredException;
import com.restaurant.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.beer;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.cola;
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
        customer = ayse();
        order = new Order("O-1", customer, DATE);
        order.addItem(burger(), 2); // 360.00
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
        order.addItem(cola(), 1);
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
        order.addItem(beer(), 1);
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(PaymentNotAllowedException.class, () -> payment.pay(order, DATE));
    }

    @Test
    void refusedAlcoholOrderDoesNotTouchBalance() {
        order.addItem(beer(), 1);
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

    @Test
    void paymentOfWholeBalanceLeavesZero() {
        MealVoucher exact = new MealVoucher("MV-3", new BigDecimal("360.00"), LocalDate.of(2026, 12, 31));
        new MealVoucherPayment(exact).pay(order, DATE);
        assertEquals(new BigDecimal("0.00"), exact.getBalance());
    }

    @Test
    void paymentDayAfterExpiryDateThrowsVoucherExpiredException() {
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(VoucherExpiredException.class, () -> payment.pay(order, voucher.getExpiryDate().plusDays(1)));
    }

    @Test
    void expiredVoucherBalanceIsNotTouched() {
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(VoucherExpiredException.class, () -> payment.pay(order, LocalDate.of(2027, 1, 1)));
        assertEquals(new BigDecimal("500.00"), voucher.getBalance());
    }

    @Test
    void alcoholIsCheckedBeforeExpiry() {
        order.addItem(beer(), 1);
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(PaymentNotAllowedException.class, () -> payment.pay(order, LocalDate.of(2027, 1, 1)));
    }

    @Test
    void voucherWithZeroBalanceThrowsInsufficientPaymentException() {
        MealVoucher empty = new MealVoucher("MV-4", BigDecimal.ZERO, LocalDate.of(2026, 12, 31));
        MealVoucherPayment payment = new MealVoucherPayment(empty);
        assertThrows(InsufficientPaymentException.class, () -> payment.pay(order, DATE));
    }

    @Test
    void alcoholMessageNamesVoucherAndOrder() {
        order.addItem(beer(), 1);
        PaymentNotAllowedException e = assertThrows(PaymentNotAllowedException.class,
                () -> new MealVoucherPayment(voucher).pay(order, DATE));
        assertEquals("Meal voucher MV-100 cannot pay order O-1 because it contains alcoholic drinks", e.getMessage());
    }

    @Test
    void getVoucherReturnsGivenVoucher() {
        assertEquals(voucher, new MealVoucherPayment(voucher).getVoucher());
    }

    @Test
    void payingWithoutDateThrowsInvalidPaymentException() {
        MealVoucherPayment payment = new MealVoucherPayment(voucher);
        assertThrows(InvalidPaymentException.class, () -> payment.pay(order, null));
    }
}
