package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.Menu;
import com.restaurant.menu.MenuItem;
import com.restaurant.order.Order;
import com.restaurant.order.OrderIdGenerator;
import com.restaurant.repository.OrderRepository;

import java.time.LocalDate;
import java.util.List;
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

    /**
     * Returns the items on the menu as a read-only list.
     */
    public List<MenuItem> getMenu() {
        return menu.getItems();
    }

    /**
     * Creates an empty, open order for the customer and stores it.
     *
     * @param customer  the customer who places the order
     * @param orderDate the order date; the system clock is never read
     * @return the new order, with an id from the id generator
     * @throws InvalidCustomerException if the customer is {@code null}
     * @throws InvalidOrderException    if the order date is {@code null}
     */
    public Order createOrder(Customer customer, LocalDate orderDate) {
        Order order = new Order(orderIdGenerator.nextId(), customer, orderDate);
        orderRepository.save(order);
        return order;
    }
}
