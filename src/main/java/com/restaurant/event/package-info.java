/**
 * Order events and their listeners (<b>Observer</b> pattern).
 * <p>
 * {@link com.restaurant.event.OrderEventPublisher} is the subject: the order service
 * publishes an immutable {@link com.restaurant.event.OrderEvent} when an order is paid
 * or cancelled, and every subscribed {@link com.restaurant.event.OrderEventListener}
 * is notified. The service does not know its listeners, so new reactions can be added
 * without changing it (Open/Closed principle).
 */
package com.restaurant.event;
