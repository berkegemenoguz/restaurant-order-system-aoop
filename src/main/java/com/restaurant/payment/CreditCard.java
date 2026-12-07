package com.restaurant.payment;

import com.restaurant.common.Money;
import com.restaurant.exception.CardLimitExceededException;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * A credit card used to pay an order: holder name, 16-digit card number,
 * expiry month, credit limit and the part of the limit that is still available.
 */
public class CreditCard {

    private static final String CARD_NUMBER_PATTERN = "\\d{16}";

    private final String holderName;
    private final String number;
    private final YearMonth expiry;
    private final BigDecimal creditLimit;
    private BigDecimal availableLimit;

    /**
     * Creates a card whose available limit is its whole credit limit.
     *
     * @param holderName  the name on the card
     * @param number      the card number, exactly 16 digits without spaces
     * @param expiry      the last month in which the card can be used
     * @param creditLimit the credit limit, rounded to 2 decimals
     * @throws InvalidPaymentException if a value is missing, the number does not
     *                                 have 16 digits or the limit is not positive
     */
    public CreditCard(String holderName, String number, YearMonth expiry, BigDecimal creditLimit) {
        if (holderName == null || holderName.isBlank()) {
            throw new InvalidPaymentException("Card holder name must not be blank");
        }
        if (number == null || !number.matches(CARD_NUMBER_PATTERN)) {
            throw new InvalidPaymentException("Card number must have exactly 16 digits");
        }
        if (expiry == null) {
            throw new InvalidPaymentException("Card expiry must not be null");
        }
        if (!Money.isPositive(creditLimit)) {
            throw new InvalidPaymentException("Credit limit must be greater than zero, but was " + creditLimit);
        }
        this.holderName = holderName;
        this.number = number;
        this.expiry = expiry;
        this.creditLimit = Money.round(creditLimit);
        this.availableLimit = this.creditLimit;
    }

    /**
     * Returns whether the available limit is enough for the given amount.
     *
     * @param amount the amount to check
     * @return {@code true} if the available limit is at least the amount
     * @throws InvalidPaymentException if the amount is null
     */
    public boolean hasAvailableLimitFor(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidPaymentException("Amount to check must not be null");
        }
        return availableLimit.compareTo(amount) >= 0;
    }

    /**
     * Returns whether the card is expired on the given date. A card can be used
     * until the last day of its expiry month.
     *
     * @param date the day to check, usually the payment date
     * @return {@code true} if the date is after the last day of the expiry month
     * @throws InvalidPaymentException if the date is null
     */
    public boolean isExpiredOn(LocalDate date) {
        if (date == null) {
            throw new InvalidPaymentException("Date must not be null");
        }
        return date.isAfter(expiry.atEndOfMonth());
    }

    /**
     * Charges the given amount to the card and reduces its available limit.
     * A refused charge does not change the limit.
     *
     * @param amount the amount to charge
     * @throws InvalidPaymentException     if the amount is missing or not positive
     * @throws CardLimitExceededException if the available limit does not cover the amount
     */
    public void charge(BigDecimal amount) {
        if (!Money.isPositive(amount)) {
            throw new InvalidPaymentException("Charged amount must be greater than zero, but was " + amount);
        }
        if (!hasAvailableLimitFor(amount)) {
            throw new CardLimitExceededException("Card " + getMaskedNumber() + " has an available limit of "
                    + availableLimit + ", which does not cover " + amount);
        }
        availableLimit = Money.round(availableLimit.subtract(amount));
    }

    /**
     * Returns the card number with only the last 4 digits visible,
     * e.g. {@code **** **** **** 1111}. The full number is never exposed.
     *
     * @return the masked card number
     */
    public String getMaskedNumber() {
        return "**** **** **** " + number.substring(number.length() - 4);
    }

    /**
     * Returns the name on the card.
     *
     * @return the holder name
     */
    public String getHolderName() {
        return holderName;
    }

    /**
     * Returns the last month in which the card can be used.
     *
     * @return the expiry month
     */
    public YearMonth getExpiry() {
        return expiry;
    }

    /**
     * Returns the credit limit the card was created with.
     *
     * @return the credit limit, with 2 decimals
     */
    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    /**
     * Returns the part of the credit limit that has not been used yet.
     *
     * @return the available limit, with 2 decimals
     */
    public BigDecimal getAvailableLimit() {
        return availableLimit;
    }
}
