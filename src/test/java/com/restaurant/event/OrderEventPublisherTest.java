package com.restaurant.event;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderEventPublisherTest {

    private static final OrderEvent PAID = new OrderEvent("O-1", OrderEventType.ORDER_PAID,
            LocalDate.of(2026, 12, 4), new BigDecimal("450.00"));

    private final OrderEventPublisher publisher = new OrderEventPublisher();
    private final List<OrderEvent> received = new ArrayList<>();
    private final OrderEventListener recorder = received::add;

    // --- success ---

    @Test
    void subscribedListenerReceivesPublishedEvent() {
        publisher.subscribe(recorder);
        publisher.publish(PAID);
        assertEquals(1, received.size());
        assertSame(PAID, received.get(0));
    }

    @Test
    void listenersAreNotifiedInSubscriptionOrder() {
        List<String> calls = new ArrayList<>();
        publisher.subscribe(event -> calls.add("first"));
        publisher.subscribe(event -> calls.add("second"));
        publisher.publish(PAID);
        assertEquals(List.of("first", "second"), calls);
    }

    @Test
    void listenerSubscribedTwiceIsNotifiedOnce() {
        assertTrue(publisher.subscribe(recorder));
        assertFalse(publisher.subscribe(recorder));
        publisher.publish(PAID);
        assertEquals(1, received.size());
    }

    @Test
    void unsubscribedListenerGetsNoMoreEvents() {
        publisher.subscribe(recorder);
        assertTrue(publisher.unsubscribe(recorder));
        publisher.publish(PAID);
        assertTrue(received.isEmpty());
    }

    @Test
    void unsubscribingUnknownListenerReturnsFalse() {
        assertFalse(publisher.unsubscribe(recorder));
    }

    @Test
    void publishingWithoutListenersDoesNothing() {
        publisher.publish(PAID);
        assertTrue(publisher.getListeners().isEmpty());
    }

    @Test
    void listenerCanUnsubscribeWhileBeingNotified() {
        OrderEventListener once = new OrderEventListener() {
            @Override
            public void onOrderEvent(OrderEvent event) {
                received.add(event);
                publisher.unsubscribe(this);
            }
        };
        publisher.subscribe(once);
        publisher.publish(PAID);
        publisher.publish(PAID);
        assertEquals(1, received.size());
    }

    @Test
    void getListenersReturnsReadOnlyList() {
        publisher.subscribe(recorder);
        List<OrderEventListener> listeners = publisher.getListeners();
        assertEquals(List.of(recorder), listeners);
        assertThrows(UnsupportedOperationException.class, () -> listeners.add(event -> { }));
    }

    // --- failure ---

    @Test
    void subscribingNullListenerThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class, () -> publisher.subscribe(null));
        assertEquals("Listener must not be null", e.getMessage());
    }

    @Test
    void unsubscribingNullListenerThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> publisher.unsubscribe(null));
    }

    @Test
    void publishingNullEventThrowsNullPointerException() {
        publisher.subscribe(recorder);
        NullPointerException e = assertThrows(NullPointerException.class, () -> publisher.publish(null));
        assertEquals("Event must not be null", e.getMessage());
        assertTrue(received.isEmpty());
    }

    @Test
    void exceptionOfAListenerReachesThePublisher() {
        publisher.subscribe(event -> {
            throw new IllegalStateException("listener failed");
        });
        assertThrows(IllegalStateException.class, () -> publisher.publish(PAID));
    }
}
