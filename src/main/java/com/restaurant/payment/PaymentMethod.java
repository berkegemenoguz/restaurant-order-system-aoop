package com.restaurant.payment;

import com.restaurant.exception.PaymentException;
import com.restaurant.order.Order;

import java.time.LocalDate;

/**
 * A way to pay an order (<b>Strategy</b> pattern).
 * <p>
 * Every payment method has its own rules (cash needs enough money, a card
 * must not be expired, ...). The code that pays an order only depends on this
 * interface, so a new payment method can be added without changing it
 * (Open/Closed and Dependency Inversion principles).
 * <p>
 * A payment method only takes the money and returns a receipt; it does not
 * change the status of the order.
 */
public interface PaymentMethod {

    /**
     * Pays the total of the order on the given date.
     *
     * @param order the order to pay
     * @param date  the payment date; the system clock is never read
     * @return the receipt of the payment
     * @throws com.restaurant.exception.InvalidPaymentException if the order or the date is missing, or
     *                                                         the order total is zero
     * @throws com.restaurant.exception.EmptyOrderException     if the order has no items
     * @throws PaymentException                                 if the payment cannot be done with this
     *                                                         method, for example because the money is
     *                                                         not enough or the card is expired
     */
    Payment pay(Order order, LocalDate date);

    /**
     * Returns the type of this payment method.
     *
     * @return the type that is written on the receipts of this method
     */
    PaymentType getType();
}
