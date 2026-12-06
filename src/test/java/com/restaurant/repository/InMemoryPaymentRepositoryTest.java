package com.restaurant.repository;

import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryPaymentRepositoryTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    private final PaymentRepository repository = new InMemoryPaymentRepository();

    private Payment payment(String orderId) {
        return new Payment(orderId, PaymentType.CASH, new BigDecimal("100.00"), DATE);
    }

    // --- success ---

    @Test
    void newRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void savedPaymentCanBeFoundByOrderId() {
        Payment payment = payment("O-1");
        repository.save(payment);
        assertEquals(Optional.of(payment), repository.findByOrderId("O-1"));
    }

    @Test
    void orderWithoutPaymentGivesEmptyOptional() {
        repository.save(payment("O-1"));
        assertTrue(repository.findByOrderId("O-2").isEmpty());
    }

    @Test
    void findAllKeepsSaveOrder() {
        Payment first = payment("O-2");
        Payment second = payment("O-1");
        repository.save(first);
        repository.save(second);
        assertEquals(List.of(first, second), repository.findAll());
    }

    @Test
    void findAllReturnsReadOnlyList() {
        repository.save(payment("O-1"));
        List<Payment> all = repository.findAll();
        assertThrows(UnsupportedOperationException.class, () -> all.add(payment("O-2")));
    }

    // --- failure ---

    @Test
    void savingNullPaymentThrowsInvalidPaymentException() {
        InvalidPaymentException e = assertThrows(InvalidPaymentException.class, () -> repository.save(null));
        assertEquals("Payment to save must not be null", e.getMessage());
    }

    @Test
    void secondPaymentForSameOrderThrowsInvalidPaymentException() {
        Payment first = payment("O-1");
        repository.save(first);
        InvalidPaymentException e = assertThrows(InvalidPaymentException.class,
                () -> repository.save(payment("O-1")));
        assertEquals("Order O-1 already has a payment", e.getMessage());
        assertEquals(List.of(first), repository.findAll());
    }

    @Test
    void findByBlankOrderIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> repository.findByOrderId(" "));
    }

    @Test
    void findByNullOrderIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> repository.findByOrderId(null));
    }
}
