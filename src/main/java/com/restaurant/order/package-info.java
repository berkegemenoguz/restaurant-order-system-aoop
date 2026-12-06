/**
 * Orders, their lines and their life cycle.
 * <p>
 * An {@link com.restaurant.order.Order} delegates every change to its current
 * {@link com.restaurant.order.OrderState} (<b>State</b> pattern): an open order can be
 * changed, paid or cancelled; a paid or cancelled order is final and throws
 * {@link com.restaurant.exception.InvalidOrderStateException}.
 * New order ids come from an {@link com.restaurant.order.OrderIdGenerator}.
 */
package com.restaurant.order;
