package com.restaurant.report;

import com.restaurant.common.Money;
import com.restaurant.customer.Customer;
import com.restaurant.event.OrderEvent;
import com.restaurant.event.OrderEventPublisher;
import com.restaurant.event.OrderEventType;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidReportException;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.payment.CashPayment;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.service.OrderService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.menuOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SalesReportTest {

    private static final LocalDate DEC_4 = LocalDate.of(2026, 12, 4);
    private static final LocalDate DEC_5 = LocalDate.of(2026, 12, 5);
    private static final LocalDate DEC_6 = LocalDate.of(2026, 12, 6);

    private final SalesReport report = new SalesReport();

    private static OrderEvent paid(String orderId, LocalDate date, String amount) {
        return new OrderEvent(orderId, OrderEventType.ORDER_PAID, date, new BigDecimal(amount));
    }

    private static OrderEvent cancelled(String orderId, LocalDate date, String amount) {
        return new OrderEvent(orderId, OrderEventType.ORDER_CANCELLED, date, new BigDecimal(amount));
    }

    // --- success ---

    @Test
    void newReportHasNoRevenue() {
        assertEquals(Money.ZERO, report.getTotalRevenue());
        assertEquals(Money.ZERO, report.getRevenueOn(DEC_4));
        assertEquals(0, report.getPaidOrderCount());
        assertTrue(report.getDailyRevenue().isEmpty());
    }

    @Test
    void paidAmountsOfOneDayAreAddedUp() {
        report.onOrderEvent(paid("O-1", DEC_4, "120.50"));
        report.onOrderEvent(paid("O-2", DEC_4, "79.50"));
        assertEquals(new BigDecimal("200.00"), report.getRevenueOn(DEC_4));
        assertEquals(2, report.getPaidOrderCount());
    }

    @Test
    void revenueIsKeptPerDay() {
        report.onOrderEvent(paid("O-1", DEC_4, "100.00"));
        report.onOrderEvent(paid("O-2", DEC_5, "40.00"));
        assertEquals(new BigDecimal("100.00"), report.getRevenueOn(DEC_4));
        assertEquals(new BigDecimal("40.00"), report.getRevenueOn(DEC_5));
        assertEquals(Money.ZERO, report.getRevenueOn(DEC_6));
    }

    @Test
    void cancelledOrdersBringNoRevenueButAreCounted() {
        report.onOrderEvent(cancelled("O-1", DEC_4, "300.00"));
        assertEquals(Money.ZERO, report.getRevenueOn(DEC_4));
        assertEquals(1, report.getCancelledOrderCount());
        assertEquals(0, report.getPaidOrderCount());
    }

    @Test
    void revenueBetweenIncludesBothEndDays() {
        report.onOrderEvent(paid("O-1", DEC_4, "10.00"));
        report.onOrderEvent(paid("O-2", DEC_5, "20.00"));
        report.onOrderEvent(paid("O-3", DEC_6, "30.00"));
        assertEquals(new BigDecimal("60.00"), report.getRevenueBetween(DEC_4, DEC_6));
        assertEquals(new BigDecimal("50.00"), report.getRevenueBetween(DEC_5, DEC_6));
        assertEquals(new BigDecimal("20.00"), report.getRevenueBetween(DEC_5, DEC_5));
    }

    @Test
    void totalRevenueIsTheSumOfAllDays() {
        report.onOrderEvent(paid("O-1", DEC_4, "10.00"));
        report.onOrderEvent(paid("O-2", DEC_6, "15.25"));
        assertEquals(new BigDecimal("25.25"), report.getTotalRevenue());
    }

    @Test
    void dailyRevenueIsSortedByDateAndReadOnly() {
        report.onOrderEvent(paid("O-1", DEC_6, "30.00"));
        report.onOrderEvent(paid("O-2", DEC_4, "10.00"));
        Map<LocalDate, BigDecimal> daily = report.getDailyRevenue();
        assertEquals(List.of(DEC_4, DEC_6), List.copyOf(daily.keySet()));
        assertThrows(UnsupportedOperationException.class, () -> daily.put(DEC_5, BigDecimal.ONE));
    }

    @Test
    void reportCollectsSalesFromOrderServiceThroughThePublisher() {
        Menu menu = menuOf(burger());
        OrderEventPublisher publisher = new OrderEventPublisher();
        publisher.subscribe(report);
        OrderService service = new OrderService(menu, new InMemoryOrderRepository(),
                new SequentialOrderIdGenerator(), publisher);
        Customer customer = ayse();

        Order first = service.createOrder(customer, DEC_4);
        service.addItem(first.getId(), "F-1", 2);
        service.payOrder(first.getId(), new CashPayment(new BigDecimal("400")), DEC_5);
        Order second = service.createOrder(customer, DEC_5);
        service.addItem(second.getId(), "F-1", 1);
        service.cancelOrder(second.getId(), DEC_5);
        Order third = service.createOrder(customer, DEC_5);
        service.addItem(third.getId(), "F-1", 1);
        assertThrows(InsufficientPaymentException.class,
                () -> service.payOrder(third.getId(), new CashPayment(new BigDecimal("50")), DEC_5));

        assertEquals(new BigDecimal("360.00"), report.getRevenueOn(DEC_5));
        assertEquals(Money.ZERO, report.getRevenueOn(DEC_4));
        assertEquals(1, report.getPaidOrderCount());
        assertEquals(1, report.getCancelledOrderCount());
    }

    // --- failure ---

    @Test
    void revenueOnNullDateThrowsInvalidReportException() {
        InvalidReportException e = assertThrows(InvalidReportException.class, () -> report.getRevenueOn(null));
        assertEquals("Report date must not be null", e.getMessage());
    }

    @Test
    void revenueBetweenWithMissingDateThrowsInvalidReportException() {
        assertThrows(InvalidReportException.class, () -> report.getRevenueBetween(null, DEC_5));
        assertThrows(InvalidReportException.class, () -> report.getRevenueBetween(DEC_4, null));
    }

    @Test
    void revenueBetweenWithStartAfterEndThrowsInvalidReportException() {
        InvalidReportException e = assertThrows(InvalidReportException.class,
                () -> report.getRevenueBetween(DEC_6, DEC_4));
        assertEquals("Report start date 2026-12-06 is after end date 2026-12-04", e.getMessage());
    }

    @Test
    void nullEventThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> report.onOrderEvent(null));
        assertEquals(0, report.getPaidOrderCount());
    }
}
