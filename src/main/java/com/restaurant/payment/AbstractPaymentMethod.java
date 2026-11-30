package com.restaurant.payment;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.order.Order;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Base class of the payment methods.
 * <p>
 * {@link #pay(Order, LocalDate)} is a template method: it does the checks that
 * every payment method needs (order and date given, order not empty) and then
 * lets the subclass apply its own rules in {@link #charge(Order, BigDecimal, LocalDate)}.
 */
public abstract class AbstractPaymentMethod implements PaymentMethod {

    @Override
    public final Payment pay(Order order, LocalDate date) {
        if (order == null) {
            throw new InvalidPaymentException("Order to pay must not be null");
        }
        if (date == null) {
            throw new InvalidPaymentException("Payment date must not be null");
        }
        if (order.isEmpty()) {
            throw new EmptyOrderException("Order " + order.getId() + " has no items and cannot be paid");
        }
        return charge(order, order.getTotal(), date);
    }

    /**
     * Applies the rules of this payment method and takes the money.
     *
     * @param order  the order to pay, never null or empty
     * @param amount the amount to pay, always positive
     * @param date   the payment date, never null
     * @return the receipt of the payment
     */
    protected abstract Payment charge(Order order, BigDecimal amount, LocalDate date);
}
