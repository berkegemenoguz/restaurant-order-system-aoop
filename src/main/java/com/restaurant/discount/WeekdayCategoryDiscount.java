package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.menu.MenuCategory;
import com.restaurant.order.Order;
import com.restaurant.order.OrderLine;

import java.math.BigDecimal;
import java.time.DayOfWeek;

/**
 * A percentage discount on one menu category on one day of the week, for
 * example 20% off desserts on Tuesdays.
 * <p>
 * The day is taken from the order date, which is given when the order is
 * created, so the system clock is never read. Items of other categories are
 * not discounted.
 */
public final class WeekdayCategoryDiscount implements DiscountPolicy {

    private final DayOfWeek day;
    private final MenuCategory category;
    private final BigDecimal percentage;

    /**
     * Creates a discount on one category on one day of the week.
     *
     * @param day        the day of the week on which the discount is given
     * @param category   the menu category that is discounted
     * @param percentage the discount percentage, greater than 0 and at most 100
     * @throws InvalidDiscountException if the day or category is missing, or
     *                                  the percentage is missing or out of range
     */
    public WeekdayCategoryDiscount(DayOfWeek day, MenuCategory category, BigDecimal percentage) {
        if (day == null) {
            throw new InvalidDiscountException("Discount day must not be null");
        }
        if (category == null) {
            throw new InvalidDiscountException("Discount category must not be null");
        }
        this.day = day;
        this.category = category;
        this.percentage = Percentages.requireValid(percentage);
    }

    /**
     * Returns the percentage of the lines in the discounted category when the
     * order date falls on the discount day, otherwise zero.
     *
     * @param order the order to calculate the discount for
     * @return the discount, rounded to 2 decimals
     * @throws InvalidOrderException if the order is {@code null}
     */
    @Override
    public BigDecimal discountFor(Order order) {
        PolicyChecks.requireOrder(order);
        if (!appliesOn(order)) {
            return Money.ZERO;
        }
        BigDecimal categoryTotal = order.getLines().stream()
                .filter(line -> line.getItem().getCategory() == category)
                .map(OrderLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Percentages.of(categoryTotal, percentage);
    }

    private boolean appliesOn(Order order) {
        return order.getOrderDate().getDayOfWeek() == day;
    }

    /**
     * Returns the day of the week on which the discount is given.
     *
     * @return the discount day
     */
    public DayOfWeek getDay() {
        return day;
    }

    /**
     * Returns the menu category that is discounted.
     *
     * @return the discounted category
     */
    public MenuCategory getCategory() {
        return category;
    }

    /**
     * Returns the discount percentage.
     *
     * @return the percentage, for example {@code 20} for 20%
     */
    public BigDecimal getPercentage() {
        return percentage;
    }
}
