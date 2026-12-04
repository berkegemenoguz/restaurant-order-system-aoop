package com.restaurant.service;

import com.restaurant.customer.Customer;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.menu.Dessert;
import com.restaurant.menu.Food;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.OrderStatus;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.CreditCard;
import com.restaurant.payment.CreditCardPayment;
import com.restaurant.payment.MealVoucher;
import com.restaurant.payment.MealVoucherPayment;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentType;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderServicePaymentTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 4);

    private final OrderRepository repository = new InMemoryOrderRepository();
    private final Customer customer = new Customer("C-1", "Ayse", LocalDate.of(1995, 3, 10));

    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        Menu menu = new Menu();
        menu.addItem(new Food("F-1", "Burger", new BigDecimal("180.00"), 15, false));
        menu.addItem(new Dessert("S-1", "Baklava", new BigDecimal("90.00"), false));
        service = new OrderService(menu, repository, new SequentialOrderIdGenerator());
        order = service.createOrder(customer, DATE);
        service.addItem(order.getId(), "F-1", 2); // 360.00
        service.addItem(order.getId(), "S-1", 1); //  90.00
    }

    @Test
    void cashPaymentChargesOrderTotal() {
        Payment payment = service.payOrder(order.getId(), new CashPayment(new BigDecimal("500")), DATE);
        assertEquals(new BigDecimal("450.00"), payment.getAmount());
    }

    @Test
    void cashPaymentReturnsChange() {
        Payment payment = service.payOrder(order.getId(), new CashPayment(new BigDecimal("500")), DATE);
        assertEquals(new BigDecimal("50.00"), payment.getChange());
    }

    @Test
    void successfulPaymentMarksOrderAsPaid() {
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("450")), DATE);
        assertEquals(OrderStatus.PAID, repository.findById(order.getId()).getStatus());
    }

    @Test
    void receiptHasOrderIdAndPaymentDate() {
        Payment payment = service.payOrder(order.getId(), new CashPayment(new BigDecimal("450")), DATE);
        assertEquals(order.getId(), payment.getOrderId());
        assertEquals(DATE, payment.getDate());
    }

    @Test
    void creditCardPaymentReducesAvailableLimit() {
        CreditCard card = new CreditCard("Ayse Yilmaz", "4111222233334444", YearMonth.of(2027, 3),
                new BigDecimal("1000"));
        Payment payment = service.payOrder(order.getId(), new CreditCardPayment(card), DATE);
        assertEquals(PaymentType.CREDIT_CARD, payment.getType());
        assertEquals(new BigDecimal("550.00"), card.getAvailableLimit());
    }

    @Test
    void mealVoucherPaymentReducesBalance() {
        MealVoucher voucher = new MealVoucher("MV-100", new BigDecimal("500"), LocalDate.of(2026, 12, 31));
        Payment payment = service.payOrder(order.getId(), new MealVoucherPayment(voucher), DATE);
        assertEquals(PaymentType.MEAL_VOUCHER, payment.getType());
        assertEquals(new BigDecimal("50.00"), voucher.getBalance());
    }

    @Test
    void paymentChargesDiscountedTotal() {
        order.applyDiscount(new PercentageDiscount(new BigDecimal("10")));
        Payment payment = service.payOrder(order.getId(), new CashPayment(new BigDecimal("405")), DATE);
        assertEquals(new BigDecimal("405.00"), payment.getAmount());
    }
}
