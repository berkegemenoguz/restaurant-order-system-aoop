package com.restaurant.repository;

import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.payment.Payment;

import java.util.List;
import java.util.Optional;

/**
 * Stores the receipts of paid orders (<b>Repository</b> pattern). An order is
 * paid at most once, so there is at most one payment per order id.
 */
public interface PaymentRepository {

    /**
     * Saves the payment of an order.
     *
     * @throws InvalidPaymentException if the payment is {@code null} or its
     *                                 order already has a stored payment
     */
    void save(Payment payment);

    /**
     * Returns the payment of the given order, or an empty optional if the
     * order has no stored payment.
     *
     * @throws InvalidOrderException if the order id is {@code null} or blank
     */
    Optional<Payment> findByOrderId(String orderId);

    /**
     * Returns all stored payments in the order they were saved, as a read-only list.
     */
    List<Payment> findAll();
}
