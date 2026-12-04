package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.menu.Food;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.OrderStatus;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.payment.CashPayment;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceCancelTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    private final OrderRepository repository = new InMemoryOrderRepository();
    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        Menu menu = new Menu();
        menu.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false));
        service = new OrderService(menu, repository, new SequentialOrderIdGenerator());
        order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 1);
    }

    // --- success ---

    @Test
    void cancelOrderMarksOrderAsCancelled() {
        service.cancelOrder(order.getId(), DATE);
        assertEquals(OrderStatus.CANCELLED, repository.findById(order.getId()).getStatus());
    }

    @Test
    void cancelOrderReturnsTheCancelledOrder() {
        Order cancelled = service.cancelOrder(order.getId(), DATE);
        assertSame(order, cancelled);
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void emptyOrderCanBeCancelled() {
        Order empty = service.createOrder(customer, DATE);
        service.cancelOrder(empty.getId(), DATE);
        assertEquals(OrderStatus.CANCELLED, repository.findById(empty.getId()).getStatus());
    }

    @Test
    void orderCanBeCancelledOnALaterDay() {
        service.cancelOrder(order.getId(), DATE.plusDays(2));
        assertEquals(OrderStatus.CANCELLED, repository.findById(order.getId()).getStatus());
    }

    @Test
    void cancellingOneOrderDoesNotChangeOtherOrders() {
        Order other = service.createOrder(customer, DATE);
        service.cancelOrder(order.getId(), DATE);
        assertEquals(OrderStatus.OPEN, repository.findById(other.getId()).getStatus());
    }

    // --- failure ---

    @Test
    void unknownOrderCannotBeCancelled() {
        assertThrows(OrderNotFoundException.class, () -> service.cancelOrder("O-99", DATE));
    }

    @Test
    void cancellationDateMustNotBeNull() {
        assertThrows(InvalidOrderException.class, () -> service.cancelOrder(order.getId(), null));
        assertEquals(OrderStatus.OPEN, repository.findById(order.getId()).getStatus());
    }

    @Test
    void cancellationDateCannotBeBeforeOrderDate() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> service.cancelOrder(order.getId(), DATE.minusDays(1)));
        assertEquals("Order O-1 cannot be cancelled on 2026-12-03 because it was created on 2026-12-04",
                e.getMessage());
        assertEquals(OrderStatus.OPEN, repository.findById(order.getId()).getStatus());
    }

    @Test
    void paidOrderCannotBeCancelled() {
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("200")), DATE);
        assertThrows(InvalidOrderStateException.class, () -> service.cancelOrder(order.getId(), DATE));
        assertEquals(OrderStatus.PAID, repository.findById(order.getId()).getStatus());
    }

    @Test
    void cancelledOrderCannotBeCancelledAgain() {
        service.cancelOrder(order.getId(), DATE);
        assertThrows(InvalidOrderStateException.class, () -> service.cancelOrder(order.getId(), DATE));
    }

    @Test
    void cancelledOrderCannotBePaid() {
        service.cancelOrder(order.getId(), DATE);
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("200")), DATE));
    }

    @Test
    void itemsCannotBeAddedToCancelledOrder() {
        service.cancelOrder(order.getId(), DATE);
        assertThrows(InvalidOrderStateException.class, () -> service.addItem(order.getId(), "F-1", 1));
    }
}
