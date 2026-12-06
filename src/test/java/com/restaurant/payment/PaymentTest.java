package com.restaurant.payment;

import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void newPaymentHasNoReference() {
        Payment payment = new Payment("O-1", PaymentType.CASH, AMOUNT, DATE);
        assertTrue(payment.getReference().isEmpty());
    }

    @Test
    void withReferenceReturnsCopyWithReference() {
        Payment payment = new Payment("O-1", PaymentType.CREDIT_CARD, AMOUNT, DATE);
        Payment withRef = payment.withReference("**** **** **** 1111");
        assertEquals("**** **** **** 1111", withRef.getReference().orElseThrow());
        assertNotSame(payment, withRef);
    }

    @Test
    void withReferenceKeepsOtherData() {
        Payment withRef = new Payment("O-1", PaymentType.CREDIT_CARD, AMOUNT, DATE).withReference("REF");
        assertEquals("O-1", withRef.getOrderId());
        assertEquals(AMOUNT, withRef.getAmount());
        assertEquals(DATE, withRef.getDate());
    }

    @Test
    void blankReferenceThrowsInvalidPaymentException() {
        Payment payment = new Payment("O-1", PaymentType.CASH, AMOUNT, DATE);
        assertThrows(InvalidPaymentException.class, () -> payment.withReference(" "));
    }

    @Test
    void nullOrderIdThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new Payment(null, PaymentType.CASH, AMOUNT, DATE));
    }

    @Test
    void negativeAmountThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new Payment("O-1", PaymentType.CASH, new BigDecimal("-1"), DATE));
    }

    @Test
    void nullAmountThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new Payment("O-1", PaymentType.CASH, null, DATE));
    }

    @Test
    void nullChangeThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new Payment("O-1", PaymentType.CASH, AMOUNT, DATE, null));
    }

    @Test
    void zeroChangeIsAllowed() {
        assertEquals(new BigDecimal("0.00"),
                new Payment("O-1", PaymentType.CASH, AMOUNT, DATE, BigDecimal.ZERO).getChange());
    }

    @Test
    void changeIsRoundedToTwoDecimals() {
        Payment payment = new Payment("O-1", PaymentType.CASH, AMOUNT, DATE, new BigDecimal("4.995"));
        assertEquals(new BigDecimal("5.00"), payment.getChange());
    }

    @Test
    void nullReferenceThrowsInvalidPaymentException() {
        Payment payment = new Payment("O-1", PaymentType.CREDIT_CARD, AMOUNT, DATE);
        assertThrows(InvalidPaymentException.class, () -> payment.withReference(null));
    }

    @Test
    void withReferenceDoesNotChangeOriginal() {
        Payment payment = new Payment("O-1", PaymentType.CREDIT_CARD, AMOUNT, DATE);
        payment.withReference("**** **** **** 1111");
        assertTrue(payment.getReference().isEmpty());
    }
}
