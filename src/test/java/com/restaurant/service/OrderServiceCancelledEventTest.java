package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.event.OrderEvent;
import com.restaurant.event.OrderEventPublisher;
import com.restaurant.event.OrderEventType;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceCancelledEventTest {

    private static final LocalDate ORDER_DATE = LocalDate.of(2026, 12, 4);
    private static final LocalDate CANCEL_DATE = LocalDate.of(2026, 12, 5);

    private final OrderRepository repository = new InMemoryOrderRepository();
    private final OrderEventPublisher publisher = new OrderEventPublisher();
    private final List<OrderEvent> events = new ArrayList<>();
    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        Menu menu = new Menu();
        menu.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false));
        service = new OrderService(menu, repository, new SequentialOrderIdGenerator(), publisher);
        publisher.subscribe(events::add);
        order = service.createOrder(customer, ORDER_DATE);
        service.addItem(order.getId(), "F-1", 2); // 360.00
    }

    // --- success ---

    @Test
    void cancellingAnOrderPublishesOrderCancelledEvent() {
        service.cancelOrder(order.getId(), CANCEL_DATE);

        assertEquals(1, events.size());
        OrderEvent event = events.get(0);
        assertEquals(OrderEventType.ORDER_CANCELLED, event.getType());
        assertEquals(order.getId(), event.getOrderId());
        assertEquals(CANCEL_DATE, event.getDate());
        assertEquals(new BigDecimal("360.00"), event.getAmount());
    }

    @Test
    void eventAmountIsTheDiscountedTotal() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("25")));
        service.cancelOrder(order.getId(), CANCEL_DATE);
        assertEquals(new BigDecimal("270.00"), events.get(0).getAmount());
    }

    @Test
    void cancellingAnEmptyOrderPublishesZeroAmount() {
        Order empty = service.createOrder(customer, ORDER_DATE);
        service.cancelOrder(empty.getId(), ORDER_DATE);
        assertEquals(new BigDecimal("0.00"), events.get(0).getAmount());
    }

    @Test
    void listenerSeesTheOrderAlreadyCancelled() {
        List<OrderStatus> statusSeen = new ArrayList<>();
        publisher.subscribe(event -> statusSeen.add(repository.findById(event.getOrderId()).getStatus()));
        service.cancelOrder(order.getId(), CANCEL_DATE);
        assertEquals(List.of(OrderStatus.CANCELLED), statusSeen);
    }

    @Test
    void paidAndCancelledOrdersPublishEventsInOrder() {
        Order other = service.createOrder(customer, ORDER_DATE);
        service.addItem(other.getId(), "F-1", 1);
        service.payOrder(other.getId(), new CashPayment(new BigDecimal("200")), ORDER_DATE);
        service.cancelOrder(order.getId(), CANCEL_DATE);
        assertEquals(List.of(OrderEventType.ORDER_PAID, OrderEventType.ORDER_CANCELLED),
                events.stream().map(OrderEvent::getType).toList());
    }

    // --- failure ---

    @Test
    void cancellingAPaidOrderPublishesNoCancelledEvent() {
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), ORDER_DATE);
        events.clear();
        assertThrows(InvalidOrderStateException.class, () -> service.cancelOrder(order.getId(), CANCEL_DATE));
        assertTrue(events.isEmpty());
    }

    @Test
    void cancellingTwicePublishesOnlyOneEvent() {
        service.cancelOrder(order.getId(), CANCEL_DATE);
        assertThrows(InvalidOrderStateException.class, () -> service.cancelOrder(order.getId(), CANCEL_DATE));
        assertEquals(1, events.size());
    }

    @Test
    void rejectedCancellationDatePublishesNothing() {
        assertThrows(InvalidOrderException.class,
                () -> service.cancelOrder(order.getId(), ORDER_DATE.minusDays(1)));
        assertTrue(events.isEmpty());
    }

    @Test
    void unknownOrderPublishesNothing() {
        assertThrows(OrderNotFoundException.class, () -> service.cancelOrder("O-99", CANCEL_DATE));
        assertTrue(events.isEmpty());
    }
}
