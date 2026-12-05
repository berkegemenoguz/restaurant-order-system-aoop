package com.restaurant.report;

import com.restaurant.common.Money;
import com.restaurant.event.OrderEvent;
import com.restaurant.event.OrderEventListener;
import com.restaurant.event.OrderEventType;
import com.restaurant.exception.InvalidReportException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Collects the sales of the restaurant from order events (an <b>Observer</b>).
 * <p>
 * The report subscribes to an {@link com.restaurant.event.OrderEventPublisher}
 * and adds the amount of every {@link OrderEventType#ORDER_PAID} event to the
 * revenue of its payment date. Cancelled orders bring no revenue; they are
 * only counted. The order service does not know this class, so the report was
 * added without changing the service (Open/Closed principle).
 */
public class SalesReport implements OrderEventListener {

    private final SortedMap<LocalDate, BigDecimal> revenueByDate = new TreeMap<>();
    private int paidOrderCount;
    private int cancelledOrderCount;

    /**
     * Records a paid or cancelled order.
     *
     * @throws NullPointerException if the event is null
     */
    @Override
    public void onOrderEvent(OrderEvent event) {
        Objects.requireNonNull(event, "Event must not be null");
        if (event.getType() == OrderEventType.ORDER_PAID) {
            revenueByDate.merge(event.getDate(), event.getAmount(), BigDecimal::add);
            paidOrderCount++;
        } else if (event.getType() == OrderEventType.ORDER_CANCELLED) {
            cancelledOrderCount++;
        }
    }

    /**
     * Returns the money taken on one day, or zero if nothing was paid that day.
     *
     * @throws InvalidReportException if the date is null
     */
    public BigDecimal getRevenueOn(LocalDate date) {
        if (date == null) {
            throw new InvalidReportException("Report date must not be null");
        }
        return Money.round(revenueByDate.getOrDefault(date, Money.ZERO));
    }

    /**
     * Returns the money taken from {@code from} to {@code to}, both days included.
     *
     * @throws InvalidReportException if a date is null or {@code from} is after {@code to}
     */
    public BigDecimal getRevenueBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new InvalidReportException("Report dates must not be null");
        }
        if (from.isAfter(to)) {
            throw new InvalidReportException("Report start date " + from + " is after end date " + to);
        }
        BigDecimal total = revenueByDate.subMap(from, to.plusDays(1)).values().stream()
                .reduce(Money.ZERO, BigDecimal::add);
        return Money.round(total);
    }

    /**
     * Returns all money taken since the report was created.
     */
    public BigDecimal getTotalRevenue() {
        return Money.round(revenueByDate.values().stream().reduce(Money.ZERO, BigDecimal::add));
    }

    /**
     * Returns the revenue of each day that had a payment, in date order, as a read-only map.
     */
    public Map<LocalDate, BigDecimal> getDailyRevenue() {
        return Collections.unmodifiableSortedMap(new TreeMap<>(revenueByDate));
    }

    public int getPaidOrderCount() {
        return paidOrderCount;
    }

    public int getCancelledOrderCount() {
        return cancelledOrderCount;
    }
}
