package com.restaurant.payment;

import com.restaurant.exception.PaymentException;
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
    void blankOrderIdThrowsPaymentException() {
        assertThrows(PaymentException.class, () -> new Payment(" ", PaymentType.CASH, AMOUNT, DATE));
    }

    @Test
    void nullTypeThrowsPaymentException() {
        assertThrows(PaymentException.class, () -> new Payment("O-1", null, AMOUNT, DATE));
    }

    @Test
    void zeroAmountThrowsPaymentException() {
        assertThrows(PaymentException.class, () -> new Payment("O-1", PaymentType.CASH, BigDecimal.ZERO, DATE));
    }

    @Test
    void nullDateThrowsPaymentException() {
        assertThrows(PaymentException.class, () -> new Payment("O-1", PaymentType.CASH, AMOUNT, null));
    }
}
