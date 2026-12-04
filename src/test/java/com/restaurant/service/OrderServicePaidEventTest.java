package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.event.OrderEvent;
import com.restaurant.event.OrderEventListener;
import com.restaurant.event.OrderEventPublisher;
import com.restaurant.event.OrderEventType;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidOrderStateException;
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

class OrderServicePaidEventTest {

    private static final LocalDate ORDER_DATE = LocalDate.of(2026, 12, 4);
    private static final LocalDate PAYMENT_DATE = LocalDate.of(2026, 12, 5);

    private final OrderRepository repository = new InMemoryOrderRepository();
    private final OrderEventPublisher publisher = new OrderEventPublisher();
    private final List<OrderEvent> events = new ArrayList<>();
    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private Menu menu;
    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        menu.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false));
        service = new OrderService(menu, repository, new SequentialOrderIdGenerator(), publisher);
        publisher.subscribe(events::add);
        order = service.createOrder(customer, ORDER_DATE);
        service.addItem(order.getId(), "F-1", 2); // 360.00
    }

    // --- success ---

    @Test
    void payingAnOrderPublishesOrderPaidEvent() {
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE);

        assertEquals(1, events.size());
        OrderEvent event = events.get(0);
        assertEquals(OrderEventType.ORDER_PAID, event.getType());
        assertEquals(order.getId(), event.getOrderId());
        assertEquals(PAYMENT_DATE, event.getDate());
        assertEquals(new BigDecimal("360.00"), event.getAmount());
    }

    @Test
    void eventAmountIsTheDiscountedTotal() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE);
        assertEquals(new BigDecimal("324.00"), events.get(0).getAmount());
    }

    @Test
    void listenerSeesTheOrderAlreadyPaid() {
        List<OrderStatus> statusSeen = new ArrayList<>();
        publisher.subscribe(event -> statusSeen.add(repository.findById(event.getOrderId()).getStatus()));
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE);
        assertEquals(List.of(OrderStatus.PAID), statusSeen);
    }

    @Test
    void everyListenerReceivesTheEvent() {
        List<OrderEvent> second = new ArrayList<>();
        publisher.subscribe(second::add);
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE);
        assertEquals(1, events.size());
        assertEquals(1, second.size());
    }

    @Test
    void eachPaidOrderPublishesItsOwnEvent() {
        Order other = service.createOrder(customer, ORDER_DATE);
        service.addItem(other.getId(), "F-1", 1);
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE);
        service.payOrder(other.getId(), new CashPayment(new BigDecimal("200")), PAYMENT_DATE);
        assertEquals(List.of(order.getId(), other.getId()),
                events.stream().map(OrderEvent::getOrderId).toList());
    }

    @Test
    void unsubscribedListenerReceivesNothing() {
        List<OrderEvent> removed = new ArrayList<>();
        OrderEventListener listener = removed::add;
        publisher.subscribe(listener);
        publisher.unsubscribe(listener);
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE);
        assertTrue(removed.isEmpty());
    }

    @Test
    void serviceWithoutPublisherStillPaysOrders() {
        OrderService plain = new OrderService(menu, repository, new SequentialOrderIdGenerator("P-", 1));
        Order plainOrder = plain.createOrder(customer, ORDER_DATE);
        plain.addItem(plainOrder.getId(), "F-1", 1);
        plain.payOrder(plainOrder.getId(), new CashPayment(new BigDecimal("200")), PAYMENT_DATE);
        assertEquals(OrderStatus.PAID, plainOrder.getStatus());
        assertTrue(events.isEmpty());
    }

    // --- failure ---

    @Test
    void failedPaymentPublishesNothing() {
        assertThrows(InsufficientPaymentException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("100")), PAYMENT_DATE));
        assertTrue(events.isEmpty());
    }

    @Test
    void payingAPaidOrderAgainPublishesNoSecondEvent() {
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE);
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("400")), PAYMENT_DATE));
        assertEquals(1, events.size());
    }

    @Test
    void missingPublisherThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(menu, repository, new SequentialOrderIdGenerator(), null));
        assertEquals("Order event publisher must not be null", e.getMessage());
    }
}
