package com.restaurant.order;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.discount.DiscountPolicy;
import com.restaurant.discount.NoDiscount;
import com.restaurant.exception.AgeRestrictionException;
import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidCustomerException;
import com.restaurant.exception.InvalidMenuItemException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.InvalidOrderStateException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.menu.MenuItem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An order of a customer. An order holds one {@link OrderLine} per menu item;
 * adding the same item again increases the quantity of its line.
 * <p>
 * What can be done with an order depends on its status. The public operations
 * are delegated to the current {@link OrderState} (<b>State</b> pattern); the
 * state calls back the package-private {@code do...} methods when the
 * operation is allowed.
 * <p>
 * The total of the order is its subtotal minus the discount of its
 * {@link DiscountPolicy} (<b>Strategy</b> pattern). A new order has
 * {@link NoDiscount}, so the total is never calculated with a missing policy.
 * <p>
 * The order date is given as a parameter; the system clock is never read.
 */
public class Order {

    private final String id;
    private final Customer customer;
    private final LocalDate orderDate;
    private final Map<String, OrderLine> lines = new LinkedHashMap<>();
    private OrderState state = OpenOrderState.INSTANCE;
    private DiscountPolicy discountPolicy = NoDiscount.INSTANCE;

    public Order(String id, Customer customer, LocalDate orderDate) {
        if (id == null || id.isBlank()) {
            throw new InvalidOrderException("Order id must not be blank");
        }
        if (customer == null) {
            throw new InvalidCustomerException("Order customer must not be null");
        }
        if (orderDate == null) {
            throw new InvalidOrderException("Order date must not be null");
        }
        this.id = id;
        this.customer = customer;
        this.orderDate = orderDate;
    }

    /**
     * Adds the given quantity of an item to the order.
     *
     * @throws InvalidMenuItemException if the item is null
     * @throws InvalidQuantityException if the quantity is not positive
     * @throws AgeRestrictionException  if the item is age restricted and the customer
     *                                  is under the legal age on the order date
     * @throws InvalidOrderStateException if the order is not open
     */
    public void addItem(MenuItem item, int quantity) {
        state.addItem(this, item, quantity);
    }

    void doAddItem(MenuItem item, int quantity) {
        OrderLine requested = new OrderLine(item, quantity);
        if (item.isAgeRestricted() && !customer.isAdultOn(orderDate)) {
            throw new AgeRestrictionException(
                    "Customer " + customer.getId() + " is under " + Customer.LEGAL_AGE
                            + " and cannot order " + item.getName());
        }
        OrderLine existing = lines.get(item.getId());
        OrderLine merged = existing == null
                ? requested
                : existing.withQuantity(existing.getQuantity() + quantity);
        lines.put(item.getId(), merged);
    }

    /**
     * Removes the line of the given item completely.
     *
     * @throws ItemNotInOrderException    if the item is not in the order
     * @throws InvalidOrderStateException if the order is not open
     */
    public void removeItem(String itemId) {
        state.removeLine(this, itemId);
    }

    void doRemoveLine(String itemId) {
        requireLine(itemId);
        lines.remove(itemId);
    }

    /**
     * Removes the given quantity of an item. When the whole quantity is removed,
     * the line is removed from the order.
     *
     * @throws ItemNotInOrderException  if the item is not in the order
     * @throws InvalidQuantityException if the quantity is not positive or more than ordered
     * @throws InvalidOrderStateException if the order is not open
     */
    public void removeItem(String itemId, int quantity) {
        state.removeItem(this, itemId, quantity);
    }

    void doRemoveItem(String itemId, int quantity) {
        OrderLine line = requireLine(itemId);
        if (quantity <= 0 || quantity > line.getQuantity()) {
            throw new InvalidQuantityException("Cannot remove " + quantity + " of " + itemId
                    + ", the order has " + line.getQuantity());
        }
        if (quantity == line.getQuantity()) {
            lines.remove(itemId);
        } else {
            lines.put(itemId, line.withQuantity(line.getQuantity() - quantity));
        }
    }

    /**
     * Sets the discount policy of the order. The new policy replaces the old
     * one; discounts are not combined.
     *
     * @throws InvalidDiscountException   if the policy is null
     * @throws InvalidOrderStateException if the order is not open
     */
    public void applyDiscount(DiscountPolicy policy) {
        state.applyDiscount(this, policy);
    }

    void doApplyDiscount(DiscountPolicy policy) {
        if (policy == null) {
            throw new InvalidDiscountException("Discount policy must not be null");
        }
        this.discountPolicy = policy;
    }

    /**
     * Marks the order as paid. Taking the money is the job of a payment method;
     * this only moves the order to the paid state.
     *
     * @throws EmptyOrderException        if the order has no items
     * @throws InvalidOrderStateException if the order is not open
     */
    public void markAsPaid() {
        state.markAsPaid(this);
    }

    /**
     * Cancels the order.
     *
     * @throws InvalidOrderStateException if the order is already paid or cancelled
     */
    public void cancel() {
        state.cancel(this);
    }

    /**
     * Returns the current status of the order.
     */
    public OrderStatus getStatus() {
        return state.getStatus();
    }

    void changeState(OrderState newState) {
        this.state = newState;
    }

    /**
     * Returns the price of all lines before the discount, rounded to 2 decimals.
     */
    public BigDecimal getSubtotal() {
        BigDecimal sum = lines.values().stream()
                .map(OrderLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Money.round(sum);
    }

    /**
     * Returns the discount of the current policy, rounded to 2 decimals. The
     * discount is never more than the subtotal, so the total can never be
     * negative.
     *
     * @throws InvalidDiscountException if the policy breaks its contract and
     *                                  returns a missing or negative discount
     */
    public BigDecimal getDiscount() {
        BigDecimal discount = discountPolicy.discountFor(this);
        if (discount == null || discount.signum() < 0) {
            throw new InvalidDiscountException(
                    "Discount must not be missing or negative, but was " + discount);
        }
        return Money.round(discount).min(getSubtotal());
    }

    /**
     * Returns the amount to pay: the subtotal minus the discount, rounded to
     * 2 decimals. Payment methods charge this amount.
     *
     * @throws InvalidDiscountException if the policy returns a missing or negative discount
     */
    public BigDecimal getTotal() {
        return Money.round(getSubtotal().subtract(getDiscount()));
    }

    /**
     * Returns the quantity of the given item in the order, or zero if it is not ordered.
     */
    public int getQuantityOf(String itemId) {
        OrderLine line = lines.get(itemId);
        return line == null ? 0 : line.getQuantity();
    }

    /**
     * Returns whether the order contains at least one age restricted item,
     * such as an alcoholic drink.
     */
    public boolean hasAgeRestrictedItems() {
        return lines.values().stream().anyMatch(line -> line.getItem().isAgeRestricted());
    }

    /**
     * Returns the lines of the order as a read-only list.
     */
    public List<OrderLine> getLines() {
        return List.copyOf(lines.values());
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public DiscountPolicy getDiscountPolicy() {
        return discountPolicy;
    }

    private OrderLine requireLine(String itemId) {
        OrderLine line = lines.get(itemId);
        if (line == null) {
            throw new ItemNotInOrderException("Item " + itemId + " is not in order " + id);
        }
        return line;
    }
}
