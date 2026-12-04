package com.restaurant.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Keeps the registered {@link OrderEventListener}s and sends each published
 * {@link OrderEvent} to all of them (the subject of the Observer pattern).
 * <p>
 * Listeners are notified in the order they subscribed. A listener that
 * subscribes twice is still notified only once. If a listener throws an
 * exception, the exception reaches the code that published the event.
 */
public final class OrderEventPublisher {

    private final List<OrderEventListener> listeners = new ArrayList<>();

    /**
     * Registers a listener.
     *
     * @return true if the listener was added, false if it was already registered
     * @throws NullPointerException if the listener is null; this is a wiring
     *                              error of the program, not a domain error
     */
    public boolean subscribe(OrderEventListener listener) {
        Objects.requireNonNull(listener, "Listener must not be null");
        if (listeners.contains(listener)) {
            return false;
        }
        return listeners.add(listener);
    }

    /**
     * Removes a listener, so it gets no more events.
     *
     * @return true if the listener was registered, false otherwise
     * @throws NullPointerException if the listener is null
     */
    public boolean unsubscribe(OrderEventListener listener) {
        Objects.requireNonNull(listener, "Listener must not be null");
        return listeners.remove(listener);
    }

    /**
     * Sends the event to every registered listener.
     *
     * @throws NullPointerException if the event is null
     */
    public void publish(OrderEvent event) {
        Objects.requireNonNull(event, "Event must not be null");
        for (OrderEventListener listener : List.copyOf(listeners)) {
            listener.onOrderEvent(event);
        }
    }

    /**
     * Returns the registered listeners in subscription order, as a read-only list.
     */
    public List<OrderEventListener> getListeners() {
        return List.copyOf(listeners);
    }
}
