# Restaurant Ordering System: Final Project Report

**Course:** Advanced Object-Oriented Programming\
**Project:** Topic 1, Restaurant ordering\
**Student:** Berk Egemen Oğuz\
**Repository:** <https://github.com/berkegemenoguz/restaurant-order-system-aoop>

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

| Item | Value |
|------|----------------|
| Language and tools | Java 17, Maven, JUnit 5, JaCoCo, GitHub Actions |
| Production code | 67 classes, interfaces and enums in 11 packages |
| Exceptions | 2 abstract base exceptions and 20 concrete exceptions, all unchecked |
| Tests | 608 tests in 40 test classes, all passing |
| Coverage | 100% of lines and methods, 99.6% of branches (the one branch left cannot be reached, see section 5) |
| History | 101 commits from 25 November to 8 December 2026; the last one is tagged `v1.0.0` |

## Requirement mapping

### Entities

| Entity in the brief | Classes |
|------|----------------|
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
|-----|--------|------------|--------|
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
|----|--------------|------|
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
|------|----------|------|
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
service, and every package except `common` reports its errors with the
classes of `exception`.

| Package | What it holds | Uses |
|----|----------|--------|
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
`DiscountPolicy`, and a policy reads the order to work out the discount
(section 4.6 explains why this is acceptable).

### 1.3 Classes

#### service

| Class | Kind | Responsibility |
|-----|----|-------------|
| `OrderService` | class | The entry point for the operations of the brief: get the menu, create an order, add and remove items, get the total, pay and cancel. It finds the order and the menu item and lets the domain classes check the rules. It gets every collaborator through its constructor, stores changed orders and receipts in the repositories, and publishes an event after a payment or a cancellation. |

![Figure 2. The service and the repositories](images/service.png)

#### menu

| Class | Kind | Responsibility |
|-----|----|-------------|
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
|-----|----|-------------|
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
|-----|----|-------------|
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
|-----|----|-------------|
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
|-----|----|-------------|
| `OrderRepository` | interface | Saves orders and finds them by id or by customer; an unknown id throws `OrderNotFoundException`. |
| `InMemoryOrderRepository` | class | Keeps orders in a map in the order they were first saved. A new repository is empty, so tests do not affect each other. |
| `PaymentRepository` | interface | Saves the receipts of paid orders, at most one per order, and finds the receipt of an order as an `Optional`. |
| `InMemoryPaymentRepository` | class | Keeps receipts in a map by order id. |

#### event and report

| Class | Kind | Responsibility |
|-----|----|-------------|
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

## 2. Design patterns

The table lists the patterns and where they are used. Each one was chosen
for a concrete problem in the brief, described below: what the problem is,
how the pattern solves it and why it fits better than the simpler
alternative.

| Pattern | Where | Problem it solves |
|----|-------|----------|
| Strategy | `PaymentMethod`, `DiscountPolicy` | Different payment and discount rules without `if` chains |
| State | `OrderState` and its states | What an order allows depends on its status |
| Template Method | `MenuItem.getPrice()`, `AbstractPaymentMethod.pay()` | Same steps, one step different per subclass |
| Factory | `MenuItemFactory` | Choosing the subclass and giving unique ids |
| Composite | `BestDiscount` | Several discounts offered at once, used as one |
| Null Object | `NoDiscount` | An order without a discount |
| Observer | `OrderEventPublisher`, `OrderEventListener`, `SalesReport` | Reacting to payments without changing the service |
| Repository | `OrderRepository`, `PaymentRepository` | Keeping orders and receipts without tying the service to storage |
| Dependency Injection | `OrderService` constructor | Replaceable collaborators, especially in tests |

### 2.1 Strategy: payment methods and discount policies

**Problem.** The brief asks for at least two payment methods with different
rules. Cash needs enough money and gives change, a card must not be expired
and must have enough limit, a meal voucher must have enough balance and
cannot pay for alcohol. Written in one method, this becomes a long
`switch` on the payment type that has to change for every new method. The
discounts have the same problem: no discount, a percentage, a weekday
discount on one category.

**Solution.** Each payment rule set is a class that implements
`PaymentMethod.pay(order, date)`, and each discount rule is a class that
implements `DiscountPolicy.discountFor(order)`. `OrderService.payOrder`
receives the payment method as a parameter, and `Order.getTotal()` asks its
policy for the discount. Neither knows which class it is talking to.

**Why it fits.** The rules really are interchangeable: the caller picks one
for each payment or order, and the code that uses them does the same thing
whatever the rule is. A new method (for example a mobile wallet) or a new
discount is a new class and needs no change in `OrderService` or `Order`.
Each rule can also be tested on its own, and the tests can pass a lambda
such as `order -> new BigDecimal("10.005")` as a discount policy to check
how the order handles an unusual value.

### 2.2 State: the life cycle of an order

**Problem.** An open order can be changed, paid or cancelled; a paid or
cancelled order can do none of these. Checking `if (status == ...)` at the
start of every method of `Order` repeats the same condition in six places,
and a forgotten check would let a paid order be changed.

**Solution.** `Order` keeps an `OrderState` object and hands every operation
to it. `OpenOrderState` allows the operation and calls back a
package-private `do...` method of the order; when an order is paid or
cancelled it switches the order to `PaidOrderState` or
`CancelledOrderState`. Both final states extend `ClosedOrderState`, which
throws `InvalidOrderStateException` for every operation.

**Why it fits.** The behaviour of an order changes with its status, which is
the situation the State pattern is for. The rules for a status live in one
class, the transitions are in one place, and `Order` has no status checks.
The state objects keep no data of their own, so each state has a single
shared instance, and they are package-private so that only the `order`
package can move an order from one state to another. `OrderStateTest`
checks that a paid or a cancelled order refuses every change.

### 2.3 Template Method: item prices and the payment steps

**Problem.** Every menu item has a price made of the same parts: the base
price, an extra charge that depends on the kind of item (20% alcohol tax on
an alcoholic drink, 15.00 for ice cream on a dessert, nothing for food), and
the rounding. Every payment method also starts with the same checks: the
order and the date are given, the order is not empty and its total is above
zero. Repeating these steps in every subclass would let them drift apart.

**Solution.** `MenuItem.getPrice()` is a `final` method that rounds the base
price plus `extraCharge()`, and `extraCharge()` is the abstract step of each
subclass. In the same way `AbstractPaymentMethod.pay(order, date)` is
`final`, does the shared checks and then calls the abstract
`charge(order, amount, date)` step:

```java
public final Payment pay(Order order, LocalDate date) {
    // order and date given, order not empty, total above zero ...
    return charge(order, total, date);
}
```

**Why it fits.** The order of the steps is fixed and only one step differs,
so the fixed part belongs in the base class. Because the template methods
are `final`, a subclass cannot skip the shared checks, and a new item type
or payment method only writes the step that is really different.

### 2.4 Factory: creating menu items

**Problem.** Every menu item needs a unique id, and the caller often only
knows the category ("a dessert called Baklava for 120.00"), not which class
to create or which id is free.

**Solution.** `MenuItemFactory.create(category, name, price)` chooses
`Food`, `Drink` or `Dessert` for the category and gives the item an id with
a category prefix (`F-1`, `D-1`, `S-1`, ...). The specific methods
`createFood`, `createDrink` and `createDessert` take the extra values of each
kind. This is a simple factory class rather than the GoF Factory Method,
because there is one way of creating items and no need for a hierarchy of
creators.

**Why it fits.** The knowledge of which subclass belongs to which category
and how ids are made is in one class, and the caller only depends on
`MenuItem` and `MenuCategory`. While writing the tests I found that a
failed creation (for example a blank name) used up an id; the factory now
takes the next id only after the item was created, which
`failedCreateDoesNotUseUpAnId` checks.

### 2.5 Composite: the best of several discounts

**Problem.** A restaurant may offer several discounts at the same time,
for example 10% on everything and 20% on desserts on Tuesdays, and the
customer should get the best one, not all of them added together. The order
can only hold one discount policy.

**Solution.** `BestDiscount` implements `DiscountPolicy` and holds a list
of other policies. Its `discountFor(order)` asks every part and returns the
largest discount. Because the parts are policies too, a `BestDiscount` can
contain another `BestDiscount`.

**Why it fits.** The order treats a group of policies exactly like a single
policy, which is what Composite is for, so `Order` did not need a list of
policies or a rule for choosing between them. `BestDiscountTest` checks
that the largest discount is chosen, that discounts are never added
together, and that a best discount can contain another one.

### 2.6 Null Object: no discount

**Problem.** Most orders have no discount. Leaving the policy `null` would
force every calculation of the total to check for `null`, and one forgotten
check would throw a `NullPointerException`.

**Solution.** `NoDiscount` is a policy that always gives a discount of zero,
and every new order starts with it. `Order.applyDiscount(null)` is refused
with `InvalidDiscountException`, so the policy is never `null`.

**Why it fits.** "No discount" is a normal case, not an error, so it is
modelled as a policy like the others. The total is always worked out the
same way. `NoDiscount` has no data, so it has a single shared instance.

### 2.7 Observer: order events and the sales report

**Problem.** The restaurant wants to know its revenue per day. Adding that
code to `OrderService.payOrder` would mix reporting into the ordering logic,
and every new reaction to a payment (a kitchen screen, a loyalty program)
would change the service again.

**Solution.** After a successful payment or cancellation the service
publishes an `OrderEvent` to an `OrderEventPublisher`. Any
`OrderEventListener` can subscribe to the publisher. `SalesReport` is such a
listener: it adds the amount of each paid order to the revenue of its
payment date. The publisher notifies a copy of the listener list, so a
listener can unsubscribe while it is being notified.

**Why it fits.** The service only knows the publisher and the listener
interface, not the report, so the report was added later without changing
the payment code. A failed payment publishes nothing, and the tests check
both that and that a listener already sees the order as paid. In the tests
a listener is just a lambda such as `events::add`.

### 2.8 Repository: keeping orders and receipts

**Problem.** The service has to find orders by id and by customer and keep
the receipts of paid orders. If it kept its own maps, it would mix storage
with the use cases and could not be given a different kind of storage.

**Solution.** `OrderRepository` and `PaymentRepository` are interfaces with
the operations the service needs. `InMemoryOrderRepository` and
`InMemoryPaymentRepository` keep the data in maps. An unknown order id
throws `OrderNotFoundException`, and a missing receipt is returned as an
empty `Optional` instead of `null`.

**Why it fits.** The project needs no database, but the interfaces keep the
service independent of where data lives; a database version could be added
without touching the service. Each test creates fresh in-memory
repositories, so the tests do not share any data.

### 2.9 Dependency Injection: building the service

**Problem.** `OrderService` needs a menu, two repositories, an id generator
and an event publisher. If it created them itself with `new`, a test could
not control the ids, look into the stored orders or listen to the events.

**Solution.** Every collaborator is passed to the constructor and stored in
a `final` field; missing collaborators are rejected at once with a
`NullPointerException` from `Objects.requireNonNull`. Two shorter
constructors fill in in-memory defaults for the payment repository and the
publisher.

**Why it fits.** The tests build the service with a
`SequentialOrderIdGenerator` (so the ids are known), their own repository
and a publisher with a test listener, and check the results through them.
It is also what makes the Dependency Inversion principle work in practice
(section 4).

### 2.10 Smaller design decisions

- **Immutable value objects.** `OrderLine`, `Payment` and `OrderEvent` have
  only `final` fields and no setters; `OrderLine.withQuantity` returns a new
  line. A receipt or an event that has been handed out cannot be changed by
  anyone, and a listener cannot change the event the next listener gets.
- **Money in one place.** Every amount is a `BigDecimal` rounded by `Money`
  to 2 decimals, half up. `double` was not used, because it cannot store
  amounts such as 0.10 exactly.
- **Read-only views.** Methods that return lists (`getLines()`,
  `getItems()`, `findAll()`) return read-only lists, so callers cannot change
  an order or the menu without going through its methods and rules.

## 3. Exceptions

### 3.1 The hierarchy

Every broken rule of the domain is reported with an exception of the
project. `RestaurantException` is the base of all of them. The six ways a
payment can fail have their own base, `PaymentException`, which extends
`RestaurantException`. The other fourteen exceptions extend
`RestaurantException` directly.

![Figure 8. The exception hierarchy](images/exceptions.png)

| Group | Exceptions |
|----|-------------|
| Menu | `MenuItemNotFoundException`, `DuplicateMenuItemException`, `InvalidMenuItemException`, `ItemUnavailableException` |
| Customer | `InvalidCustomerException`, `AgeRestrictionException` |
| Order | `InvalidOrderException`, `InvalidQuantityException`, `OrderNotFoundException`, `ItemNotInOrderException`, `InvalidOrderStateException`, `EmptyOrderException` |
| Discount | `InvalidDiscountException` |
| Report | `InvalidReportException` |
| Payment (extend `PaymentException`) | `InvalidPaymentException`, `InsufficientPaymentException`, `CardExpiredException`, `CardLimitExceededException`, `VoucherExpiredException`, `PaymentNotAllowedException` |

Both base classes are **abstract** and their constructors are `protected`.
A caller can catch `RestaurantException` to handle every domain error at
once, or `PaymentException` to handle every failed payment, but the code
can never throw the vague base type: it always throws a specific exception,
so the type alone already says which rule was broken. `ExceptionHierarchyTest`
checks that the bases are abstract and unchecked and that every exception
extends the right base.

Only payments got a group of their own, because they are the one place
where a caller treats many different failures the same way: whatever the
reason, the order stays open and the customer can pay with another method.
I thought about more groups (a `MenuException`, an `OrderException`), but no
code handles those groups differently, so they would only add classes.

### 3.2 Checked or unchecked

All exceptions are **unchecked**: `RestaurantException` extends
`RuntimeException`. The reasons:

- **The caller can avoid them.** Each exception reports input that breaks a
  rule (an unknown id, a quantity of zero, an expired card on the payment
  date). The classes offer the checks a caller can make first, such as
  `Menu.isAvailable`, `Order.isEmpty`, `CreditCard.hasAvailableLimitFor` and
  `MealVoucher.hasBalanceFor`, so these are errors of the caller, which is
  what unchecked exceptions are meant for, like Java's own
  `IllegalArgumentException` and `IllegalStateException`.
- **Checked exceptions would spread through every layer.** An exception from
  a state class or a payment method passes through `Order` and
  `OrderService`. If it were checked, every one of these methods and the
  interfaces `OrderState`, `PaymentMethod` and `DiscountPolicy` would have
  to declare it, and every new strategy would be tied to that list.
- **They would not work with lambdas.** `DiscountPolicy` and
  `OrderEventListener` have one method, and the tests use lambdas for them
  (`events::add`). The standard functional style of Java does not allow
  checked exceptions in lambdas without extra wrapping.
- **Nothing is lost.** The exceptions are still documented with `@throws`
  in the Javadoc of every public method, the tests check each one, and a
  caller that wants to recover can still catch the specific type or a base
  class.

The strongest case for a checked exception was a failed payment, because a
declined card is a normal event in a restaurant and the caller should react
to it. I kept it unchecked for the reasons above, and made recovery easy
instead: a failed payment changes nothing, so the order stays open and can
simply be paid again with another method
(`orderCanBePaidWithAnotherMethodAfterAFailedPayment`).

### 3.3 Rules the exceptions follow

- **A clear message that names the value.** For example
  `Tendered cash 50.00 does not cover the total 64.00 of order O-1`, or
  `Order O-7 was not found`. Tests check the important messages, so a
  message cannot quietly become vague.
- **No `null` and no printing.** A method that cannot do its job throws; it
  never returns `null` or prints an error. When "nothing" is a normal
  answer, the method returns an empty `Optional` (the receipt of an order
  that is not paid yet) or an empty list (the orders of a new customer).
- **Fail before changing anything.** Each method checks its rules before it
  changes state, so a failed operation leaves the objects as they were. The
  tests check this explicitly, for example
  `cardOverLimitKeepsOrderOpenAndLimitUnchanged` and
  `rejectedOperationDoesNotChangeOrderLines`.
- **Programming errors use the standard exception.** A missing collaborator
  when the service or the publisher is wired together (no repository, a
  `null` listener or event), or a `null` amount given to the rounding
  helper `Money.round`, is a mistake in the code, not a broken rule of the
  restaurant. These cases throw `NullPointerException` through
  `Objects.requireNonNull`, with a message that names what is missing, as
  the Java library does. Every input that comes from the restaurant's
  domain, including a `null` customer, item, date or payment method, is
  reported with one of the project's exceptions.

### 3.4 Where each exception is thrown and which test throws it

The table lists every concrete exception: the rule it reports, the classes
that throw it and one test that throws it. The last column counts the
`assertThrows` checks in the test classes that expect exactly this
exception (a parameterized test is counted once).

| Exception | Thrown when | Thrown in | Example test | Checks |
|-------|-------|------|--------|---|
| `MenuItemNotFoundException` | no menu item has the given id | `Menu` (find, remove, mark available or unavailable); reached through `OrderService.addItem` | `MenuTest.findByUnknownIdThrowsMenuItemNotFoundException` | 12 |
| `DuplicateMenuItemException` | an item with the same id is already on the menu | `Menu.addItem` | `MenuTest.addingDuplicateIdThrowsDuplicateMenuItemException` | 3 |
| `InvalidMenuItemException` | item data is wrong: blank id or name, price not above zero, zero preparation time or volume, missing item or category | `MenuItem`, `Food`, `Drink`, `Menu`, `MenuItemFactory`, `OrderLine` | `FoodTest.zeroPreparationTimeThrowsInvalidMenuItemException` | 24 |
| `ItemUnavailableException` | the item is on the menu but marked as unavailable | `OrderService.addItem` | `OrderServiceAvailabilityTest.addingUnavailableItemThrowsItemUnavailableException` | 4 |
| `InvalidCustomerException` | blank customer id or name, missing birth date, an age asked for a missing date or a date before the birth date, an order without a customer | `Customer`, `Order`, `InMemoryOrderRepository.findByCustomer` | `CustomerTest.blankIdThrowsInvalidCustomerException` | 15 |
| `AgeRestrictionException` | a customer under 18 on the order date orders an alcoholic drink | `Order.addItem` | `OrderTest.minorOrderingAlcoholicDrinkThrowsAgeRestrictionException` | 5 |
| `InvalidOrderException` | blank order id, missing order or order date, a cancellation date that is missing or before the order date, a missing order given to a discount policy, a negative event amount, a wrong prefix or start for the id generator | `Order`, `OrderService.cancelOrder`, `SequentialOrderIdGenerator`, `PolicyChecks`, `OrderEvent`, both repositories | `OrderServiceCancelTest.cancellationDateBeforeOrderDateThrowsInvalidOrderException` | 28 |
| `InvalidQuantityException` | a quantity that is not positive, or more than ordered when removing | `Order`, `OrderLine` | `OrderTest.addItemWithZeroQuantityThrowsInvalidQuantityException` | 13 |
| `OrderNotFoundException` | no order has the given id | `InMemoryOrderRepository.findById`; reached by every `OrderService` operation on an order | `OrderServiceTest.totalOfUnknownOrderThrowsOrderNotFoundException` | 9 |
| `ItemNotInOrderException` | removing an item that is not in the order | `Order.removeItem` | `OrderTest.removeItemNotInOrderThrowsItemNotInOrderException` | 4 |
| `InvalidOrderStateException` | changing, paying or cancelling an order that is already paid or cancelled; asking for the receipt of an unpaid order | `ClosedOrderState`, `OrderService.payOrder`, `OrderService.getPaymentFor` | `OrderStateTest.cancellingPaidOrderThrowsInvalidOrderStateException` | 31 |
| `EmptyOrderException` | paying an order without items | `OpenOrderState.markAsPaid`, `AbstractPaymentMethod.pay` | `OrderServicePaymentFailureTest.payingEmptyOrderThrowsEmptyOrderException` | 7 |
| `InvalidDiscountException` | a missing policy; a percentage that is missing, not above 0 or above 100; a missing day or category; a best discount without policies; a policy that gives no value or a negative one | `Order`, `Percentages`, `WeekdayCategoryDiscount`, `BestDiscount` | `PercentageDiscountTest.percentageAboveHundredThrowsInvalidDiscountException` | 18 |
| `InvalidReportException` | a missing date, or a period that starts after it ends | `SalesReport` | `SalesReportTest.revenueBetweenWithStartAfterEndThrowsInvalidReportException` | 4 |
| `InvalidPaymentException` | a missing order, date or payment method; a total of zero; wrong card, voucher or receipt data (for example a card number without 16 digits); a tendered amount that is not positive; a second receipt for the same order | `AbstractPaymentMethod`, `CashPayment`, `CreditCard`, `CreditCardPayment`, `MealVoucher`, `MealVoucherPayment`, `Payment`, `InMemoryPaymentRepository`, `OrderService.payOrder` | `CreditCardTest.numberWithFifteenDigitsThrowsInvalidPaymentException` | 53 |
| `InsufficientPaymentException` | the tendered cash or the voucher balance does not cover the total | `CashPayment`, `MealVoucher.redeem` | `CashPaymentTest.notEnoughCashThrowsInsufficientPaymentException` | 13 |
| `CardExpiredException` | the card is expired on the payment date | `CreditCardPayment` | `CreditCardPaymentTest.expiredCardThrowsCardExpiredException` | 6 |
| `CardLimitExceededException` | the available limit is lower than the total | `CreditCard.charge` | `CreditCardTest.chargeAboveAvailableLimitThrowsCardLimitExceededException` | 8 |
| `VoucherExpiredException` | the voucher is expired on the payment date | `MealVoucherPayment` | `MealVoucherPaymentTest.expiredVoucherThrowsVoucherExpiredException` | 4 |
| `PaymentNotAllowedException` | a meal voucher is used for an order with an alcoholic drink | `MealVoucherPayment` | `MealVoucherPaymentTest.orderWithAlcoholThrowsPaymentNotAllowedException` | 5 |

The assignment asks that every exception is thrown by at least one test.
Besides the tests above, `EveryExceptionIsThrownTest` makes this a rule the
build checks:

- a parameterized test has one scenario per exception; each scenario breaks
  one rule through the public classes and checks that exactly that
  exception (not a subclass or a base) is thrown with a message that is not
  blank;
- a second test reads the compiled classes of the `exception` package, finds
  every concrete subclass of `RestaurantException` and compares the list
  with the scenarios. If someone adds a new exception and forgets to throw
  it in a test, the build fails.

## 4. SOLID

| Principle | Where it shows |
|----|-------------|
| Single Responsibility | `Menu` and `MenuItemFactory`; `Order` and its states; payment methods and `OrderService`; repositories; `SalesReport`; `Money` |
| Open/Closed | `PaymentMethod`, `DiscountPolicy`, `MenuItem`, `OrderEventListener` |
| Liskov Substitution | the payment methods, the discount policies, the menu items and the order states |
| Interface Segregation | `DiscountPolicy`, `OrderEventListener`, `OrderIdGenerator`, `PaymentMethod`; two repositories instead of one |
| Dependency Inversion | `OrderService` and `Order` depend on interfaces that are passed in |

### 4.1 Single Responsibility Principle

Each class has one reason to change. `Menu` only stores and finds items,
while `MenuItemFactory` decides how items are created and how their ids
look. `Order` keeps its lines and works out its totals, while the state
classes decide what an order may do in its current status. A payment
method only checks its rules and takes the money; marking the order as
paid, storing it and publishing the event is the job of `OrderService`.
Storage is in the repositories, the revenue per day is in `SalesReport`,
and the rounding rule is in `Money`, so a change to any of these touches one
class.

### 4.2 Open/Closed Principle

The parts that are most likely to grow are open for extension through an
interface or an abstract class, and closed for modification. A new payment
method is a new subclass of `AbstractPaymentMethod`, a new discount is a new
`DiscountPolicy`, a new kind of menu item is a new subclass of `MenuItem`
with its own `extraCharge()`, and a new reaction to a payment is a new
`OrderEventListener`. None of these needs a change in `Order` or
`OrderService`. This happened during the project: `BestDiscount` was added
after `Order` could already take a discount policy, and `SalesReport` after
the service already published its events, and neither addition changed a
line of `Order` or `OrderService`.

### 4.3 Liskov Substitution Principle

Every subclass can be used wherever its base type is expected without
surprising the caller. All payment methods keep the same contract: they
return a receipt for the order total or throw a `PaymentException` subclass,
and they never change the order status. The service tests pay the same
kind of order with cash, a card and a voucher through the same
`payOrder` call. Every discount policy returns an amount that is not
negative, and a `BestDiscount` works anywhere a single policy does. The
menu items only add an `extraCharge()`; `getPrice()` is `final`, so no
subclass can change how a price is built. The final order states extend
`ClosedOrderState` and keep its rule that every change is refused.

### 4.4 Interface Segregation Principle

The interfaces are small and made for one client. `DiscountPolicy`,
`OrderEventListener` and `OrderIdGenerator` have one method each, and
`PaymentMethod` has two (`pay` and `getType`), so an implementation never
has to write methods it does not need, and a test can implement them with
a lambda. Orders and payments have two separate repository interfaces
instead of one large one, so code that needs receipts does not depend on
the order queries, and the reverse.

### 4.5 Dependency Inversion Principle

The high-level classes depend on abstractions, and the concrete classes are
chosen outside them. `OrderService` receives its `OrderRepository`,
`PaymentRepository` and `OrderIdGenerator` through the constructor and
gets the `PaymentMethod` as a parameter of `payOrder`; it never creates them
with `new`. `Order` depends on the `DiscountPolicy` and `OrderState`
interfaces, not on a particular discount or state. This is what lets the
tests give the service a known id generator and fresh in-memory
repositories, and what would let a database repository replace the
in-memory one without changing the service.

### 4.6 Where the principles were not taken further

Two places use concrete classes on purpose. `OrderService` receives the
concrete `Menu` and `OrderEventPublisher`: both are small classes without
outside resources, and there is no second version of either, so an
interface would add a class without making anything easier to change or
test. The second place is the link between `order` and `discount`: an order
keeps a `DiscountPolicy` and a policy reads the order. Both sides only use
public, stable methods (`discountFor`, `getSubtotal`, `getLines`,
`getOrderDate`), so the two packages can change on their own as long as
these stay the same.

## 5. Testing

### 5.1 How the tests are written

The tests use JUnit 5. The test classes are in the same packages as the
classes they test, so a test can reach package-private code when it needs
to. Most classes have one test class; the service has several, one per use
case (payment, payment failures, cancellation, events, ...). Each test builds fresh objects in a
`@BeforeEach` method or from the shared fixtures in `TestData`, so no test
depends on another one or on the order in which they run.

Each test checks one behaviour, and its name says which: the situation and
the result. A test that expects an exception is called
`<situation>Throws<Exception>`, for example
`cashOneCentShortThrowsInsufficientPaymentException`; a test that checks
what is left after a failure says that instead, for example
`cardOverLimitKeepsOrderOpenAndLimitUnchanged`. GitHub Actions runs
`mvn test` on every push, so a change that breaks a test is seen at once.

### 5.2 What was tested

| Package | Test classes | Tests |
|----|----|----|
| `service` | 9 | 108 |
| `payment` | 6 | 142 |
| `order` | 5 | 103 |
| `menu` | 7 | 89 |
| `discount` | 4 | 51 |
| `repository` | 2 | 27 |
| `exception` | 2 | 27 |
| `event` | 2 | 22 |
| `customer` | 1 | 18 |
| `report` | 1 | 12 |
| `common` | 1 | 9 |
| **Total** | **40** | **608** |

- **Every public method, when it works and when it fails.** The file
  `docs/test-matrix.md` lists the 90 public methods and constructors that
  are not plain getters, each with one test where it works and one where it
  fails. For 9 of them there is no way to fail (for example `getMenu()` or
  `nextId()` have no input that could be wrong), and the matrix gives the
  reason for each.
- **Every exception.** Each of the 20 exceptions is thrown by tests of the
  class that throws it and by `EveryExceptionIsThrownTest` (section 3.4).
- **Boundaries.** The rules are tested on both sides of their limit: a
  customer is an adult on the 18th birthday but not the day before; a card
  is valid on the last day of its expiry month and expired on the next
  day; cash that matches the total exactly gives no change, and one cent
  less is refused; a limit or a balance equal to the total is enough; a
  100% discount leaves nothing to pay.
- **Nothing changes after a failure.** After a failed payment the order is
  still open, the card limit and the voucher balance are the same and no
  receipt is stored; a refused change leaves the order lines as they were;
  a failed payment publishes no event.
- **The patterns.** Each order state refuses or allows each operation; the
  best discount picks the largest discount and never adds them up; events
  reach every listener in the order they subscribed, and a listener sees
  the order already paid.
- **Dates.** Every test passes fixed dates such as `LocalDate.of(2026, 12, 1)`,
  so the results are the same on any day the tests are run.

### 5.3 Coverage

JaCoCo measures the coverage during `mvn test` and writes an HTML report to
`target/site/jacoco/index.html`; the GitHub Actions run keeps the same
report as a download.

| Counter | Covered |
|----|----|
| Lines | 100% (673 of 673) |
| Methods | 100% (245 of 245) |
| Instructions | 100% (2814 of 2814) |
| Branches | 99.6% (283 of 284) |

Coverage was used to find code that no test reached, not as a goal on its
own; a line counts as covered even when no assertion checks its result.
That is why every test also checks a result or an exception.

### 5.4 What the tests found

Writing the edge-case tests found four real problems, and writing the
Javadoc found a fifth. Each was fixed in the same commit as its test:

1. **A discount policy could make the total wrong.** `Order` trusted the
   amount its policy returned. A policy that returned a negative discount
   would have raised the total, and one that returned nothing would have
   caused a `NullPointerException`. Now `Order` refuses both with
   `InvalidDiscountException`
   (`policyGivingNegativeDiscountThrowsInvalidDiscountException`).
2. **An order with a total of zero reached the payment step.** After a 100%
   discount an order costs 0.00. The payment was refused only by accident,
   deep inside each method, with a message such as "Charged amount must be
   greater than zero" that did not say what was really wrong. Now
   `AbstractPaymentMethod` refuses it before any method runs, with the
   message "Order O-1 has a total of 0.00, so there is nothing to pay"
   (`fullyDiscountedOrderThrowsInvalidPaymentException`).
3. **A failed creation used up an id.** `MenuItemFactory` counted the id
   before it knew the item was valid, so ids had gaps. Now the id is taken
   only after the item is created (`failedCreateDoesNotUseUpAnId`).
4. **A test that did not test anything.** The coverage report showed that
   `MenuItem.equals` was never called with `null`, although a test claimed
   to check it. The test used `assertNotEquals(null, item)`, and JUnit calls
   `equals` on the *first* argument, so it only compared `null` with the
   item. The test now calls `item.equals(null)` directly. Without the
   coverage report this mistake would have stayed hidden.
5. **The fix of problem 1 did not reach `BestDiscount`.** While documenting
   the discount package, I noticed that `BestDiscount` rounded the discount
   of each of its parts before `Order` could check it. A part that returned
   nothing caused a `NullPointerException`, and a negative part was quietly
   ignored. Now `BestDiscount` checks every part with the same rule and
   message as `Order`
   (`partGivingNoDiscountValueThrowsInvalidDiscountException`).

### 5.5 What could not be tested, and why

- **One branch in `SalesReport.onOrderEvent`.** The method adds paid orders
  to the revenue and counts cancelled orders with `if (type == ORDER_PAID)
  ... else if (type == ORDER_CANCELLED)`. The case where neither is true
  cannot happen, because `OrderEventType` has only these two values, so no
  test can reach it. I kept the explicit second check anyway: if a new event
  type is added later, it will be ignored instead of being counted as a
  cancellation by mistake. This is the one branch of the 284 that is not
  covered.
- **Real storage, the real clock and a user interface.** The assignment
  asks for no running program, so there is no database, no screen and no
  reading of the clock. The repositories are tested in memory; a database
  version would need its own integration tests.
- **Concurrent use.** The classes are not made for several threads at the
  same time, and there are no tests for that. Without a running program,
  only the tests use the classes, one at a time.
- **Package-private and protected steps on their own.** The order states and
  the `extraCharge()` and `charge(...)` steps are not called directly by the
  tests. They are not part of the public API, so they are tested through
  `Order` and `pay(order, date)`, which is how the rest of the code uses
  them. Coverage shows that every line of them runs.
- **Plain getters and exception constructors.** The assignment leaves out
  basic getters. They and the exception constructors run in many other
  tests, but none of them has a test of its own.

### 5.6 What was designed or changed to make the code testable

Most of these choices were part of the design from the first commits,
because the rules of the assignment (dates as parameters, every method
tested when it works and when it fails) cannot be met without them. The
tests then led to the changes described in section 5.4.

- **Dates are parameters.** `createOrder`, `payOrder` and `cancelOrder` take
  the date, a customer's age is asked for a given date, cards and vouchers
  are checked against the payment date, and the weekday discount uses the
  order date. A test can therefore check a birthday or an expiry day
  exactly, on any day it runs.
- **Ids come from an interface.** `OrderService` gets its ids from an
  `OrderIdGenerator`. With `SequentialOrderIdGenerator` the tests know that
  the first order is `O-1`, which keeps the assertions simple.
- **Collaborators are passed in.** Because `OrderService` receives its
  repositories, id generator and publisher, a test can look into the stored
  orders and receipts and listen to the events.
- **In-memory repositories.** A new repository is empty, so every test
  starts from a clean state.
- **Events instead of direct calls.** The service publishes events, so a
  test only needs a lambda listener (`events::add`) to check that an event
  was sent and what it contained.
- **Small, one-method interfaces.** `DiscountPolicy` can be written as a
  lambda, which let the tests give `Order` unusual values (a negative
  discount, a value with three decimals) and led to fix 1 in section 5.4.
- **A payment does not change the order.** A payment method only returns a
  receipt, and the service marks the order as paid. The payment methods can
  therefore be tested without the service, and the service tests only check
  the order status and the events.
- **Query methods for the state after a failure.** Methods such as
  `CreditCard.getAvailableLimit()`, `MealVoucher.getBalance()` and
  `Order.getStatus()` let a test prove that a failed operation changed
  nothing.

## Appendix: running the tests

The project needs Java 17 and Maven. From the project folder:

```
mvn test
```

runs all 608 tests. The coverage report is then in
`target/site/jacoco/index.html`, and the result of every test class is in
`target/surefire-reports`. The diagrams are in `docs/class-diagram.md`
(Mermaid) and `docs/images` (PNG), and the test matrix is in
`docs/test-matrix.md`.
