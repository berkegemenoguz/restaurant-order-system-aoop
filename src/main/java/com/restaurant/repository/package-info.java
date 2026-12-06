/**
 * Storage of orders and payments (<b>Repository</b> pattern).
 * <p>
 * The service depends only on the {@link com.restaurant.repository.OrderRepository} and
 * {@link com.restaurant.repository.PaymentRepository} interfaces; the in-memory versions
 * keep the tests fast and independent, and another storage could be added without
 * changing the service (Dependency Inversion principle).
 */
package com.restaurant.repository;
