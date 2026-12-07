# Restaurant Ordering System: Final Project Report

| | |
|---|---|
| Course | Advanced Object-Oriented Programming |
| Project | Topic 1, Restaurant ordering |
| Student | Berk Egemen Oğuz |
| Repository | <https://github.com/berkegemenoguz/restaurant-order-system-aoop> |

## Introduction

This project is a set of Java classes and JUnit tests that manage the orders
of a small restaurant. As the assignment asks, there is no running program:
there is no `main` method, no menu, no user interface, no `Scanner` and no
`System.out`. The tests are the only code that runs the classes. Maven builds
the project and runs the tests with `mvn test`, GitHub Actions runs the same
command on every push, and JaCoCo measures how much of the code the tests
run.

The design starts from the domain brief: menu items (food, drinks and
desserts), orders, customers and payments, and the operations get the menu,
create an order, add or remove an item, get the order total, pay an order and
cancel an order. All of them are reached through one entry point,
`OrderService`. The rule of the brief, at least two payment methods with
different rules, is met with three methods: cash, credit card and meal
voucher.

The rest of the report follows the five parts the assignment asks for:
the design overview (section 1), the design patterns (section 2), the
exceptions (section 3), the SOLID principles (section 4) and the testing
(section 5). Before that, the tables below show where each part of the
assignment is answered in the code.

### The project in numbers

| | |
|---|---|
| Language and tools | Java 17, Maven, JUnit 5, JaCoCo, GitHub Actions |
| Production code | 67 classes, interfaces and enums in 11 packages |
| Exceptions | 2 abstract base exceptions and 20 concrete exceptions, all unchecked |
| Tests | 606 tests in 40 test classes, all passing |
| Coverage | 100% of lines and methods, 99.6% of branches (the one branch left cannot be reached, see section 5) |
| History | 81 commits from 25 November to 7 December 2026 |

## Requirement mapping

### Entities

| Entity in the brief | Classes |
|---|---|
| Menu items: food, drinks, desserts | `MenuItem` (abstract), `Food`, `Drink`, `Dessert`, `MenuCategory`; kept in a `Menu` and made by `MenuItemFactory` |
| Order | `Order`, `OrderLine`, `OrderStatus`; the states `OrderState`, `OpenOrderState`, `PaidOrderState`, `CancelledOrderState`; ids from `OrderIdGenerator` |
| Customer | `Customer` |
| Payment | `PaymentMethod`, `AbstractPaymentMethod`, `CashPayment`, `CreditCardPayment`, `MealVoucherPayment`, `CreditCard`, `MealVoucher`, the receipt `Payment` and `PaymentType` |

Some classes are not entities of the brief but were needed by the design:
the discount policies in `discount`, the repositories in `repository`, the
order events in `event`, the daily sales report in `report` and the money
rounding helper `Money` in `common`.

### Operations

Every operation of the brief is a public method of `OrderService`. The
service finds the order and the menu item, and the domain classes check the
rules. When a rule is broken the method throws one of the project's
exceptions with a message that names the value that was wrong; no method
returns `null` or prints an error.

| Operation | Method | Rules checked (exception when broken) | Example tests |
|---|---|---|---|
| Get the menu | `OrderService.getMenu()` | returns a read-only list of the menu items | `OrderServiceTest.getMenuReturnsMenuItems` |
| Create an order | `OrderService.createOrder(customer, orderDate)` | a customer is given (`InvalidCustomerException`); a date is given (`InvalidOrderException`); the id comes from the `OrderIdGenerator` | `createOrderReturnsOpenEmptyOrder`, `createOrderWithoutCustomerThrowsInvalidCustomerException` |
| Add an item | `OrderService.addItem(orderId, itemId, quantity)`, then `Order.addItem(item, quantity)` | the order exists (`OrderNotFoundException`); the item is on the menu (`MenuItemNotFoundException`) and available (`ItemUnavailableException`); the quantity is positive (`InvalidQuantityException`); an alcoholic drink needs a customer who is 18 on the order date (`AgeRestrictionException`); the order is open (`InvalidOrderStateException`) | `addItemAddsMenuItemToOrder`, `addUnknownMenuItemThrowsMenuItemNotFoundException`, `minorOrderingAlcoholicDrinkThrowsAgeRestrictionException` |
| Remove an item | `OrderService.removeItem(orderId, itemId)` and `removeItem(orderId, itemId, quantity)` | the item is in the order (`ItemNotInOrderException`); the quantity is positive and not more than ordered (`InvalidQuantityException`); the order is open (`InvalidOrderStateException`) | `removeItemRemovesWholeLine`, `removeMoreThanOrderedThrowsInvalidQuantityException` |
| Get the order total | `OrderService.getOrderTotal(orderId)`, then `Order.getTotal()` | total = subtotal minus the discount of the order's `DiscountPolicy`, rounded to 2 decimals; the discount is never negative (`InvalidDiscountException`) and never more than the subtotal | `totalIncludesOrderDiscount`, `discountIsCappedAtSubtotal`, `totalOfUnknownOrderThrowsOrderNotFoundException` |
| Pay an order | `OrderService.payOrder(orderId, method, date)`, then `PaymentMethod.pay(order, date)` | the order is open (`InvalidOrderStateException`) and not empty (`EmptyOrderException`); the rules of the payment method (subclasses of `PaymentException`, see below); a failed payment leaves the order open | `successfulPaymentMarksOrderAsPaid`, `payingEmptyOrderThrowsEmptyOrderException` |
| Cancel an order | `OrderService.cancelOrder(orderId, cancellationDate)` | only an open order can be cancelled (`InvalidOrderStateException`); the date is given and not before the order date (`InvalidOrderException`) | `cancelOrderMarksOrderAsCancelled`, `cancellationDateBeforeOrderDateThrowsInvalidOrderException` |

The service also has a few operations that the brief does not ask for but
that a restaurant needs: `getPaymentFor(orderId)` gives the receipt of a paid
order again, `getOrdersOf(customerId)` lists the orders of a customer, the
menu can mark an item as unavailable for a while, an order can get a
discount policy, and a `SalesReport` adds up the revenue of every day from
the events the service publishes.

### Payment rules

The brief asks for at least two payment methods with different rules. The
project has three. All of them share the first three rules, which
`AbstractPaymentMethod` checks before it calls the method's own step; the
other rules belong to one method each.

| Method | Rule | Exception when broken |
|---|---|---|
| all | an order and a payment date are given | `InvalidPaymentException` |
| all | the order is not empty | `EmptyOrderException` |
| all | the total is greater than zero | `InvalidPaymentException` |
| cash | the tendered amount covers the total; the change is given back on the receipt | `InsufficientPaymentException` |
| credit card | the card is not expired on the payment date | `CardExpiredException` |
| credit card | the available limit covers the total | `CardLimitExceededException` |
| meal voucher | the order has no alcoholic drink | `PaymentNotAllowedException` |
| meal voucher | the voucher is not expired on the payment date | `VoucherExpiredException` |
| meal voucher | the balance covers the total | `InsufficientPaymentException` |

A failed payment changes nothing: the order stays open, the card limit and
the voucher balance stay the same, and no receipt is stored.

### Project rules

| Rule of the assignment | How the project meets it | Where it is shown |
|---|---|---|
| No running program, no `main`, no menu or user interface, no `Scanner` or `System.out` | The code is a library of classes; only the tests call it. | Searching the sources for `main`, `Scanner` or `System.out` finds nothing. |
| Git and GitHub, meaningful commits over at least two weeks | Each commit is one small step with a message that says what changed, from the first classes on 25 November to the release. | The commit history on GitHub. |
| Own exceptions: one base and more specific ones, a clear message, no `null`, no printing | `RestaurantException` is the base and 20 specific exceptions extend it, six of them through `PaymentException`. Every message names the value that was wrong. A value that may be missing is returned as `Optional`. | Section 3. |
| Every public method tested when it works and when it fails | Each public method (not plain getters) has a test for both cases. | Section 5 and `docs/test-matrix.md`. |
| Every exception thrown by at least one test | `EveryExceptionIsThrownTest` throws each of the 20 exceptions and fails if a new exception has no test. | Section 3. |
| Each test checks one behavior and its name says which | A test name says the situation and the result, for example `expiredCardThrowsCardExpiredException`. | Section 5. |
| Design patterns and SOLID | Template Method, Factory, State, Strategy, Null Object, Composite, Repository, Observer and Dependency Injection. | Sections 2 and 4. |
| A method that depends on a date takes it as a parameter | Orders, payments, cancellations, the customer's age, card and voucher expiry and the weekday discount all take a `LocalDate` (or use the order date); the system clock is never read. | Searching the sources for `now()` finds nothing. |

## 1. Design overview

### 1.1 Final UML diagram

Figure 1 shows the packages, the classes and how they are related. To keep
it readable it shows the class names only; the diagrams of each package in
section 1.3 show the fields and the methods. The diagrams use the usual UML
notation: an open arrow is an association (a field), a dashed arrow is a
dependency (a class uses or creates the other), a hollow triangle is
inheritance (solid line) or an implemented interface (dashed line), and a
diamond marks the whole in a composition (filled) or an aggregation
(hollow). Abstract classes and interfaces have italic names, and static
members are underlined. The same diagrams are kept as Mermaid text in
`docs/class-diagram.md`, so they change together with the code.

![Figure 1. Overview of the packages, classes and their relations](images/overview.png)

### 1.2 Packages

The code is split into packages by domain concept. `OrderService` is at
the top and uses the other packages; the domain packages never use the
service, and every package uses `exception` for its errors.

| Package | What it holds | Uses |
|---|---|---|
| `service` | `OrderService`, the entry point of every operation | `menu`, `customer`, `order`, `payment`, `repository`, `event` |
| `menu` | menu items, the menu and the factory that creates items | `common` |
| `customer` | the customer | — |
| `order` | the order, its lines, its states and the order id generator | `menu`, `customer`, `discount`, `common` |
| `discount` | the discount policies | `order`, `menu`, `common` |
| `payment` | the payment methods, the card, the voucher and the receipt | `order`, `common` |
| `repository` | where orders and payments are kept | `order`, `payment` |
| `event` | order events and the publisher that sends them to listeners | `common` |
| `report` | the daily sales report, a listener of order events | `event`, `common` |
| `common` | the money rounding rule | — |
| `exception` | the exception hierarchy (section 3) | — |

`order` and `discount` use each other on purpose: an order keeps a
`DiscountPolicy`, and a policy reads the order to work out the discount.
Only the `DiscountPolicy` interface and the public reading methods of
`Order` are involved, so neither package depends on how the other one is
built.

### 1.3 Classes

#### service

| Class | Kind | Responsibility |
|---|---|---|
| `OrderService` | class | The entry point for the operations of the brief: get the menu, create an order, add and remove items, get the total, pay and cancel. It finds the order and the menu item and lets the domain classes check the rules. It gets every collaborator through its constructor, stores changed orders and receipts in the repositories, and publishes an event after a payment or a cancellation. |

![Figure 2. The service and the repositories](images/service.png)

#### menu

| Class | Kind | Responsibility |
|---|---|---|
| `MenuItem` | abstract class | Base of everything that can be ordered: id, name and base price. `getPrice()` adds the `extraCharge()` of the subclass to the base price and rounds it. Two items are equal when they have the same id. |
| `Food` | class | A main dish or starter, with a preparation time and a vegetarian flag. It has no extra charge. |
| `Drink` | class | A drink with a volume. An alcoholic drink adds a 20% alcohol tax to its price and is age restricted. |
| `Dessert` | class | A dessert that can come with ice cream, which adds 15.00 to the price. |
| `MenuCategory` | enum | `FOOD`, `DRINK` and `DESSERT`. |
| `Menu` | class | Keeps the menu items in the order they were added, finds and removes them by id, and can mark an item as unavailable for a while without removing it. |
| `MenuItemFactory` | class | Creates the right subclass for a category and gives each new item an id with a category prefix (`F-1`, `D-1`, `S-1`). An id is used only when the item is really created. |

![Figure 3. The menu package](images/menu.png)

#### customer and order

| Class | Kind | Responsibility |
|---|---|---|
| `Customer` | class | A customer with an id, a name and a birth date. Its age and whether it is an adult (18 or older) are worked out for a date given as a parameter. Two customers are equal when they have the same id. |
| `Order` | class | An order of one customer on one date. It holds one line per menu item and gives every operation that depends on its status to its current state. It also works out the subtotal, the discount of its discount policy (never more than the subtotal) and the total. |
| `OrderLine` | immutable class | A menu item and its quantity, with the line total. Changing the quantity returns a new line. |
| `OrderState` | interface | The operations whose result depends on the status of the order. Each state decides whether an operation is allowed and which state comes next. |
| `OpenOrderState` | package-private class | The state of a new order: items can be added and removed, a discount can be set, and the order can be paid (if it is not empty) or cancelled. |
| `ClosedOrderState` | abstract package-private class | Base of the final states: every operation throws `InvalidOrderStateException`. |
| `PaidOrderState`, `CancelledOrderState` | package-private classes | The two final states; they only report their status. |
| `OrderStatus` | enum | `OPEN`, `PAID` and `CANCELLED`, as reported by the current state. |
| `OrderIdGenerator` | interface | Gives the id of a new order, so the service does not decide how ids look. |
| `SequentialOrderIdGenerator` | class | Ids from a prefix and a counter (`O-1`, `O-2`, ...), which keeps the tests predictable. |
| `Money` (in `common`) | utility class | The one place where amounts are rounded: 2 decimals, half up. |

![Figure 4. The order, its states and the customer](images/order.png)

#### discount

| Class | Kind | Responsibility |
|---|---|---|
| `DiscountPolicy` | interface | Works out how much discount an order gets. |
| `NoDiscount` | class (single instance) | No discount. Every new order starts with it, so the total never has to check for a missing policy. |
| `PercentageDiscount` | class | A fixed percentage (more than 0, at most 100) of the subtotal. |
| `WeekdayCategoryDiscount` | class | A percentage off the lines of one category on one day of the week, for example 20% off desserts on Tuesdays. The day comes from the order date. |
| `BestDiscount` | class | Holds several policies and gives the largest of their discounts, never their sum. |
| `Percentages` | package-private helper | Checks a percentage and applies it, the same way for every policy. |
| `PolicyChecks` | package-private helper | Rejects a missing order with the same exception and message in every policy. |

![Figure 5. The discount package](images/discount.png)

#### payment

| Class | Kind | Responsibility |
|---|---|---|
| `PaymentMethod` | interface | Pays an order on a date and returns a receipt. It does not change the order status; that is the job of the service. |
| `AbstractPaymentMethod` | abstract class | Does the checks every method needs (order and date given, order not empty, total above zero) and then calls the `charge(...)` step of the subclass. |
| `CashPayment` | class | The tendered amount must cover the total; the change is written on the receipt. |
| `CreditCardPayment` | class | The card must not be expired on the payment date and its available limit must cover the total. A payment lowers the limit, and the receipt carries the masked card number. |
| `MealVoucherPayment` | class | The voucher must not be expired, its balance must cover the total and the order must not contain alcohol. A payment lowers the balance, and the receipt carries the voucher code. |
| `CreditCard` | class | Holder name, 16-digit number, expiry month, credit limit and the part of it still available. |
| `MealVoucher` | class | A prepaid meal card with a code, a balance and an expiry date. |
| `Payment` | immutable class | The receipt: order id, payment type, amount, date, change and an optional reference. |
| `PaymentType` | enum | `CASH`, `CREDIT_CARD` and `MEAL_VOUCHER`. |

![Figure 6. The payment package](images/payment.png)

#### repository

| Class | Kind | Responsibility |
|---|---|---|
| `OrderRepository` | interface | Saves orders and finds them by id or by customer; an unknown id throws `OrderNotFoundException`. |
| `InMemoryOrderRepository` | class | Keeps orders in a map in the order they were first saved. A new repository is empty, so tests do not affect each other. |
| `PaymentRepository` | interface | Saves the receipts of paid orders, at most one per order, and finds the receipt of an order as an `Optional`. |
| `InMemoryPaymentRepository` | class | Keeps receipts in a map by order id. |

#### event and report

| Class | Kind | Responsibility |
|---|---|---|
| `OrderEvent` | immutable class | What happened to which order, on which date and for which amount. |
| `OrderEventType` | enum | `ORDER_PAID` and `ORDER_CANCELLED`. |
| `OrderEventListener` | interface | Anything that wants to react when an order is paid or cancelled. |
| `OrderEventPublisher` | class | Keeps the listeners and sends each event to all of them, in the order they subscribed. |
| `SalesReport` | class | A listener that adds the amount of every paid order to the revenue of its payment date and counts paid and cancelled orders. It answers the revenue of a day, of a period and in total. |

![Figure 7. Order events and the sales report](images/events.png)

#### exception

`RestaurantException` and `PaymentException` are the two abstract base
classes, and 20 concrete exceptions extend them. Section 3 describes the
hierarchy and lists where each exception is thrown.

### 1.4 How the classes work together

Paying an order shows how the parts fit. `OrderService.payOrder(orderId,
method, date)` finds the order in the `OrderRepository` and checks that it
is open, so a paid or cancelled order is never charged. It then calls
`method.pay(order, date)`. The `AbstractPaymentMethod` checks what every
method needs and hands over to the `charge(...)` step of the cash, card or
voucher class, which checks its own rules and returns a `Payment` receipt.
Only after that does the service mark the order as paid, which moves it
from the open state to the paid state, save the order and the receipt, and
publish an `ORDER_PAID` event. The `SalesReport` receives the event and adds
the amount to the revenue of that day. If any rule is broken, an exception
stops the flow before the order is changed, so the order stays open and
can be paid with another method.
