package com.restaurant.payment;

import com.restaurant.exception.CardLimitExceededException;
import com.restaurant.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void cardIsNotExpiredBeforeExpiryMonth() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertFalse(card.isExpiredOn(LocalDate.of(2028, 4, 30)));
    }

    @Test
    void cardIsNotExpiredOnLastDayOfExpiryMonth() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertFalse(card.isExpiredOn(LocalDate.of(2028, 5, 31)));
    }

    @Test
    void cardIsExpiredOnFirstDayAfterExpiryMonth() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertTrue(card.isExpiredOn(LocalDate.of(2028, 6, 1)));
    }

    @Test
    void expiryCheckWithNullDateThrowsInvalidPaymentException() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertThrows(InvalidPaymentException.class, () -> card.isExpiredOn(null));
    }

    @Test
    void maskedNumberShowsOnlyLastFourDigits() {
        CreditCard card = new CreditCard("Ayse", "4111222233334444", EXPIRY, LIMIT);
        assertEquals("**** **** **** 4444", card.getMaskedNumber());
    }

    @Test
    void maskedNumberDoesNotContainFullNumber() {
        CreditCard card = new CreditCard("Ayse", "4111222233334444", EXPIRY, LIMIT);
        assertFalse(card.getMaskedNumber().contains("4111222233334444"));
    }

    @Test
    void newCardHasWholeLimitAvailable() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertEquals(new BigDecimal("5000.00"), card.getAvailableLimit());
    }

    @Test
    void limitIsEnoughForAmountEqualToLimit() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertTrue(card.hasAvailableLimitFor(new BigDecimal("5000.00")));
    }

    @Test
    void limitIsNotEnoughForAmountAboveLimit() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertFalse(card.hasAvailableLimitFor(new BigDecimal("5000.01")));
    }

    @Test
    void chargeReducesAvailableLimit() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        card.charge(new BigDecimal("1200.50"));
        assertEquals(new BigDecimal("3799.50"), card.getAvailableLimit());
    }

    @Test
    void chargeDoesNotChangeCreditLimit() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        card.charge(new BigDecimal("1000"));
        assertEquals(new BigDecimal("5000.00"), card.getCreditLimit());
    }

    @Test
    void chargeAboveAvailableLimitThrowsCardLimitExceededException() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        card.charge(new BigDecimal("4000"));
        assertThrows(CardLimitExceededException.class, () -> card.charge(new BigDecimal("1000.01")));
    }

    @Test
    void failedChargeKeepsAvailableLimit() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertThrows(CardLimitExceededException.class, () -> card.charge(new BigDecimal("6000")));
        assertEquals(new BigDecimal("5000.00"), card.getAvailableLimit());
    }

    @Test
    void chargingZeroThrowsInvalidPaymentException() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertThrows(InvalidPaymentException.class, () -> card.charge(BigDecimal.ZERO));
    }

    @Test
    void nullHolderNameThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CreditCard(null, NUMBER, EXPIRY, LIMIT));
    }

    @Test
    void numberWithSeventeenDigitsThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCard("Ayse", NUMBER + "1", EXPIRY, LIMIT));
    }

    @Test
    void numberWithSpacesThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCard("Ayse", "4111 1111 1111 1111", EXPIRY, LIMIT));
    }

    @Test
    void negativeLimitThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> new CreditCard("Ayse", NUMBER, EXPIRY, new BigDecimal("-1")));
    }

    @Test
    void nullLimitThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> new CreditCard("Ayse", NUMBER, EXPIRY, null));
    }

    @Test
    void limitIsNotEnoughForOneCentAboveLimit() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertFalse(card.hasAvailableLimitFor(new BigDecimal("5000.01")));
    }

    @Test
    void chargingWholeLimitLeavesZero() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        card.charge(new BigDecimal("5000.00"));
        assertEquals(new BigDecimal("0.00"), card.getAvailableLimit());
    }

    @Test
    void chargingNegativeAmountThrowsInvalidPaymentException() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertThrows(InvalidPaymentException.class, () -> card.charge(new BigDecimal("-1")));
    }

    @Test
    void chargingNullAmountThrowsInvalidPaymentException() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        assertThrows(InvalidPaymentException.class, () -> card.charge(null));
    }

    @Test
    void limitIsRoundedToTwoDecimals() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, new BigDecimal("99.995"));
        assertEquals(new BigDecimal("100.00"), card.getCreditLimit());
    }

    @Test
    void limitCheckWithNullAmountThrowsInvalidPaymentException() {
        CreditCard card = new CreditCard("Ayse", NUMBER, EXPIRY, LIMIT);
        InvalidPaymentException e = assertThrows(InvalidPaymentException.class,
                () -> card.hasAvailableLimitFor(null));
        assertEquals("Amount to check must not be null", e.getMessage());
    }
}
