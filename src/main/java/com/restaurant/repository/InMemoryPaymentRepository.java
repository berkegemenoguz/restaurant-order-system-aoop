package com.restaurant.repository;

import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.payment.Payment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A {@link PaymentRepository} that keeps payments in a map in memory, keyed
 * by order id and in the order they were saved.
 */
public class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<String, Payment> payments = new LinkedHashMap<>();

    /**
     * @throws InvalidPaymentException if the payment is {@code null} or its
     *                                 order already has a stored payment
     */
    @Override
    public void save(Payment payment) {
        if (payment == null) {
            throw new InvalidPaymentException("Payment to save must not be null");
        }
        if (payments.containsKey(payment.getOrderId())) {
            throw new InvalidPaymentException("Order " + payment.getOrderId() + " already has a payment");
        }
        payments.put(payment.getOrderId(), payment);
    }

    /**
     * @throws InvalidOrderException if the id is {@code null} or blank
     */
    @Override
    public Optional<Payment> findByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("Order id must not be blank");
        }
        return Optional.ofNullable(payments.get(orderId));
    }

    @Override
    public List<Payment> findAll() {
        return List.copyOf(payments.values());
    }
}
