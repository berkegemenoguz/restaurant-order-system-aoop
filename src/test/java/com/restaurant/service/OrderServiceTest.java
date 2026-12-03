package com.restaurant.service;

import com.restaurant.menu.Menu;
import com.restaurant.order.OrderIdGenerator;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceTest {

    private final Menu menu = new Menu();
    private final OrderRepository repository = new InMemoryOrderRepository();
    private final OrderIdGenerator idGenerator = new SequentialOrderIdGenerator();

    @Test
    void missingMenuThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(null, repository, idGenerator));
        assertEquals("Menu must not be null", e.getMessage());
    }

    @Test
    void missingRepositoryThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(menu, null, idGenerator));
        assertEquals("Order repository must not be null", e.getMessage());
    }

    @Test
    void missingIdGeneratorThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(menu, repository, null));
        assertEquals("Order id generator must not be null", e.getMessage());
    }
}
