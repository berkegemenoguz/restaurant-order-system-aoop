package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.OrderStatus;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.payment.CashPayment;
import com.restaurant.repository.InMemoryOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.mehmet;
import static com.restaurant.TestData.menuOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceCustomerOrdersTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);

    private final Customer ayse = ayse();
    private final Customer mehmet = mehmet();

    private OrderService service;

    @BeforeEach
    void setUp() {
        Menu menu = menuOf(burger());
        service = new OrderService(menu, new InMemoryOrderRepository(), new SequentialOrderIdGenerator());
    }

    // --- success ---

    @Test
    void returnsTheOrdersOfTheCustomerInCreationOrder() {
        Order first = service.createOrder(ayse, DATE);
        service.createOrder(mehmet, DATE);
        Order second = service.createOrder(ayse, DATE.plusDays(1));

        assertEquals(List.of(first, second), service.getOrdersOf("C-1"));
    }

    @Test
    void ordersOfOtherCustomersAreLeftOut() {
        service.createOrder(ayse, DATE);
        Order other = service.createOrder(mehmet, DATE);
        assertEquals(List.of(other), service.getOrdersOf("C-2"));
    }

    @Test
    void customerWithoutOrdersGetsEmptyList() {
        service.createOrder(ayse, DATE);
        assertTrue(service.getOrdersOf("C-9").isEmpty());
    }

    @Test
    void paidAndCancelledOrdersAreIncluded() {
        Order paid = service.createOrder(ayse, DATE);
        service.addItem(paid.getId(), "F-1", 1);
        service.payOrder(paid.getId(), new CashPayment(new BigDecimal("200")), DATE);
        Order cancelled = service.createOrder(ayse, DATE);
        service.cancelOrder(cancelled.getId(), DATE);
        Order open = service.createOrder(ayse, DATE);

        List<OrderStatus> statuses = service.getOrdersOf("C-1").stream().map(Order::getStatus).toList();
        assertEquals(List.of(OrderStatus.PAID, OrderStatus.CANCELLED, OrderStatus.OPEN), statuses);
        assertEquals(open, service.getOrdersOf("C-1").get(2));
    }

    @Test
    void returnedListIsReadOnly() {
        service.createOrder(ayse, DATE);
        List<Order> orders = service.getOrdersOf("C-1");
        assertThrows(UnsupportedOperationException.class, orders::clear);
    }

    // --- failure ---

    @Test
    void blankCustomerIdThrowsInvalidCustomerException() {
        InvalidCustomerException e = assertThrows(InvalidCustomerException.class,
                () -> service.getOrdersOf(""));
        assertEquals("Customer id must not be blank", e.getMessage());
    }

    @Test
    void nullCustomerIdThrowsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> service.getOrdersOf(null));
    }
}
