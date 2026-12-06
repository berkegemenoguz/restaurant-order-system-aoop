package com.restaurant.common;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoneyTest {

    @Test
    void roundUsesTwoDecimals() {
        assertEquals(new BigDecimal("12.30"), Money.round(new BigDecimal("12.3")));
    }

    @Test
    void roundRoundsHalfUp() {
        assertEquals(new BigDecimal("10.01"), Money.round(new BigDecimal("10.005")));
    }

    @Test
    void roundRoundsDownBelowHalf() {
        assertEquals(new BigDecimal("10.00"), Money.round(new BigDecimal("10.004")));
    }

    @Test
    void zeroHasTwoDecimals() {
        assertEquals(new BigDecimal("0.00"), Money.ZERO);
    }

    @Test
    void positiveAmountIsPositive() {
        assertTrue(Money.isPositive(new BigDecimal("0.01")));
    }

    @Test
    void zeroIsNotPositive() {
        assertFalse(Money.isPositive(BigDecimal.ZERO));
    }

    @Test
    void negativeAmountIsNotPositive() {
        assertFalse(Money.isPositive(new BigDecimal("-1")));
    }

    @Test
    void nullIsNotPositive() {
        assertFalse(Money.isPositive(null));
    }

    @Test
    void roundingMissingAmountThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class, () -> Money.round(null));
        assertEquals("Amount to round must not be null", e.getMessage());
    }
}
