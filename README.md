# Restaurant Ordering – Advanced OOP Final Project

[![CI](https://github.com/berkegemenoguz/restaurant-order-system-aoop/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/berkegemenoguz/restaurant-order-system-aoop/actions/workflows/ci.yml)

A small restaurant ordering domain written in **Java 17** with **JUnit 5**.
There is no `main` method, no UI and no console output: the unit tests are the only way the code runs.

The project report (design, patterns, exceptions, SOLID and testing) is
[docs/report.md](docs/report.md), and the same text as a Word file is
[docs/report.docx](docs/report.docx).

## Project structure

```
restaurant-order-system-aoop/
├── pom.xml                         Maven build: Java 17, JUnit 5, JaCoCo
├── .github/workflows/ci.yml        runs mvn -B test on every push to main
├── .editorconfig                   editor settings: UTF-8, LF line endings, 4-space indent
├── CHANGELOG.md                    what changed in each version
├── docs/
│   ├── report.md, report.docx      the project report
│   ├── class-diagram.md            UML class diagrams in Mermaid
│   ├── images/                     the same diagrams as PNG files
│   └── test-matrix.md              a working and a failing test for every public method
└── src/
    ├── main/java/com/restaurant/   production code: 67 classes, interfaces and enums in 11 packages
    └── test/java/com/restaurant/   40 test classes in the same packages, and the shared TestData fixtures
```

Each package has a `package-info.java` that says what it holds. `OrderService`
is at the top and uses the other packages; the domain packages never use the
service, and every package except `common` reports its errors with the classes
of `exception`.

| Package | Main types | Uses |
|---|---|---|
| `service` | `OrderService`, the entry point of every operation | `menu`, `customer`, `order`, `payment`, `repository`, `event` |
| `menu` | `MenuItem` → `Food`, `Drink`, `Dessert`; `MenuCategory`, `Menu`, `MenuItemFactory` | `common` |
| `customer` | `Customer` | – |
| `order` | `Order`, `OrderLine`, `OrderStatus`, `OrderState` and its states, `OrderIdGenerator`, `SequentialOrderIdGenerator` | `menu`, `customer`, `discount`, `common` |
| `discount` | `DiscountPolicy` → `NoDiscount`, `PercentageDiscount`, `WeekdayCategoryDiscount`, `BestDiscount` | `order`, `menu`, `common` |
| `payment` | `PaymentMethod` → `AbstractPaymentMethod` → `CashPayment`, `CreditCardPayment`, `MealVoucherPayment`; `CreditCard`, `MealVoucher`, `Payment`, `PaymentType` | `order`, `common` |
| `repository` | `OrderRepository`, `PaymentRepository` and their in-memory versions | `order`, `payment` |
| `event` | `OrderEvent`, `OrderEventType`, `OrderEventListener`, `OrderEventPublisher` | `common` |
| `report` | `SalesReport`, a listener of order events | `event`, `common` |
| `common` | `Money`, the rounding rule | – |
| `exception` | `RestaurantException`, `PaymentException` and 20 concrete exceptions | – |

`order` and `discount` use each other on purpose: an order keeps a
`DiscountPolicy`, and a policy reads the order to work out the discount
(section 4.6 of the report explains why).

## Run the tests

You need a JDK 17 or newer and Maven 3.6.3 or newer. From the project folder:

```bash
mvn test                                    # compile the code and run all 608 tests
mvn clean test                              # the same, after deleting earlier results
mvn test -Dtest=OrderServiceTest            # one test class
mvn test -Dtest='OrderService*Test'         # every class that matches the pattern
mvn test -Dtest='OrderServiceTest#missingMenuThrowsNullPointerException'   # one test
```

Every push to `main` runs `mvn -B test` on GitHub Actions (Java 17); the badge
above shows the result of the last run.

### Reading the test results

- At the end Maven prints the totals, for example
  `Tests run: 608, Failures: 0, Errors: 0, Skipped: 0`, and `BUILD SUCCESS`.
  If a test fails, Maven lists it with the class, the test name and the
  assertion message, and the build ends with `BUILD FAILURE`.
- `target/surefire-reports/` keeps a `.txt` summary and an XML report for every
  test class. Old files stay there until `mvn clean`.
- A test name says the situation and the expected result, for example
  `cardOverLimitKeepsOrderOpenAndLimitUnchanged`, so a failure can be understood
  from its name.
- [docs/test-matrix.md](docs/test-matrix.md) lists, for every public method,
  one test where it works and one where it fails.

### Coverage

`mvn test` also runs JaCoCo. It watches which code the tests run and writes a
report to `target/site/jacoco/` (`index.html`, plus `jacoco.xml` and
`jacoco.csv` for tools). The CI run uploads the same folder as the
`jacoco-report` artifact: open the **Actions** tab, choose a run of the CI
workflow and download the artifact at the bottom of the run page.

| Counter | Covered |
|---|---|
| Instructions | 100% (2814 / 2814) |
| Lines | 100% (673 / 673) |
| Methods | 100% (245 / 245) |
| Branches | 99.6% (283 / 284) |

608 tests in 40 test classes. The one branch that is not covered is the
"neither paid nor cancelled" case in `SalesReport.onOrderEvent`: `OrderEventType`
has only these two values, so no test can create a third kind of event.

How to read the report:

1. Open `target/site/jacoco/index.html` in a browser. The first page has one
   row per package and a **Total** row at the bottom.
2. **Missed Instructions** and its **Cov.** column count the bytecode
   instructions the tests never ran. **Missed Branches** counts the sides of
   `if`, `switch`, `&&` and `||` that no test took. The next columns give the
   missed and total numbers of **Cxty** (cyclomatic complexity), **Lines**,
   **Methods** and **Classes**.
3. Click a package, then a class, then a method to see its source. Green lines
   were run by the tests, yellow lines were run but not every branch was taken,
   and red lines were never run. A diamond next to a line marks a branch; hold
   the mouse over it to see how many of its branches were missed.
4. JaCoCo adds the data of each run to `target/jacoco.exec`, so a run with
   `-Dtest` after a full run still shows the earlier numbers. Use
   `mvn clean test` for a report that comes from exactly one full run.

## Class diagram

[docs/class-diagram.md](docs/class-diagram.md) has the UML class diagrams of every
package (with fields and methods), an overview, the order life cycle, the
payment sequence and the exception hierarchy. They are written in Mermaid, so
GitHub draws them from the text. The same diagrams are also in
[docs/images](docs/images/) as PNG files.

![Overview of the packages, classes and their relations](docs/images/overview.png)

## Domain

| Entity | Description |
|---|---|
| `MenuItem` (abstract) → `Food`, `Drink`, `Dessert` | Items on the menu, each type with its own price rule |
| `MenuItemFactory` | Creates the right `MenuItem` subtype and gives it a unique id |
| `Menu` | The restaurant menu (get the menu, find / add / remove an item, mark an item unavailable / available) |
| `Customer` | The customer who places an order; age is calculated on a given date |
| `Order` / `OrderLine` | An order and its lines (item + quantity) |
| `PaymentMethod` → `AbstractPaymentMethod` → `CashPayment`, `CreditCardPayment`, `MealVoucherPayment` | Ways to pay an order, each with its own rules |
| `CreditCard` | Card with holder, 16-digit number (only exposed masked), expiry month, credit limit and available limit |
| `MealVoucher` | Prepaid meal voucher with a code, a balance and an expiry date |
| `DiscountPolicy` → `NoDiscount`, `PercentageDiscount`, `WeekdayCategoryDiscount`, `BestDiscount` | Discount rules that can be applied to an open order |
| `Payment` | Immutable receipt of a payment (order, type, amount, date, change, optional reference) |
| `Money` | Single place for the 2-decimal, half-up rounding rule |
| `OrderService` | Entry point for the operations; coordinates the menu, the repositories and the domain objects |
| `OrderRepository` → `InMemoryOrderRepository` | Stores and finds orders (by id or by customer) |
| `PaymentRepository` → `InMemoryPaymentRepository` | Stores the receipt of each paid order (at most one per order) |
| `OrderIdGenerator` → `SequentialOrderIdGenerator` | Gives the id of each new order (`O-1`, `O-2`, ...) |
| `OrderEvent` / `OrderEventType` | Immutable record of something that happened to an order (`ORDER_PAID`, `ORDER_CANCELLED`) |
| `OrderEventPublisher` / `OrderEventListener` | Sends order events to the subscribed listeners |
| `SalesReport` | Listener that adds up the paid amounts per day |

**Operations:** get the menu, create an order, add / remove an item, get the order total, pay an order, cancel an order.

| Operation | `OrderService` method |
|---|---|
| Get the menu | `getMenu()` |
| Create an order | `createOrder(customer, orderDate)` |
| Add an item | `addItem(orderId, itemId, quantity)` |
| Remove an item | `removeItem(orderId, itemId)` / `removeItem(orderId, itemId, quantity)` |
| Get the total | `getOrderTotal(orderId)` |
| Pay an order | `payOrder(orderId, paymentMethod, paymentDate)` |
| Cancel an order | `cancelOrder(orderId, cancellationDate)` |
| Get the receipt of a paid order | `getPaymentFor(orderId)` |
| Get the orders of a customer | `getOrdersOf(customerId)` |

**Menu item rules:**
- *Food*: price is the base price; has a preparation time and a vegetarian flag.
- *Drink*: alcoholic drinks add a 20% special consumption tax.
- *Dessert*: serving with ice cream adds a fixed 15.00.

**Item availability:**
- An item can be marked unavailable (for example when the kitchen runs out of it) without removing it from the menu;
  `markAvailable` brings it back. New items are available.
- `getAvailableItems()` lists only the items that can be ordered now; `getItems()` still lists the whole menu.
- `OrderService.addItem` refuses an unavailable item with `ItemUnavailableException` and the order does not change.
  Items that are already in an order stay there when they become unavailable.

**Order rules:**
- Adding an item that is already in the order increases its quantity.
- Alcoholic drinks can only be ordered by customers who are 18 or older on the order date.
- Removing more than the ordered quantity, or an item that is not in the order, fails.
- `getSubtotal()` is the sum of the lines, `getDiscount()` is the discount of the current policy and
  `getTotal()` is the subtotal minus the discount. Payment methods charge `getTotal()`.

**Discount rules:**
- A new order has `NoDiscount`, so the total is never calculated with a missing policy.
- *Percentage*: a fixed percentage of the subtotal; the percentage must be greater than 0 and at most 100,
  otherwise `InvalidDiscountException`.
- *Weekday and category*: a percentage of the lines of one menu category on one day of the week
  (for example 20% off desserts on Tuesdays). The day comes from the order date.
- *Best discount* (Composite): holds several policies and gives the highest of their discounts, so the customer
  always gets the best deal. It is itself a `DiscountPolicy`, so the order uses it like any other policy, and a
  best discount can contain another best discount. At least one policy is needed, otherwise `InvalidDiscountException`.
- Applying a new policy replaces the old one; discounts are never added together.
- The discount is never more than the subtotal, so the total cannot be negative.
- Discounts are rounded to 2 decimals, half up.

**Order life cycle:**

```
OPEN --markAsPaid()--> PAID        (not allowed when the order is empty)
OPEN --cancel()------> CANCELLED
```

PAID and CANCELLED are final: adding or removing items, applying a discount, paying or cancelling again
throws `InvalidOrderStateException`.

In the service, `payOrder` moves an order to PAID and `cancelOrder` moves it to CANCELLED.
The cancellation date cannot be before the order date (`InvalidOrderException`).

**Payment rules:**
- *All methods*: the order must be given and not empty, its total must be greater than zero (a fully discounted order has nothing to pay), and the payment date is a parameter.
- *Cash*: the tendered amount must cover the total, otherwise `InsufficientPaymentException`; the difference is returned as change.
- *Credit card*:
  - the card must not be expired on the payment date (it is valid until the last day of its expiry month), otherwise `CardExpiredException`;
  - the total must be within the available limit, otherwise `CardLimitExceededException`;
  - a successful payment reduces the available limit, and the receipt shows the masked card number (`**** **** **** 1234`);
  - a failed payment does not change the limit.
- *Meal voucher*:
  - it cannot pay an order that contains alcoholic drinks, otherwise `PaymentNotAllowedException`;
  - the voucher must not be expired on the payment date (it can still be used on its expiry date), otherwise `VoucherExpiredException`;
  - the balance must cover the total, otherwise `InsufficientPaymentException`;
  - a successful payment reduces the balance, and the receipt shows the voucher code.

A payment method only takes the money and returns a `Payment` receipt; it does not change the order status.
`OrderService.payOrder` does the rest:
- it checks that the order is OPEN **before** any money is taken, so a paid or cancelled order is never charged;
- only after the payment method succeeds is the order marked as PAID, the receipt stored and the event published;
- a failed payment leaves everything unchanged: the order stays OPEN, the card limit or voucher balance is not reduced,
  and the order can be paid again with another method;
- `getPaymentFor(orderId)` returns the stored receipt; an order that is not paid has none (`InvalidOrderStateException`).

Dates are always passed as parameters – the system clock is never read.

## Service layer and dependency inversion

`OrderService` does not contain business rules; it finds the objects and lets them do the work
(the order checks its state, the customer's age, the quantities). Its collaborators are passed to the
constructor:

```java
OrderEventPublisher events = new OrderEventPublisher();
OrderService service = new OrderService(
        menu,                              // the menu that orders are taken from
        new InMemoryOrderRepository(),     // OrderRepository: where orders are stored
        new InMemoryPaymentRepository(),   // PaymentRepository: receipts of paid orders
        new SequentialOrderIdGenerator(),  // OrderIdGenerator: ids of new orders
        events);                           // OrderEventPublisher: notifies the listeners
```

Two shorter constructors only fill in defaults (a publisher without listeners and an in-memory
payment repository), so most tests can build the service with the menu, the order repository and the id generator.

- The service depends on the `OrderRepository`, `PaymentRepository` and `OrderIdGenerator` **interfaces**,
  not on a storage or id scheme. A database repository or a UUID generator could be passed in without changing
  the service (Dependency Inversion and Open/Closed principles).
- Tests build the service with a fresh in-memory repository and a sequential id generator, so every test
  starts from a known state and the ids are predictable.
- A missing dependency is a wiring error of the program, so the constructor fails fast with a
  `NullPointerException` and a clear message instead of a domain exception.
- An unknown order id throws `OrderNotFoundException`; an unknown menu item id throws `MenuItemNotFoundException`.
  A failed operation does not change the order.

## Order events (Observer)

When an order is paid or cancelled, `OrderService` publishes an `OrderEvent` (order id, type, date, amount)
through its `OrderEventPublisher`. Any class that implements `OrderEventListener` can subscribe:

```java
List<OrderEvent> received = new ArrayList<>();
events.subscribe(received::add);   // a lambda or method reference is enough

service.payOrder("O-1", new CashPayment(new BigDecimal("500")), LocalDate.of(2026, 12, 4));
// received: [ORDER_PAID, O-1, 2026-12-04, 450.00]
```

- `ORDER_PAID` carries the paid amount and the payment date; `ORDER_CANCELLED` carries the total the order had
  and the cancellation date.
- Events are published **after** the order is saved, so a listener already sees the new status.
- A failed or rejected operation publishes nothing.
- Listeners are called in subscription order; a listener that subscribes twice is called once, and
  `unsubscribe` stops the events.
- The service does not know its listeners, so a new reaction (a sales report, a kitchen screen, loyalty points)
  is a new listener class and needs no change in `OrderService` (Open/Closed principle).
- `OrderEvent` is immutable, so one listener cannot change what the next one receives.

### Sales report

`SalesReport` is an `OrderEventListener` that was added without any change to `OrderService`:

```java
SalesReport report = new SalesReport();
events.subscribe(report);
// ... orders are paid and cancelled through the service ...
report.getRevenueOn(LocalDate.of(2026, 12, 5));            // money taken on one day
report.getRevenueBetween(from, to);                         // both days included
report.getTotalRevenue();
report.getPaidOrderCount(); report.getCancelledOrderCount();
```

- Each `ORDER_PAID` event adds its amount to the revenue of the payment date; cancelled orders are only counted.
- A day without payments has a revenue of `0.00`.
- A missing date, or a range that starts after it ends, throws `InvalidReportException`.

## Design patterns

| Pattern | Where | Why |
|---|---|---|
| Template Method | `MenuItem.getPrice()`, `AbstractPaymentMethod.pay()` | Fixed algorithm in the base class; each subclass supplies only its own step (extra charge, charge rule) |
| Strategy | `PaymentMethod` | Each payment method has its own rules; callers depend only on the interface |
| Strategy | `DiscountPolicy` | Each discount has its own rule; `Order` depends only on the interface, so a new discount needs no change in `Order` |
| Composite | `BestDiscount` | A group of policies is used like one policy and gives the highest discount |
| Null Object | `NoDiscount` | Default policy of a new order, so the total never needs a `null` check |
| State | `OrderState` → `OpenOrderState`, `PaidOrderState`, `CancelledOrderState` | `Order` delegates to its current state, so allowed operations depend on the status without `if/switch` checks |
| Factory | `MenuItemFactory` | Creates the right `MenuItem` subtype from a category and assigns ids, so clients depend only on `MenuItem` |
| Observer | `OrderEventPublisher` (subject), `OrderEventListener` → `SalesReport` (observers) | `OrderService` publishes paid / cancelled events without knowing who listens |
| Repository | `OrderRepository`, `PaymentRepository` → in-memory versions | Hides storage behind an interface (DIP, testability) |
| Dependency Injection | `OrderService` constructor | Collaborators are passed in, so tests and other storage can be plugged in |

## Exception hierarchy

All exceptions are **unchecked** and extend `RestaurantException`. The two base
exceptions are **abstract**: callers can catch them, but the code always throws a
specific one. `EveryExceptionIsThrownTest` breaks each rule once and fails if a
concrete exception has no test that throws it.

```
RestaurantException (abstract)
├── MenuItemNotFoundException
├── DuplicateMenuItemException
├── InvalidMenuItemException
├── InvalidQuantityException
├── InvalidCustomerException
├── InvalidOrderException
├── AgeRestrictionException
├── InvalidDiscountException
├── OrderNotFoundException
├── ItemNotInOrderException
├── ItemUnavailableException
├── InvalidOrderStateException
├── EmptyOrderException
├── InvalidReportException
└── PaymentException (abstract)
    ├── InvalidPaymentException
    ├── InsufficientPaymentException
    ├── CardExpiredException
    ├── CardLimitExceededException
    ├── VoucherExpiredException
    └── PaymentNotAllowedException
```
