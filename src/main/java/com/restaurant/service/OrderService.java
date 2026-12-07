package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.event.OrderEvent;
import com.restaurant.event.OrderEventPublisher;
import com.restaurant.event.OrderEventType;
import com.restaurant.exception.AgeRestrictionException;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.exception.ItemUnavailableException;
import com.restaurant.exception.MenuItemNotFoundException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.exception.PaymentException;
import com.restaurant.menu.Menu;
import com.restaurant.menu.MenuItem;
import com.restaurant.order.Order;
import com.restaurant.order.OrderIdGenerator;
import com.restaurant.order.OrderStatus;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentMethod;
import com.restaurant.repository.InMemoryPaymentRepository;
import com.restaurant.repository.OrderRepository;
import com.restaurant.repository.PaymentRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Entry point for the restaurant operations: get the menu, create an order,
 * add and remove items, get the total, pay and cancel.
 * <p>
 * The service only coordinates; the rules stay in the domain classes
 * ({@code Order}, its states, the payment methods). Every collaborator can be
 * passed to the constructor (<b>constructor injection</b>) and is used through
 * an interface where there can be more than one implementation (Dependency
 * Inversion principle), so tests can pass in-memory versions. The shorter
 * constructors only fill in defaults: an event publisher without listeners and
 * an in-memory payment store.
 * <p>
 * When an order is paid or cancelled, the service publishes an {@link OrderEvent} through
 * its {@link OrderEventPublisher}; listeners subscribed to that publisher are
 * notified without the service knowing them (Observer pattern).
 * <p>
 * Every method checks its rules before it changes anything, so a method that
 * throws leaves the orders, the stored payments and the payment methods as they
 * were, and publishes no event. Dates are always parameters; the service never
 * reads the system clock. The service is not thread-safe.
 * <pre>{@code
 * OrderService service = new OrderService(menu, new InMemoryOrderRepository(),
 *         new SequentialOrderIdGenerator());
 * Order order = service.createOrder(customer, LocalDate.of(2026, 12, 4));
 * service.addItem(order.getId(), "F-1", 2);
 * Payment receipt = service.payOrder(order.getId(), new CashPayment(new BigDecimal("500")),
 *         LocalDate.of(2026, 12, 4));
 * }</pre>
 */
public class OrderService {

    private final Menu menu;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderIdGenerator orderIdGenerator;
    private final OrderEventPublisher eventPublisher;

    /**
     * Creates a service whose events have no listeners and whose payments are
     * kept in memory.
     *
     * @param menu             the menu that orders are taken from
     * @param orderRepository  where orders are stored
     * @param orderIdGenerator gives the id of each new order
     * @throws NullPointerException if a dependency is missing
     * @see #OrderService(Menu, OrderRepository, PaymentRepository, OrderIdGenerator, OrderEventPublisher)
     */
    public OrderService(Menu menu, OrderRepository orderRepository, OrderIdGenerator orderIdGenerator) {
        this(menu, orderRepository, orderIdGenerator, new OrderEventPublisher());
    }

    /**
     * Creates a service whose payments are kept in memory.
     *
     * @param menu             the menu that orders are taken from
     * @param orderRepository  where orders are stored
     * @param orderIdGenerator gives the id of each new order
     * @param eventPublisher   receives the order events and passes them to its listeners
     * @throws NullPointerException if a dependency is missing
     * @see #OrderService(Menu, OrderRepository, PaymentRepository, OrderIdGenerator, OrderEventPublisher)
     */
    public OrderService(Menu menu, OrderRepository orderRepository, OrderIdGenerator orderIdGenerator,
                        OrderEventPublisher eventPublisher) {
        this(menu, orderRepository, new InMemoryPaymentRepository(), orderIdGenerator, eventPublisher);
    }

    /**
     * Creates a service with all of its collaborators. The other constructors
     * call this one.
     *
     * @param menu              the menu that orders are taken from
     * @param orderRepository   where orders are stored
     * @param paymentRepository where the payments of paid orders are stored
     * @param orderIdGenerator  gives the id of each new order
     * @param eventPublisher    receives the order events and passes them to its listeners
     * @throws NullPointerException if a dependency is missing; this is a
     *                              wiring error of the program, not a domain error
     */
    public OrderService(Menu menu, OrderRepository orderRepository, PaymentRepository paymentRepository,
                        OrderIdGenerator orderIdGenerator, OrderEventPublisher eventPublisher) {
        this.menu = Objects.requireNonNull(menu, "Menu must not be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository must not be null");
        this.paymentRepository = Objects.requireNonNull(paymentRepository, "Payment repository must not be null");
        this.orderIdGenerator = Objects.requireNonNull(orderIdGenerator, "Order id generator must not be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Order event publisher must not be null");
    }

    /**
     * Returns the items on the menu, in the order they were added.
     *
     * @return a read-only list of every item on the menu, including the items
     *         that are marked as unavailable at the moment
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

    /**
     * Adds the given quantity of a menu item to an order. Only items that are
     * available on the menu can be ordered. If the item is already in the
     * order, its quantity is increased instead of adding a second line.
     *
     * @param orderId  the order to change
     * @param itemId   the id of the menu item, for example {@code "F-1"}
     * @param quantity how many to add; must be positive
     * @return the updated order
     * @throws InvalidOrderException      if the order id is {@code null} or blank
     * @throws OrderNotFoundException     if no order has this id
     * @throws MenuItemNotFoundException  if the menu has no item with this id
     * @throws ItemUnavailableException   if the item is marked as unavailable on the menu
     * @throws InvalidQuantityException   if the quantity is not positive
     * @throws AgeRestrictionException    if the customer is too young for the item
     * @throws InvalidOrderStateException if the order is not open
     */
    public Order addItem(String orderId, String itemId, int quantity) {
        Order order = orderRepository.findById(orderId);
        MenuItem item = menu.findById(itemId);
        if (!menu.isAvailable(itemId)) {
            throw new ItemUnavailableException(item.getName() + " (" + itemId + ") is not available at the moment");
        }
        order.addItem(item, quantity);
        orderRepository.save(order);
        return order;
    }

    /**
     * Removes the whole line of an item from an order, whatever its quantity.
     *
     * @param orderId the order to change
     * @param itemId  the id of the menu item to remove
     * @return the updated order
     * @throws InvalidOrderException      if the order id is {@code null} or blank
     * @throws OrderNotFoundException     if no order has this id
     * @throws ItemNotInOrderException    if the item is not in the order
     * @throws InvalidOrderStateException if the order is not open
     */
    public Order removeItem(String orderId, String itemId) {
        Order order = orderRepository.findById(orderId);
        order.removeItem(itemId);
        orderRepository.save(order);
        return order;
    }

    /**
     * Removes the given quantity of an item from an order. When the whole
     * quantity is removed, the line is removed too.
     *
     * @param orderId  the order to change
     * @param itemId   the id of the menu item
     * @param quantity how many to remove; must be positive and at most the ordered quantity
     * @return the updated order
     * @throws InvalidOrderException      if the order id is {@code null} or blank
     * @throws OrderNotFoundException     if no order has this id
     * @throws ItemNotInOrderException    if the item is not in the order
     * @throws InvalidQuantityException   if the quantity is not positive or more than ordered
     * @throws InvalidOrderStateException if the order is not open
     */
    public Order removeItem(String orderId, String itemId, int quantity) {
        Order order = orderRepository.findById(orderId);
        order.removeItem(itemId, quantity);
        orderRepository.save(order);
        return order;
    }

    /**
     * Returns the amount to pay for an order: the subtotal minus the discount
     * of its discount policy, rounded to 2 decimals. The discount is never
     * more than the subtotal, so the total is never negative.
     *
     * @param orderId the order
     * @return the total of the order; {@code 0.00} for an empty order
     * @throws InvalidOrderException    if the order id is {@code null} or blank
     * @throws OrderNotFoundException   if no order has this id
     * @throws InvalidDiscountException if the discount policy returns a missing or negative discount
     */
    public BigDecimal getOrderTotal(String orderId) {
        return orderRepository.findById(orderId).getTotal();
    }

    /**
     * Returns all orders of a customer (open, paid and cancelled) in the order
     * they were created.
     *
     * @param customerId the id of the customer
     * @return a read-only list of the customer's orders; an empty list, never
     *         {@code null}, for a customer without orders
     * @throws InvalidCustomerException if the customer id is {@code null} or blank
     */
    public List<Order> getOrdersOf(String customerId) {
        return orderRepository.findByCustomer(customerId);
    }

    /**
     * Pays an order with the given payment method and marks it as paid.
     * <p>
     * The status is checked before any money is taken, so a paid or cancelled
     * order is never charged. If the payment method rejects the payment, the
     * order stays open and can be paid again with another method.
     * <p>
     * The receipt of a successful payment is stored and can be read again with
     * {@link #getPaymentFor(String)}.
     * After a successful payment an {@link OrderEventType#ORDER_PAID} event
     * with the paid amount and the payment date is published; a failed payment
     * publishes nothing.
     *
     * @param orderId the order to pay
     * @param method  how the order is paid (cash, credit card, meal voucher, ...)
     * @param date    the payment date; the system clock is never read
     * @return the receipt of the payment
     * @throws InvalidOrderException      if the order id is {@code null} or blank
     * @throws OrderNotFoundException     if no order has this id
     * @throws InvalidOrderStateException if the order is not open
     * @throws InvalidPaymentException    if the payment method or the date is missing, or the
     *                                    total is zero (a fully discounted order has nothing to pay)
     * @throws EmptyOrderException        if the order has no items
     * @throws PaymentException           if the payment method rejects the payment, for example
     *                                    {@code InsufficientPaymentException}, {@code CardExpiredException},
     *                                    {@code CardLimitExceededException}, {@code VoucherExpiredException}
     *                                    or {@code PaymentNotAllowedException}
     */
    public Payment payOrder(String orderId, PaymentMethod method, LocalDate date) {
        Order order = orderRepository.findById(orderId);
        if (order.getStatus() != OrderStatus.OPEN) {
            throw new InvalidOrderStateException("Cannot pay order " + orderId
                    + " because it is " + order.getStatus());
        }
        if (method == null) {
            throw new InvalidPaymentException("Payment method must not be null");
        }
        Payment payment = method.pay(order, date);
        order.markAsPaid();
        orderRepository.save(order);
        paymentRepository.save(payment);
        eventPublisher.publish(new OrderEvent(orderId, OrderEventType.ORDER_PAID, date, payment.getAmount()));
        return payment;
    }

    /**
     * Returns the receipt of a paid order.
     *
     * @param orderId the paid order
     * @return the payment that was made for the order
     * @throws InvalidOrderException      if the order id is {@code null} or blank
     * @throws OrderNotFoundException     if no order has this id
     * @throws InvalidOrderStateException if the order is open or cancelled, so it has no payment
     */
    public Payment getPaymentFor(String orderId) {
        Order order = orderRepository.findById(orderId);
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new InvalidOrderStateException("Order " + orderId
                        + " has no payment because it is " + order.getStatus()));
    }

    /**
     * Cancels an open order. A paid or cancelled order cannot be cancelled.
     * <p>
     * After the order is cancelled an {@link OrderEventType#ORDER_CANCELLED}
     * event with the cancellation date and the total the order had is
     * published; a rejected cancellation publishes nothing.
     *
     * @param orderId          the order to cancel
     * @param cancellationDate the day of the cancellation; the system clock is
     *                         never read, and the date cannot be before the order date
     * @return the cancelled order
     * @throws OrderNotFoundException     if no order has this id
     * @throws InvalidOrderException      if the order id is {@code null} or blank, or the
     *                                    date is missing or before the order date
     * @throws InvalidOrderStateException if the order is already paid or cancelled
     */
    public Order cancelOrder(String orderId, LocalDate cancellationDate) {
        Order order = orderRepository.findById(orderId);
        if (cancellationDate == null) {
            throw new InvalidOrderException("Cancellation date must not be null");
        }
        if (cancellationDate.isBefore(order.getOrderDate())) {
            throw new InvalidOrderException("Order " + orderId + " cannot be cancelled on " + cancellationDate
                    + " because it was created on " + order.getOrderDate());
        }
        order.cancel();
        orderRepository.save(order);
        eventPublisher.publish(new OrderEvent(orderId, OrderEventType.ORDER_CANCELLED, cancellationDate,
                order.getTotal()));
        return order;
    }
}
