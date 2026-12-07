package com.restaurant.payment;

import com.restaurant.common.Money;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.order.Order;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payment in cash. The customer hands over an amount of money (the tendered
 * amount), which must cover the order total; the difference is given back as change.
 */
public class CashPayment extends AbstractPaymentMethod {

    private final BigDecimal tenderedAmount;

    /**
     * Creates a cash payment with the money the customer hands over. The
     * amount is rounded to 2 decimals.
     *
     * @param tenderedAmount the money handed over by the customer
     * @throws InvalidPaymentException if the amount is missing or not positive
     */
    public CashPayment(BigDecimal tenderedAmount) {
        if (!Money.isPositive(tenderedAmount)) {
            throw new InvalidPaymentException("Tendered cash must be greater than zero, but was " + tenderedAmount);
        }
        this.tenderedAmount = Money.round(tenderedAmount);
    }

    /**
     * Takes the total from the tendered amount and gives back the rest as change.
     *
     * @throws InsufficientPaymentException if the tendered amount does not cover the total
     */
    @Override
    protected Payment charge(Order order, BigDecimal amount, LocalDate date) {
        if (tenderedAmount.compareTo(amount) < 0) {
            throw new InsufficientPaymentException("Tendered cash " + tenderedAmount
                    + " does not cover the total " + amount + " of order " + order.getId());
        }
        BigDecimal change = tenderedAmount.subtract(amount);
        return new Payment(order.getId(), getType(), amount, date, change);
    }

    /**
     * @return {@link PaymentType#CASH}
     */
    @Override
    public PaymentType getType() {
        return PaymentType.CASH;
    }

    /**
     * Returns the money handed over by the customer.
     *
     * @return the tendered amount, with 2 decimals
     */
    public BigDecimal getTenderedAmount() {
        return tenderedAmount;
    }
}
