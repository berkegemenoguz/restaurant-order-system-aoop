package com.restaurant.payment;

import com.restaurant.common.Money;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.order.Order;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Base class of the payment methods.
 * <p>
 * {@link #pay(Order, LocalDate)} is a template method: it does the checks that
 * every payment method needs (order and date given, order not empty, something
 * left to pay) and then lets the subclass apply its own rules in
 * {@link #charge(Order, BigDecimal, LocalDate)}.
 */
public abstract class AbstractPaymentMethod implements PaymentMethod {

    /**
     * Constructor for the subclasses, which check their own values.
     */
    protected AbstractPaymentMethod() {
    }

    /**
     * Pays the total of the order on the given date. The steps are fixed:
     * <ol>
     *     <li>the order and the date must be given;</li>
     *     <li>the order must have items;</li>
     *     <li>the total must be greater than zero (a fully discounted order has nothing to pay);</li>
     *     <li>{@link #charge(Order, BigDecimal, LocalDate)} applies the rules of the subclass.</li>
     * </ol>
     * The method is {@code final}, so a subclass cannot skip the shared checks.
     * It does not change the status of the order.
     *
     * @param order the order to pay
     * @param date  the payment date; the system clock is never read
     * @return the receipt of the payment
     * @throws InvalidPaymentException if the order or the date is missing, or the total is zero
     * @throws EmptyOrderException     if the order has no items
     * @throws com.restaurant.exception.PaymentException if the rules of the subclass refuse the payment
     */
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
        BigDecimal total = order.getTotal();
        if (!Money.isPositive(total)) {
            throw new InvalidPaymentException("Order " + order.getId() + " has a total of " + total
                    + ", so there is nothing to pay");
        }
        return charge(order, total, date);
    }

    /**
     * Applies the rules of this payment method and takes the money. It is only
     * called by {@link #pay(Order, LocalDate)}, after the shared checks.
     *
     * @param order  the order to pay, never null or empty
     * @param amount the amount to pay, always positive
     * @param date   the payment date, never null
     * @return the receipt of the payment
     */
    protected abstract Payment charge(Order order, BigDecimal amount, LocalDate date);
}
