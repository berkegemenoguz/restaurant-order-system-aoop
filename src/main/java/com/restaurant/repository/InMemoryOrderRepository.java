package com.restaurant.repository;

import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.order.Order;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An {@link OrderRepository} that keeps orders in a map in memory. Orders are
 * kept in the order they were first saved. Nothing is written to disk, so a
 * new repository is always empty; this keeps tests independent of each other.
 */
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> orders = new LinkedHashMap<>();

    /**
     * @throws InvalidOrderException if the order is {@code null}
     */
    @Override
    public void save(Order order) {
        if (order == null) {
            throw new InvalidOrderException("Order to save must not be null");
        }
        orders.put(order.getId(), order);
    }

    /**
     * @throws InvalidOrderException  if the id is {@code null} or blank
     * @throws OrderNotFoundException if no order has this id
     */
    @Override
    public Order findById(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("Order id must not be blank");
        }
        Order order = orders.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("Order " + orderId + " was not found");
        }
        return order;
    }

    @Override
    public boolean existsById(String orderId) {
        return orderId != null && orders.containsKey(orderId);
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    /**
     * @throws InvalidCustomerException if the customer id is {@code null} or blank
     */
    @Override
    public List<Order> findByCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new InvalidCustomerException("Customer id must not be blank");
        }
        return orders.values().stream()
                .filter(order -> order.getCustomer().getId().equals(customerId))
                .toList();
    }
}
