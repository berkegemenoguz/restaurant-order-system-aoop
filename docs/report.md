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
