package com.restaurant.payment;

import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealVoucherTest {

    private static final LocalDate EXPIRY = LocalDate.of(2026, 12, 31);
    private static final BigDecimal BALANCE = new BigDecimal("500");

    @Test
    void voucherKeepsItsData() {
        MealVoucher voucher = new MealVoucher("MV-100", BALANCE, EXPIRY);
        assertEquals("MV-100", voucher.getCode());
        assertEquals(new BigDecimal("500.00"), voucher.getBalance());
        assertEquals(EXPIRY, voucher.getExpiryDate());
    }

    @Test
    void zeroBalanceIsAllowed() {
        assertEquals(new BigDecimal("0.00"), new MealVoucher("MV-1", BigDecimal.ZERO, EXPIRY).getBalance());
    }

    @Test
    void blankCodeThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new MealVoucher("", BALANCE, EXPIRY));
    }

    @Test
    void negativeBalanceThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new MealVoucher("MV-1", new BigDecimal("-1"), EXPIRY));
    }

    @Test
    void nullExpiryDateThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new MealVoucher("MV-1", BALANCE, null));
    }

    @Test
    void voucherIsNotExpiredOnExpiryDate() {
        assertFalse(new MealVoucher("MV-1", BALANCE, EXPIRY).isExpiredOn(EXPIRY));
    }

    @Test
    void voucherIsExpiredTheDayAfterExpiryDate() {
        assertTrue(new MealVoucher("MV-1", BALANCE, EXPIRY).isExpiredOn(LocalDate.of(2027, 1, 1)));
    }

    @Test
    void expiryCheckWithNullDateThrowsInvalidPaymentException() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        assertThrows(InvalidPaymentException.class, () -> voucher.isExpiredOn(null));
    }

    @Test
    void balanceIsEnoughForEqualAmount() {
        assertTrue(new MealVoucher("MV-1", BALANCE, EXPIRY).hasBalanceFor(new BigDecimal("500.00")));
    }

    @Test
    void balanceIsNotEnoughForLargerAmount() {
        assertFalse(new MealVoucher("MV-1", BALANCE, EXPIRY).hasBalanceFor(new BigDecimal("500.01")));
    }

    @Test
    void redeemReducesBalance() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        voucher.redeem(new BigDecimal("120.25"));
        assertEquals(new BigDecimal("379.75"), voucher.getBalance());
    }

    @Test
    void redeemAboveBalanceThrowsInsufficientPaymentException() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        assertThrows(InsufficientPaymentException.class, () -> voucher.redeem(new BigDecimal("500.01")));
    }

    @Test
    void redeemingZeroThrowsInvalidPaymentException() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        assertThrows(InvalidPaymentException.class, () -> voucher.redeem(BigDecimal.ZERO));
    }

    @Test
    void nullCodeThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new MealVoucher(null, BALANCE, EXPIRY));
    }

    @Test
    void nullBalanceThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new MealVoucher("MV-1", null, EXPIRY));
    }

    @Test
    void voucherIsNotExpiredBeforeExpiryDate() {
        assertFalse(new MealVoucher("MV-1", BALANCE, EXPIRY).isExpiredOn(EXPIRY.minusDays(1)));
    }

    @Test
    void redeemingWholeBalanceLeavesZero() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        voucher.redeem(new BigDecimal("500.00"));
        assertEquals(new BigDecimal("0.00"), voucher.getBalance());
    }

    @Test
    void balanceIsNotEnoughForOneCentMore() {
        assertFalse(new MealVoucher("MV-1", BALANCE, EXPIRY).hasBalanceFor(new BigDecimal("500.01")));
    }

    @Test
    void failedRedeemKeepsBalance() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        assertThrows(InsufficientPaymentException.class, () -> voucher.redeem(new BigDecimal("600")));
        assertEquals(new BigDecimal("500.00"), voucher.getBalance());
    }

    @Test
    void insufficientBalanceMessageShowsCodeAndBalance() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        InsufficientPaymentException e = assertThrows(InsufficientPaymentException.class,
                () -> voucher.redeem(new BigDecimal("600.00")));
        assertEquals("Voucher MV-1 has a balance of 500.00, which does not cover 600.00", e.getMessage());
    }

    @Test
    void redeemingNegativeAmountThrowsInvalidPaymentException() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        assertThrows(InvalidPaymentException.class, () -> voucher.redeem(new BigDecimal("-5")));
    }

    @Test
    void balanceIsRoundedToTwoDecimals() {
        assertEquals(new BigDecimal("10.01"), new MealVoucher("MV-1", new BigDecimal("10.005"), EXPIRY).getBalance());
    }

    @Test
    void balanceCheckWithNullAmountThrowsInvalidPaymentException() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        assertThrows(InvalidPaymentException.class, () -> voucher.hasBalanceFor(null));
    }

    @Test
    void redeemingNullAmountThrowsInvalidPaymentException() {
        MealVoucher voucher = new MealVoucher("MV-1", BALANCE, EXPIRY);
        assertThrows(InvalidPaymentException.class, () -> voucher.redeem(null));
    }
}
