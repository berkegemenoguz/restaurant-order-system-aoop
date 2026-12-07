package com.restaurant.repository;

import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.order.Order;

import java.util.List;

/**
 * Stores and finds orders (<b>Repository</b> pattern).
 * <p>
 * The service layer only depends on this interface, not on how orders are
 * stored. The project keeps orders in memory, but a database version could be
 * added without changing the service (Dependency Inversion principle), and
 * tests can use a fresh in-memory repository.
 */
public interface OrderRepository {

    /**
     * Saves an order. Saving an order with an id that is already stored
     * replaces the stored order.
     *
     * @throws InvalidOrderException if the order is {@code null}
     */
    void save(Order order);

    /**
     * Returns the order with the given id.
     *
     * @throws InvalidOrderException  if the id is {@code null} or blank
     * @throws OrderNotFoundException if no order has this id
     */
    Order findById(String orderId);

    /**
     * Returns whether an order with the given id is stored.
     */
    boolean existsById(String orderId);

    /**
     * Returns all stored orders in the order they were first saved, as a
     * read-only list.
     */
    List<Order> findAll();

    /**
     * Returns the orders of one customer in the order they were first saved,
     * as a read-only list. A customer without orders gets an empty list.
     *
     * @throws InvalidCustomerException if the customer id is {@code null} or blank
     */
    List<Order> findByCustomer(String customerId);
}
