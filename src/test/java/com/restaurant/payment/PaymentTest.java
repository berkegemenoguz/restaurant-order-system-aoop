package com.restaurant.payment;

import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 30);
    private static final BigDecimal AMOUNT = new BigDecimal("250.00");

    @Test
    void paymentKeepsItsData() {
        Payment payment = new Payment("O-1", PaymentType.CASH, AMOUNT, DATE);
        assertEquals("O-1", payment.getOrderId());
        assertEquals(PaymentType.CASH, payment.getType());
        assertEquals(AMOUNT, payment.getAmount());
        assertEquals(DATE, payment.getDate());
    }

    @Test
    void amountIsRoundedToTwoDecimals() {
        Payment payment = new Payment("O-1", PaymentType.CASH, new BigDecimal("99.999"), DATE);
        assertEquals(new BigDecimal("100.00"), payment.getAmount());
    }

    @Test
    void blankOrderIdThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new Payment(" ", PaymentType.CASH, AMOUNT, DATE));
    }

    @Test
    void nullTypeThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new Payment("O-1", null, AMOUNT, DATE));
    }

    @Test
    void zeroAmountThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new Payment("O-1", PaymentType.CASH, BigDecimal.ZERO, DATE));
    }

    @Test
    void nullDateThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new Payment("O-1", PaymentType.CASH, AMOUNT, null));
    }

    @Test
    void paymentWithoutChangeHasZeroChange() {
        Payment payment = new Payment("O-1", PaymentType.CASH, AMOUNT, DATE);
        assertEquals(new BigDecimal("0.00"), payment.getChange());
    }

    @Test
    void paymentKeepsGivenChange() {
        Payment payment = new Payment("O-1", PaymentType.CASH, AMOUNT, DATE, new BigDecimal("50"));
        assertEquals(new BigDecimal("50.00"), payment.getChange());
    }

    @Test
    void negativeChangeThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new Payment("O-1", PaymentType.CASH, AMOUNT, DATE, new BigDecimal("-1")));
    }
}
