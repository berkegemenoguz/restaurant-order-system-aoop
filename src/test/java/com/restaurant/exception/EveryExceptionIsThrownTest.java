package com.restaurant.exception;

import com.restaurant.customer.Customer;
import com.restaurant.discount.PercentageDiscount;
import com.restaurant.menu.Food;
import com.restaurant.menu.Menu;
import com.restaurant.order.Order;
import com.restaurant.order.SequentialOrderIdGenerator;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.CreditCard;
import com.restaurant.payment.CreditCardPayment;
import com.restaurant.payment.MealVoucher;
import com.restaurant.payment.MealVoucherPayment;
import com.restaurant.report.SalesReport;
import com.restaurant.repository.InMemoryOrderRepository;
import com.restaurant.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static com.restaurant.TestData.ayse;
import static com.restaurant.TestData.beer;
import static com.restaurant.TestData.burger;
import static com.restaurant.TestData.menuOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the rule "every custom exception is thrown by at least one test".
 * <p>
 * Each scenario below breaks one business rule through the public API and
 * expects exactly one custom exception. A second test finds every concrete
 * exception class of the {@code com.restaurant.exception} package and fails
 * when one of them has no scenario, so a new exception cannot be added
 * without a test that throws it.
 */
class EveryExceptionIsThrownTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 6);
    private static final String CARD_NUMBER = "4111222233334444";

    /** One broken rule and the exception it must cause. */
    record Scenario(Class<? extends RestaurantException> type, String rule, Executable action) {
        @Override
        public String toString() {
            return type.getSimpleName() + " when " + rule;
        }
    }

    static Stream<Scenario> scenarios() {
        return Stream.of(
                new Scenario(AgeRestrictionException.class, "a minor orders a beer",
                        () -> new Order("O-1", new Customer("C-9", "Can", LocalDate.of(2012, 5, 1)), DATE)
                                .addItem(beer(), 1)),
                new Scenario(CardExpiredException.class, "an expired card pays",
                        () -> new CreditCardPayment(new CreditCard("Ayse", CARD_NUMBER, YearMonth.of(2026, 11),
                                new BigDecimal("1000"))).pay(burgerOrder(), DATE)),
                new Scenario(CardLimitExceededException.class, "the card limit is too low",
                        () -> new CreditCardPayment(new CreditCard("Ayse", CARD_NUMBER, YearMonth.of(2027, 3),
                                new BigDecimal("10"))).pay(burgerOrder(), DATE)),
                new Scenario(DuplicateMenuItemException.class, "an item id is added to the menu twice",
                        () -> menuOf(burger()).addItem(burger())),
                new Scenario(EmptyOrderException.class, "an empty order is paid",
                        () -> new Order("O-1", ayse(), DATE).markAsPaid()),
                new Scenario(InsufficientPaymentException.class, "the cash does not cover the total",
                        () -> new CashPayment(new BigDecimal("1.00")).pay(burgerOrder(), DATE)),
                new Scenario(InvalidCustomerException.class, "a customer has a blank id",
                        () -> new Customer(" ", "Ayse", LocalDate.of(1995, 3, 10))),
                new Scenario(InvalidDiscountException.class, "a discount is zero percent",
                        () -> new PercentageDiscount(BigDecimal.ZERO)),
                new Scenario(InvalidMenuItemException.class, "a menu item has a blank name",
                        () -> new Food("F-1", " ", new BigDecimal("10.00"), 10, false)),
                new Scenario(InvalidOrderException.class, "an order has a blank id",
                        () -> new Order(" ", ayse(), DATE)),
                new Scenario(InvalidOrderStateException.class, "an item is added to a paid order",
                        () -> paidOrder().addItem(burger(), 1)),
                new Scenario(InvalidPaymentException.class, "the tendered cash is zero",
                        () -> new CashPayment(BigDecimal.ZERO)),
                new Scenario(InvalidQuantityException.class, "zero of an item is ordered",
                        () -> new Order("O-1", ayse(), DATE).addItem(burger(), 0)),
                new Scenario(InvalidReportException.class, "the report date is missing",
                        () -> new SalesReport().getRevenueOn(null)),
                new Scenario(ItemNotInOrderException.class, "an item that was not ordered is removed",
                        () -> new Order("O-1", ayse(), DATE).removeItem("F-1")),
                new Scenario(ItemUnavailableException.class, "an unavailable item is ordered",
                        EveryExceptionIsThrownTest::orderUnavailableItem),
                new Scenario(MenuItemNotFoundException.class, "an unknown item is looked up",
                        () -> menuOf(burger()).findById("X-1")),
                new Scenario(OrderNotFoundException.class, "an unknown order is looked up",
                        () -> new InMemoryOrderRepository().findById("O-404")),
                new Scenario(PaymentNotAllowedException.class, "a meal voucher pays for alcohol",
                        () -> new MealVoucherPayment(new MealVoucher("MV-1", new BigDecimal("500"), DATE))
                                .pay(beerOrder(), DATE)),
                new Scenario(VoucherExpiredException.class, "an expired meal voucher pays",
                        () -> new MealVoucherPayment(new MealVoucher("MV-1", new BigDecimal("500"), DATE.minusDays(1)))
                                .pay(burgerOrder(), DATE)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void scenarioThrowsExactlyItsExceptionWithAMessage(Scenario scenario) {
        RestaurantException thrown = assertThrows(scenario.type(), scenario.action());
        assertEquals(scenario.type(), thrown.getClass());
        assertFalse(thrown.getMessage() == null || thrown.getMessage().isBlank());
    }

    @Test
    void everyConcreteCustomExceptionHasAScenario() throws IOException, URISyntaxException {
        List<String> declared = names(concreteCustomExceptions());
        List<String> covered = names(scenarios().map(Scenario::type).toList());
        assertEquals(declared, covered, "Every custom exception needs a scenario that throws it");
    }

    @Test
    void scanFindsTheConcreteExceptionsButNotTheAbstractBases() throws IOException, URISyntaxException {
        List<Class<?>> found = concreteCustomExceptions();
        assertTrue(found.contains(AgeRestrictionException.class));
        assertTrue(found.contains(VoucherExpiredException.class));
        assertFalse(found.contains(RestaurantException.class));
        assertFalse(found.contains(PaymentException.class));
    }

    /** Finds the non-abstract subclasses of RestaurantException in the compiled exception package. */
    private static List<Class<?>> concreteCustomExceptions() throws IOException, URISyntaxException {
        String packageName = RestaurantException.class.getPackageName();
        Path classes = Path.of(RestaurantException.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path packageDir = classes.resolve(packageName.replace('.', '/'));
        List<Class<?>> found = new ArrayList<>();
        try (Stream<Path> files = Files.list(packageDir)) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".class") || name.contains("$") || name.startsWith("package-info")) {
                    continue;
                }
                Class<?> type = load(packageName + "." + name.substring(0, name.length() - ".class".length()));
                if (RestaurantException.class.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers())) {
                    found.add(type);
                }
            }
        }
        return found;
    }

    private static Class<?> load(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Cannot load " + className, e);
        }
    }

    private static List<String> names(List<? extends Class<?>> types) {
        return types.stream().map(Class::getSimpleName).distinct().sorted(Comparator.naturalOrder()).toList();
    }

    private static Order burgerOrder() {
        Order order = new Order("O-1", ayse(), DATE);
        order.addItem(burger(), 1);
        return order;
    }

    private static Order beerOrder() {
        Order order = new Order("O-1", ayse(), DATE);
        order.addItem(beer(), 1);
        return order;
    }

    private static Order paidOrder() {
        Order order = burgerOrder();
        order.markAsPaid();
        return order;
    }

    private static void orderUnavailableItem() {
        Menu menu = menuOf(burger());
        menu.markUnavailable("F-1");
        OrderService service = new OrderService(menu, new InMemoryOrderRepository(), new SequentialOrderIdGenerator());
        Order order = service.createOrder(ayse(), DATE);
        service.addItem(order.getId(), "F-1", 1);
    }
}
