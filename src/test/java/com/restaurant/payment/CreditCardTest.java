package com.restaurant.payment;

import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreditCardTest {

    private static final String NUMBER = "4111111111111111";
    private static final YearMonth EXPIRY = YearMonth.of(2028, 5);
    private static final BigDecimal LIMIT = new BigDecimal("5000");

    @Test
    void validCardKeepsItsData() {
        CreditCard card = new CreditCard("Ayse Yilmaz", NUMBER, EXPIRY, LIMIT);
        assertEquals("Ayse Yilmaz", card.getHolderName());
        assertEquals(EXPIRY, card.getExpiry());
        assertEquals(new BigDecimal("5000.00"), card.getCreditLimit());
    }

    @Test
    void blankHolderNameThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CreditCard(" ", NUMBER, EXPIRY, LIMIT));
    }

    @Test
    void numberWithFifteenDigitsThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCard("Ayse", "411111111111111", EXPIRY, LIMIT));
    }

    @Test
    void numberWithLettersThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCard("Ayse", "4111-1111-1111-11", EXPIRY, LIMIT));
    }

    @Test
    void nullNumberThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CreditCard("Ayse", null, EXPIRY, LIMIT));
    }

    @Test
    void nullExpiryThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CreditCard("Ayse", NUMBER, null, LIMIT));
    }

    @Test
    void zeroLimitThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCard("Ayse", NUMBER, EXPIRY, BigDecimal.ZERO));
    }
}
