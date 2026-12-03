package com.restaurant.service;

import com.restaurant.menu.Menu;
import com.restaurant.order.OrderIdGenerator;
import com.restaurant.repository.OrderRepository;

import java.util.Objects;

/**
 * Entry point for the restaurant operations: get the menu, create an order,
 * add and remove items, get the total, pay and cancel.
 * <p>
 * The service only coordinates; the rules stay in the domain classes
 * ({@code Order}, its states, the payment methods). Every collaborator is
 * passed to the constructor (<b>constructor injection</b>) and is used through
 * an interface where there can be more than one implementation, so the
 * service does not create its own dependencies (Dependency Inversion
 * principle) and tests can pass in-memory versions.
 */
public class OrderService {

    private final Menu menu;
    private final OrderRepository orderRepository;
    private final OrderIdGenerator orderIdGenerator;

    /**
     * @param menu             the menu that orders are taken from
     * @param orderRepository  where orders are stored
     * @param orderIdGenerator gives the id of each new order
     * @throws NullPointerException if a dependency is missing; this is a
     *                              wiring error of the program, not a domain error
     */
    public OrderService(Menu menu, OrderRepository orderRepository, OrderIdGenerator orderIdGenerator) {
        this.menu = Objects.requireNonNull(menu, "Menu must not be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository must not be null");
        this.orderIdGenerator = Objects.requireNonNull(orderIdGenerator, "Order id generator must not be null");
    }
}
