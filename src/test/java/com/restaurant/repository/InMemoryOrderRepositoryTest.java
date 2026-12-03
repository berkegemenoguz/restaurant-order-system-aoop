package com.restaurant.repository;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryOrderRepositoryTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 3);

    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private OrderRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();
    }

    private Order order(String id) {
        return new Order(id, customer, DATE);
    }

    @Test
    void newRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void savedOrderCanBeFoundById() {
        Order order = order("O-1");
        repository.save(order);
        assertSame(order, repository.findById("O-1"));
    }

    @Test
    void existsByIdIsTrueForSavedOrder() {
        repository.save(order("O-1"));
        assertTrue(repository.existsById("O-1"));
    }

    @Test
    void existsByIdIsFalseForUnknownOrder() {
        assertFalse(repository.existsById("O-404"));
    }

    @Test
    void existsByIdIsFalseForNullId() {
        assertFalse(repository.existsById(null));
    }

    @Test
    void savingSameIdAgainReplacesStoredOrder() {
        repository.save(order("O-1"));
        Order replacement = order("O-1");
        repository.save(replacement);
        assertSame(replacement, repository.findById("O-1"));
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void findAllKeepsSaveOrder() {
        Order first = order("O-2");
        Order second = order("O-1");
        repository.save(first);
        repository.save(second);
        assertEquals(List.of(first, second), repository.findAll());
    }

    @Test
    void findAllReturnsReadOnlyList() {
        repository.save(order("O-1"));
        assertThrows(UnsupportedOperationException.class, () -> repository.findAll().clear());
    }

    @Test
    void findUnknownIdThrowsOrderNotFoundException() {
        OrderNotFoundException e = assertThrows(OrderNotFoundException.class,
                () -> repository.findById("O-404"));
        assertEquals("Order O-404 was not found", e.getMessage());
    }

    @Test
    void findBlankIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> repository.findById(" "));
    }

    @Test
    void findNullIdThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> repository.findById(null));
    }

    @Test
    void saveNullOrderThrowsInvalidOrderException() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class, () -> repository.save(null));
        assertEquals("Order to save must not be null", e.getMessage());
    }
}
