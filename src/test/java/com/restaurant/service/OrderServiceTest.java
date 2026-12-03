package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.exception.AgeRestrictionException;
import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.exception.MenuItemNotFoundException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Drink;
import com.restaurant.menu.Food;
import com.restaurant.menu.Menu;
import com.restaurant.menu.MenuItem;
import com.restaurant.order.Order;
import com.restaurant.order.OrderIdGenerator;
import com.restaurant.order.OrderStatus;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 3);

    private final Menu menu = new Menu();
    private final OrderRepository repository = new InMemoryOrderRepository();
    private final OrderIdGenerator idGenerator = new SequentialOrderIdGenerator();

    private final MenuItem burger = new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false);
    private final MenuItem baklava = new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false);
    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private OrderService service;

    @BeforeEach
    void setUp() {
        menu.addItem(burger);
        menu.addItem(baklava);
        service = new OrderService(menu, repository, idGenerator);
    }

    @Test
    void missingMenuThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(null, repository, idGenerator));
        assertEquals("Menu must not be null", e.getMessage());
    }

    @Test
    void missingRepositoryThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(menu, null, idGenerator));
        assertEquals("Order repository must not be null", e.getMessage());
    }

    @Test
    void missingIdGeneratorThrowsNullPointerException() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new OrderService(menu, repository, null));
        assertEquals("Order id generator must not be null", e.getMessage());
    }

    @Test
    void getMenuReturnsMenuItems() {
        assertEquals(List.of(burger, baklava), service.getMenu());
    }

    @Test
    void getMenuReturnsReadOnlyList() {
        assertThrows(UnsupportedOperationException.class, () -> service.getMenu().clear());
    }

    @Test
    void createOrderReturnsOpenEmptyOrder() {
        Order order = service.createOrder(customer, DATE);
        assertEquals(OrderStatus.OPEN, order.getStatus());
        assertTrue(order.isEmpty());
    }

    @Test
    void createOrderUsesIdsFromGenerator() {
        service.createOrder(customer, DATE);
        assertEquals("O-2", service.createOrder(customer, DATE).getId());
    }

    @Test
    void createOrderStoresOrderInRepository() {
        Order order = service.createOrder(customer, DATE);
        assertSame(order, repository.findById(order.getId()));
    }

    @Test
    void createOrderKeepsCustomerAndDate() {
        Order order = service.createOrder(customer, DATE);
        assertEquals(customer, order.getCustomer());
        assertEquals(DATE, order.getOrderDate());
    }

    @Test
    void createOrderWithoutCustomerThrowsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> service.createOrder(null, DATE));
    }

    @Test
    void createOrderWithoutDateThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> service.createOrder(customer, null));
    }

    @Test
    void failedCreateOrderStoresNothing() {
        assertThrows(InvalidOrderException.class, () -> service.createOrder(customer, null));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void addItemAddsMenuItemToOrder() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 2);
        assertEquals(2, repository.findById(order.getId()).getQuantityOf("F-1"));
    }

    @Test
    void addItemTwiceIncreasesQuantity() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "S-1", 1);
        assertEquals(3, service.addItem(order.getId(), "S-1", 2).getQuantityOf("S-1"));
    }

    @Test
    void removeItemRemovesWholeLine() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 2);
        service.addItem(order.getId(), "S-1", 1);
        assertEquals(0, service.removeItem(order.getId(), "F-1").getQuantityOf("F-1"));
    }

    @Test
    void removeItemQuantityKeepsRestOfLine() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 3);
        assertEquals(1, service.removeItem(order.getId(), "F-1", 2).getQuantityOf("F-1"));
    }

    @Test
    void totalOfNewOrderIsZero() {
        Order order = service.createOrder(customer, DATE);
        assertEquals(new BigDecimal("0.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void totalIsSumOfAddedItems() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 2); // 360.00
        service.addItem(order.getId(), "S-1", 1); //  90.00
        assertEquals(new BigDecimal("450.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void totalIncludesOrderDiscount() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 2);
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        assertEquals(new BigDecimal("324.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void totalOfUnknownOrderThrowsOrderNotFoundException() {
        OrderNotFoundException e = assertThrows(OrderNotFoundException.class,
                () -> service.getOrderTotal("O-404"));
        assertEquals("Order O-404 was not found", e.getMessage());
    }

    @Test
    void addItemToUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.addItem("O-404", "F-1", 1));
    }

    @Test
    void addUnknownMenuItemThrowsMenuItemNotFoundException() {
        Order order = service.createOrder(customer, DATE);
        assertThrows(MenuItemNotFoundException.class, () -> service.addItem(order.getId(), "X-9", 1));
    }

    @Test
    void addItemWithZeroQuantityThrowsInvalidQuantityException() {
        Order order = service.createOrder(customer, DATE);
        assertThrows(InvalidQuantityException.class, () -> service.addItem(order.getId(), "F-1", 0));
    }

    @Test
    void addAlcoholForMinorThrowsAgeRestrictionException() {
        menu.addItem(new Drink("D-2", "Beer", new BigDecimal("100.00"), 500, true));
        Customer minor = new Customer("C-2", "Can", LocalDate.of(2012, 5, 1));
        Order order = service.createOrder(minor, DATE);
        assertThrows(AgeRestrictionException.class, () -> service.addItem(order.getId(), "D-2", 1));
    }

    @Test
    void addItemToCancelledOrderThrowsInvalidOrderStateException() {
        Order order = service.createOrder(customer, DATE);
        order.cancel();
        assertThrows(InvalidOrderStateException.class, () -> service.addItem(order.getId(), "F-1", 1));
    }

    @Test
    void failedAddItemDoesNotChangeOrder() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 1);
        assertThrows(MenuItemNotFoundException.class, () -> service.addItem(order.getId(), "X-9", 1));
        assertEquals(new BigDecimal("180.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void removeItemFromUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.removeItem("O-404", "F-1"));
    }

    @Test
    void removeItemNotInOrderThrowsItemNotInOrderException() {
        Order order = service.createOrder(customer, DATE);
        assertThrows(ItemNotInOrderException.class, () -> service.removeItem(order.getId(), "F-1"));
    }

    @Test
    void removeMoreThanOrderedThrowsInvalidQuantityException() {
        Order order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 1);
        assertThrows(InvalidQuantityException.class, () -> service.removeItem(order.getId(), "F-1", 2));
    }

    @Test
    void removeQuantityFromUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.removeItem("O-404", "F-1", 1));
    }
}
