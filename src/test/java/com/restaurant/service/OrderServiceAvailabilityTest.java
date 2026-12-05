package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.exception.ItemUnavailableException;
import com.restaurant.exception.MenuItemNotFoundException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Food;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceAvailabilityTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 5);

    private final OrderRepository repository = new InMemoryOrderRepository();
    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private Menu menu;
    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        menu.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false));
        menu.addItem(new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false));
        service = new OrderService(menu, repository, new SequentialOrderIdGenerator());
        order = service.createOrder(customer, DATE);
    }

    // --- success ---

    @Test
    void availableItemCanBeAdded() {
        service.addItem(order.getId(), "F-1", 1);
        assertEquals(new BigDecimal("180.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void itemCanBeAddedAgainWhenItIsAvailableAgain() {
        menu.markUnavailable("F-1");
        menu.markAvailable("F-1");
        service.addItem(order.getId(), "F-1", 2);
        assertEquals(new BigDecimal("360.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void itemAlreadyInTheOrderStaysWhenItBecomesUnavailable() {
        service.addItem(order.getId(), "F-1", 1);
        menu.markUnavailable("F-1");
        assertEquals(new BigDecimal("180.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void otherItemsCanStillBeAdded() {
        menu.markUnavailable("F-1");
        service.addItem(order.getId(), "S-1", 1);
        assertEquals(new BigDecimal("90.00"), service.getOrderTotal(order.getId()));
    }

    // --- failure ---

    @Test
    void unavailableItemCannotBeAdded() {
        menu.markUnavailable("F-1");
        ItemUnavailableException e = assertThrows(ItemUnavailableException.class,
                () -> service.addItem(order.getId(), "F-1", 1));
        assertEquals("Burger (F-1) is not available at the moment", e.getMessage());
    }

    @Test
    void rejectedItemDoesNotChangeTheOrder() {
        service.addItem(order.getId(), "S-1", 1);
        menu.markUnavailable("F-1");
        assertThrows(ItemUnavailableException.class, () -> service.addItem(order.getId(), "F-1", 1));
        assertEquals(1, repository.findById(order.getId()).getLines().size());
        assertEquals(new BigDecimal("90.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void unavailableItemCannotBeAddedToIncreaseItsQuantity() {
        service.addItem(order.getId(), "F-1", 1);
        menu.markUnavailable("F-1");
        assertThrows(ItemUnavailableException.class, () -> service.addItem(order.getId(), "F-1", 1));
        assertEquals(new BigDecimal("180.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void emptyOrderStaysEmptyAfterRejectedItem() {
        menu.markUnavailable("S-1");
        assertThrows(ItemUnavailableException.class, () -> service.addItem(order.getId(), "S-1", 3));
        assertTrue(repository.findById(order.getId()).isEmpty());
    }

    @Test
    void removedItemIsNotFoundInsteadOfUnavailable() {
        menu.markUnavailable("F-1");
        menu.removeItem("F-1");
        assertThrows(MenuItemNotFoundException.class, () -> service.addItem(order.getId(), "F-1", 1));
    }
}
