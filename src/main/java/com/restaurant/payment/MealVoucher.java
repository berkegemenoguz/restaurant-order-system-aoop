package com.restaurant.payment;

import com.restaurant.common.Money;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A prepaid meal voucher (meal card) with a code, a balance and an expiry date.
 */
public class MealVoucher {

    private final String code;
    private final LocalDate expiryDate;
    private BigDecimal balance;

    /**
     * Creates a voucher.
     *
     * @param code       the code printed on the voucher
     * @param balance    the money on the voucher, rounded to 2 decimals; zero is allowed
     * @param expiryDate the last day on which the voucher can be used
     * @throws InvalidPaymentException if the code is blank, the balance is missing
     *                                 or negative, or the expiry date is missing
     */
    public MealVoucher(String code, BigDecimal balance, LocalDate expiryDate) {
        if (code == null || code.isBlank()) {
            throw new InvalidPaymentException("Voucher code must not be blank");
        }
        if (balance == null || balance.signum() < 0) {
            throw new InvalidPaymentException("Voucher balance must not be negative, but was " + balance);
        }
        if (expiryDate == null) {
            throw new InvalidPaymentException("Voucher expiry date must not be null");
        }
        this.code = code;
        this.balance = Money.round(balance);
        this.expiryDate = expiryDate;
    }

    /**
     * Returns whether the voucher is expired on the given date. A voucher can
     * still be used on its expiry date.
     *
     * @param date the day to check, usually the payment date
     * @return {@code true} if the date is after the expiry date
     * @throws InvalidPaymentException if the date is null
     */
    public boolean isExpiredOn(LocalDate date) {
        if (date == null) {
            throw new InvalidPaymentException("Date must not be null");
        }
        return date.isAfter(expiryDate);
    }

    /**
     * Returns whether the balance is enough for the given amount.
     *
     * @param amount the amount to check
     * @return {@code true} if the balance is at least the amount
     * @throws InvalidPaymentException if the amount is null
     */
    public boolean hasBalanceFor(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidPaymentException("Amount to check must not be null");
        }
        return balance.compareTo(amount) >= 0;
    }

    /**
     * Takes the given amount from the balance. A refused redemption does not
     * change the balance.
     *
     * @param amount the amount to take
     * @throws InvalidPaymentException      if the amount is missing or not positive
     * @throws InsufficientPaymentException if the balance does not cover the amount
     */
    public void redeem(BigDecimal amount) {
        if (!Money.isPositive(amount)) {
            throw new InvalidPaymentException("Redeemed amount must be greater than zero, but was " + amount);
        }
        if (!hasBalanceFor(amount)) {
            throw new InsufficientPaymentException("Voucher " + code + " has a balance of " + balance
                    + ", which does not cover " + amount);
        }
        balance = Money.round(balance.subtract(amount));
    }

    /**
     * Returns the code printed on the voucher.
     *
     * @return the voucher code
     */
    public String getCode() {
        return code;
    }

    /**
     * Returns the money that is left on the voucher.
     *
     * @return the balance, with 2 decimals
     */
    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * Returns the last day on which the voucher can be used.
     *
     * @return the expiry date
     */
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
}
