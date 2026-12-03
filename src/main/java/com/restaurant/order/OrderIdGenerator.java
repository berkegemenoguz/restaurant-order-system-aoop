package com.restaurant.order;

/**
 * Gives the id of a new order.
 * <p>
 * The service asks this interface for ids instead of creating them itself, so
 * tests can use a generator with known ids and another id scheme can be used
 * without changing the service (Dependency Inversion principle).
 */
public interface OrderIdGenerator {

    /**
     * Returns a new id that was not returned before by this generator.
     */
    String nextId();
}
