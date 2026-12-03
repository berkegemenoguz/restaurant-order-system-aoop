# Restaurant Ordering – Advanced OOP Final Project

A small restaurant ordering domain written in **Java 17** with **JUnit 5**.
There is no `main` method, no UI and no console output: the unit tests are the only way the code runs.

## Run the tests

```bash
mvn test
```

## Domain

| Entity | Description |
|---|---|
| `MenuItem` (abstract) → `Food`, `Drink`, `Dessert` | Items on the menu, each type with its own price rule |
| `MenuItemFactory` | Creates the right `MenuItem` subtype and gives it a unique id |
| `Menu` | The restaurant menu (get the menu, find / add / remove an item) |
| `Customer` | The customer who places an order; age is calculated on a given date |
| `Order` / `OrderLine` | An order and its lines (item + quantity) |
| `PaymentMethod` → `AbstractPaymentMethod` → `CashPayment`, `CreditCardPayment`, `MealVoucherPayment` | Ways to pay an order, each with its own rules |
| `CreditCard` | Card with holder, 16-digit number (only exposed masked), expiry month, credit limit and available limit |
| `MealVoucher` | Prepaid meal voucher with a code, a balance and an expiry date |
| `DiscountPolicy` → `NoDiscount`, `PercentageDiscount`, `WeekdayCategoryDiscount` | Discount rules that can be applied to an open order |
| `Payment` | Immutable receipt of a payment (order, type, amount, date, change, optional reference) |
| `Money` | Single place for the 2-decimal, half-up rounding rule |
| `OrderService` | Entry point for the operations; coordinates the menu, the repository and the domain objects |
| `OrderRepository` → `InMemoryOrderRepository` | Stores and finds orders |
| `OrderIdGenerator` → `SequentialOrderIdGenerator` | Gives the id of each new order (`O-1`, `O-2`, ...) |

**Operations:** get the menu, create an order, add / remove an item, get the order total, pay an order, cancel an order.

| Operation | `OrderService` method |
|---|---|
| Get the menu | `getMenu()` |
| Create an order | `createOrder(customer, orderDate)` |
| Add an item | `addItem(orderId, itemId, quantity)` |
| Remove an item | `removeItem(orderId, itemId)` / `removeItem(orderId, itemId, quantity)` |
| Get the total | `getOrderTotal(orderId)` |
| Pay an order | *(next)* |
| Cancel an order | *(next)* |

**Menu item rules:**
- *Food*: price is the base price; has a preparation time and a vegetarian flag.
- *Drink*: alcoholic drinks add a 20% special consumption tax.
- *Dessert*: serving with ice cream adds a fixed 15.00.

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
- Applying a new policy replaces the old one; discounts are not combined.
- The discount is never more than the subtotal, so the total cannot be negative.
- Discounts are rounded to 2 decimals, half up.

**Order life cycle:**

```
OPEN --markAsPaid()--> PAID        (not allowed when the order is empty)
OPEN --cancel()------> CANCELLED
```

PAID and CANCELLED are final: adding or removing items, applying a discount, paying or cancelling again
throws `InvalidOrderStateException`.

**Payment rules:**
- *All methods*: the order must be given and not empty, and the payment date is a parameter.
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

Dates are always passed as parameters – the system clock is never read.

## Service layer and dependency inversion

`OrderService` does not contain business rules; it finds the objects and lets them do the work
(the order checks its state, the customer's age, the quantities). Its collaborators are passed to the
constructor:

```java
OrderService service = new OrderService(
        menu,                              // the menu that orders are taken from
        new InMemoryOrderRepository(),     // OrderRepository: where orders are stored
        new SequentialOrderIdGenerator()); // OrderIdGenerator: ids of new orders
```

- The service depends on the `OrderRepository` and `OrderIdGenerator` **interfaces**, not on a storage
  or id scheme. A database repository or a UUID generator could be passed in without changing the service
  (Dependency Inversion and Open/Closed principles).
- Tests build the service with a fresh in-memory repository and a sequential id generator, so every test
  starts from a known state and the ids are predictable.
- A missing dependency is a wiring error of the program, so the constructor fails fast with a
  `NullPointerException` and a clear message instead of a domain exception.
- An unknown order id throws `OrderNotFoundException`; an unknown menu item id throws `MenuItemNotFoundException`.
  A failed operation does not change the order.

## Design patterns

| Pattern | Where | Why |
|---|---|---|
| Template Method | `MenuItem.getPrice()`, `AbstractPaymentMethod.pay()` | Fixed algorithm in the base class; each subclass supplies only its own step (extra charge, charge rule) |
| Strategy | `PaymentMethod` | Each payment method has its own rules; callers depend only on the interface |
| Strategy | `DiscountPolicy` | Each discount has its own rule; `Order` depends only on the interface, so a new discount needs no change in `Order` |
| Null Object | `NoDiscount` | Default policy of a new order, so the total never needs a `null` check |
| State | `OrderState` → `OpenOrderState`, `PaidOrderState`, `CancelledOrderState` | `Order` delegates to its current state, so allowed operations depend on the status without `if/switch` checks |
| Factory | `MenuItemFactory` | Creates the right `MenuItem` subtype from a category and assigns ids, so clients depend only on `MenuItem` |
| Observer (planned) | `OrderEventListener` | Notify interested parties when an order is paid / cancelled |
| Repository | `OrderRepository` → `InMemoryOrderRepository` | Hides storage behind an interface (DIP, testability) |

## Exception hierarchy

All exceptions are **unchecked** and extend `RestaurantException`.

```
RestaurantException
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
├── InvalidOrderStateException
├── EmptyOrderException
└── PaymentException
    ├── InvalidPaymentException
    ├── InsufficientPaymentException
    ├── CardExpiredException
    ├── CardLimitExceededException
    ├── VoucherExpiredException
    └── PaymentNotAllowedException
```
