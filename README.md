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
| `Payment`, `PaymentMethod` → `CashPayment`, `CreditCardPayment` | Payments with different rules |

**Operations:** get the menu, create an order, add / remove an item, get the order total, pay an order, cancel an order.

**Menu item rules:**
- *Food*: price is the base price; has a preparation time and a vegetarian flag.
- *Drink*: alcoholic drinks add a 20% special consumption tax.
- *Dessert*: serving with ice cream adds a fixed 15.00.

**Order rules:**
- Adding an item that is already in the order increases its quantity.
- Alcoholic drinks can only be ordered by customers who are 18 or older on the order date.
- Removing more than the ordered quantity, or an item that is not in the order, fails.

**Order life cycle:**

```
OPEN --markAsPaid()--> PAID        (not allowed when the order is empty)
OPEN --cancel()------> CANCELLED
```

PAID and CANCELLED are final: adding, removing, paying or cancelling again throws `InvalidOrderStateException`.

**Payment rules:**
- *Cash*: the given amount must cover the total; change is returned.
- *Credit card*: the card must not be expired on the payment date and the total must be within the card limit.

Dates are always passed as parameters – the system clock is never read.

## Design patterns (planned)

| Pattern | Where | Why |
|---|---|---|
| Template Method | `MenuItem.getPrice()` | Fixed price formula; each item type supplies only its own extra charge |
| Strategy | `PaymentMethod` | Each payment method has its own validation rules |
| State | `OrderState` → `OpenOrderState`, `PaidOrderState`, `CancelledOrderState` | `Order` delegates to its current state, so allowed operations depend on the status without `if/switch` checks |
| Factory | `MenuItemFactory` | Creates the right `MenuItem` subtype from a category and assigns ids, so clients depend only on `MenuItem` |
| Observer | `OrderEventListener` | Notify interested parties when an order is paid / cancelled |
| Repository | `OrderRepository` | Hides storage behind an interface (DIP, testability) |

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
├── OrderNotFoundException
├── ItemNotInOrderException
├── InvalidOrderStateException
├── EmptyOrderException
└── PaymentException
    ├── InsufficientPaymentException
    ├── CardExpiredException
    └── CardLimitExceededException
```
