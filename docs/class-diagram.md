# Class diagram

The diagrams below are written in [Mermaid](https://mermaid.js.org/), so GitHub
draws them directly from this file and they change together with the code.
Each section shows one part of the model with its fields and public methods.

Notation:

- `+` public, `-` private, `#` protected, `~` package-private;
- a member ending in `*` is abstract, a member ending in `$` is static;
- `<|--` inheritance, `<|..` implements an interface, `*--` composition
  (the parts live only inside the whole), `o--` aggregation (the whole keeps
  the parts), `-->` association, `..>` uses or creates.

The same diagrams are also drawn as images in [docs/images](images/), for the
report and for viewers that do not draw Mermaid. In the images a parameter is
shown by its type only, abstract members are in italics and static members are
underlined.

| Image | Shows |
|---|---|
| [overview.png](images/overview.png) | packages, classes and their relations |
| [menu.png](images/menu.png) | menu items and the factory |
| [order.png](images/order.png) | the order, its states and the customer |
| [discount.png](images/discount.png) | discount policies |
| [payment.png](images/payment.png) | payment methods and receipts |
| [service.png](images/service.png) | the service and the repositories |
| [events.png](images/events.png) | order events and the sales report |
| [exceptions.png](images/exceptions.png) | the exception hierarchy |

## Overview

How the parts work together, without fields and methods. Each part is shown
in detail in its own section below.

```mermaid
classDiagram
    direction LR

    OrderService --> Menu
    OrderService --> OrderRepository
    OrderService --> PaymentRepository
    OrderService --> OrderIdGenerator
    OrderService --> OrderEventPublisher
    OrderService ..> PaymentMethod
    Menu o-- MenuItem
    MenuItem <|-- Food
    MenuItem <|-- Drink
    MenuItem <|-- Dessert
    MenuItemFactory ..> MenuItem
    OrderRepository ..> Order
    Order --> Customer
    Order *-- OrderLine
    OrderLine --> MenuItem
    Order --> OrderState
    Order --> DiscountPolicy
    DiscountPolicy <|.. NoDiscount
    DiscountPolicy <|.. PercentageDiscount
    DiscountPolicy <|.. WeekdayCategoryDiscount
    DiscountPolicy <|.. BestDiscount
    PaymentMethod <|.. AbstractPaymentMethod
    AbstractPaymentMethod <|-- CashPayment
    AbstractPaymentMethod <|-- CreditCardPayment
    AbstractPaymentMethod <|-- MealVoucherPayment
    PaymentMethod ..> Payment
    PaymentRepository ..> Payment
    OrderEventPublisher o-- OrderEventListener
    OrderEventListener <|.. SalesReport
```

| Pattern | Where |
|---|---|
| Template Method | `MenuItem.getPrice()`, `AbstractPaymentMethod.pay()` |
| Factory | `MenuItemFactory` |
| State | `OrderState` and its three states |
| Strategy | `DiscountPolicy`, `PaymentMethod` |
| Null Object | `NoDiscount` |
| Composite | `BestDiscount` |
| Repository | `OrderRepository`, `PaymentRepository` |
| Observer | `OrderEventPublisher`, `OrderEventListener`, `SalesReport` |
| Dependency Injection | `OrderService` constructor |

## Menu

`MenuItem` is the abstract base of everything that can be ordered. Its
`getPrice()` is a **Template Method**: it adds the `extraCharge()` of the
subclass to the base price. `MenuItemFactory` is a **Factory** that picks the
subclass for a category and gives each new item an id with a category prefix.

```mermaid
classDiagram
    direction TB

    class MenuCategory {
        <<enumeration>>
        FOOD
        DRINK
        DESSERT
    }

    class MenuItem {
        <<abstract>>
        -String id
        -String name
        -BigDecimal basePrice
        #MenuItem(String id, String name, BigDecimal basePrice)
        +getPrice() BigDecimal
        #extraCharge() BigDecimal*
        +getCategory() MenuCategory*
        +isAgeRestricted() boolean
        +getId() String
        +getName() String
        +getBasePrice() BigDecimal
        +equals(Object o) boolean
        +hashCode() int
        +toString() String
    }

    class Food {
        -int preparationMinutes
        -boolean vegetarian
        +Food(String id, String name, BigDecimal basePrice, int preparationMinutes, boolean vegetarian)
        #extraCharge() BigDecimal
        +getCategory() MenuCategory
        +getPreparationMinutes() int
        +isVegetarian() boolean
    }

    class Drink {
        +BigDecimal ALCOHOL_TAX_RATE$
        -int volumeMl
        -boolean alcoholic
        +Drink(String id, String name, BigDecimal basePrice, int volumeMl, boolean alcoholic)
        #extraCharge() BigDecimal
        +getCategory() MenuCategory
        +isAgeRestricted() boolean
        +getVolumeMl() int
        +isAlcoholic() boolean
    }

    class Dessert {
        +BigDecimal ICE_CREAM_PRICE$
        -boolean withIceCream
        +Dessert(String id, String name, BigDecimal basePrice, boolean withIceCream)
        #extraCharge() BigDecimal
        +getCategory() MenuCategory
        +isWithIceCream() boolean
    }

    class Menu {
        -Map items
        -Set~String~ unavailableIds
        +addItem(MenuItem item) void
        +removeItem(String id) MenuItem
        +findById(String id) MenuItem
        +contains(String id) boolean
        +markUnavailable(String id) void
        +markAvailable(String id) void
        +isAvailable(String id) boolean
        +getItems() List~MenuItem~
        +getAvailableItems() List~MenuItem~
        +getItemsByCategory(MenuCategory category) List~MenuItem~
    }

    class MenuItemFactory {
        +int DEFAULT_PREPARATION_MINUTES$
        +int DEFAULT_DRINK_VOLUME_ML$
        -Map counters
        +create(MenuCategory category, String name, BigDecimal price) MenuItem
        +createFood(String name, BigDecimal price, int preparationMinutes, boolean vegetarian) Food
        +createDrink(String name, BigDecimal price, int volumeMl, boolean alcoholic) Drink
        +createDessert(String name, BigDecimal price, boolean withIceCream) Dessert
    }

    MenuItem <|-- Food
    MenuItem <|-- Drink
    MenuItem <|-- Dessert
    MenuItem ..> MenuCategory : has a
    Menu "1" o-- "0..*" MenuItem : items
    MenuItemFactory ..> Food : creates
    MenuItemFactory ..> Drink : creates
    MenuItemFactory ..> Dessert : creates
    MenuItemFactory ..> MenuCategory : chooses by

    note for MenuItem "Template Method:\ngetPrice() = basePrice + extraCharge(),\nrounded to 2 decimals"
    note for MenuItemFactory "Factory: ids F-1, D-1, S-1, ...\nan id is used only when the item is created"
```

The menu throws `InvalidMenuItemException` for invalid item data or a missing
category, `DuplicateMenuItemException` when an id is added twice and
`MenuItemNotFoundException` for an unknown id.

## Customer, order and order state

An `Order` belongs to one `Customer` and holds one `OrderLine` per menu item.
Everything an order can do depends on its status, so `Order` hands each
operation to its current `OrderState` (**State** pattern). The open state
allows every change; the paid and cancelled states share `ClosedOrderState`,
which rejects every change with `InvalidOrderStateException`. The state
objects are package-private singletons, so only `Order` can switch them.
The total is the subtotal minus the discount of the order's `DiscountPolicy`
(see the next section). `OrderIdGenerator` lets the service get new ids
without knowing how they are made.

```mermaid
classDiagram
    direction TB

    class Customer {
        +int LEGAL_AGE$
        -String id
        -String name
        -LocalDate birthDate
        +Customer(String id, String name, LocalDate birthDate)
        +getAgeOn(LocalDate date) int
        +isAdultOn(LocalDate date) boolean
        +getId() String
        +getName() String
        +getBirthDate() LocalDate
        +equals(Object o) boolean
        +hashCode() int
    }

    class Order {
        -String id
        -LocalDate orderDate
        -Map lines
        -OrderState state
        -DiscountPolicy discountPolicy
        +Order(String id, Customer customer, LocalDate orderDate)
        +addItem(MenuItem item, int quantity) void
        +removeItem(String itemId) void
        +removeItem(String itemId, int quantity) void
        +applyDiscount(DiscountPolicy policy) void
        +markAsPaid() void
        +cancel() void
        +getStatus() OrderStatus
        +getSubtotal() BigDecimal
        +getDiscount() BigDecimal
        +getTotal() BigDecimal
        +getQuantityOf(String itemId) int
        +hasAgeRestrictedItems() boolean
        +getLines() List~OrderLine~
        +isEmpty() boolean
        ~doAddItem(MenuItem item, int quantity) void
        ~doRemoveLine(String itemId) void
        ~doRemoveItem(String itemId, int quantity) void
        ~doApplyDiscount(DiscountPolicy policy) void
        ~changeState(OrderState newState) void
    }

    class OrderLine {
        <<immutable>>
        -int quantity
        +OrderLine(MenuItem item, int quantity)
        +getLineTotal() BigDecimal
        +withQuantity(int newQuantity) OrderLine
        +getItem() MenuItem
        +getQuantity() int
    }

    class OrderState {
        <<interface>>
        +addItem(Order order, MenuItem item, int quantity) void
        +removeItem(Order order, String itemId, int quantity) void
        +removeLine(Order order, String itemId) void
        +applyDiscount(Order order, DiscountPolicy policy) void
        +markAsPaid(Order order) void
        +cancel(Order order) void
        +getStatus() OrderStatus
    }

    class OpenOrderState {
        ~OpenOrderState INSTANCE$
        +markAsPaid(Order order) void
        +cancel(Order order) void
        +getStatus() OrderStatus
    }

    class ClosedOrderState {
        <<abstract>>
        -rejected(Order order, String action) InvalidOrderStateException
    }

    class PaidOrderState {
        ~PaidOrderState INSTANCE$
        +getStatus() OrderStatus
    }

    class CancelledOrderState {
        ~CancelledOrderState INSTANCE$
        +getStatus() OrderStatus
    }

    class OrderStatus {
        <<enumeration>>
        OPEN
        PAID
        CANCELLED
    }

    class OrderIdGenerator {
        <<interface>>
        +nextId() String
    }

    class SequentialOrderIdGenerator {
        +String DEFAULT_PREFIX$
        -String prefix
        -long next
        +SequentialOrderIdGenerator()
        +SequentialOrderIdGenerator(String prefix, long start)
        +nextId() String
    }

    class Money {
        <<utility>>
        +int SCALE$
        +RoundingMode ROUNDING$
        +BigDecimal ZERO$
        +round(BigDecimal amount) BigDecimal$
        +isPositive(BigDecimal amount) boolean$
    }

    Order "0..*" --> "1" Customer : customer
    Order "1" *-- "0..*" OrderLine : lines
    OrderLine "0..*" --> "1" MenuItem : item
    Order --> OrderState : state
    Order --> DiscountPolicy : discountPolicy
    OrderState <|.. OpenOrderState
    OrderState <|.. ClosedOrderState
    ClosedOrderState <|-- PaidOrderState
    ClosedOrderState <|-- CancelledOrderState
    OrderState ..> OrderStatus : reports
    OrderIdGenerator <|.. SequentialOrderIdGenerator
    Order ..> Money : rounds with

    note for OrderState "State: each state decides if an operation\nis allowed and which state comes next"
    note for ClosedOrderState "PAID and CANCELLED are final:\nevery change throws InvalidOrderStateException"
```

The life cycle of an order:

```mermaid
stateDiagram-v2
    [*] --> OPEN : new Order(...)
    OPEN --> OPEN : addItem / removeItem / applyDiscount
    OPEN --> PAID : markAsPaid() [order not empty]
    OPEN --> CANCELLED : cancel()
    PAID --> [*]
    CANCELLED --> [*]
```

An empty order cannot be paid (`EmptyOrderException`). Any change, payment or
cancellation of a paid or cancelled order throws `InvalidOrderStateException`.

## Discount

A `DiscountPolicy` decides how much discount an order gets (**Strategy**
pattern); the order only knows the interface. `NoDiscount` is the default
policy of every new order (**Null Object**), so the total never has to check
for a missing policy. `BestDiscount` is itself a policy that holds other
policies and gives the largest of their discounts (**Composite**). The two
package-private helpers keep the shared rules in one place.

```mermaid
classDiagram
    direction TB

    class DiscountPolicy {
        <<interface>>
        +discountFor(Order order) BigDecimal
    }

    class NoDiscount {
        +NoDiscount INSTANCE$
        -NoDiscount()
        +discountFor(Order order) BigDecimal
    }

    class PercentageDiscount {
        -BigDecimal percentage
        +PercentageDiscount(BigDecimal percentage)
        +discountFor(Order order) BigDecimal
        +getPercentage() BigDecimal
    }

    class WeekdayCategoryDiscount {
        -DayOfWeek day
        -MenuCategory category
        -BigDecimal percentage
        +WeekdayCategoryDiscount(DayOfWeek day, MenuCategory category, BigDecimal percentage)
        +discountFor(Order order) BigDecimal
        +getDay() DayOfWeek
        +getCategory() MenuCategory
        +getPercentage() BigDecimal
    }

    class BestDiscount {
        -List~DiscountPolicy~ policies
        +BestDiscount(DiscountPolicy... policies)
        +discountFor(Order order) BigDecimal
        +getPolicies() List~DiscountPolicy~
    }

    class Percentages {
        <<utility>>
        ~requireValid(BigDecimal percentage) BigDecimal$
        ~of(BigDecimal amount, BigDecimal percentage) BigDecimal$
    }

    class PolicyChecks {
        <<utility>>
        ~requireOrder(Order order) Order$
    }

    DiscountPolicy <|.. NoDiscount
    DiscountPolicy <|.. PercentageDiscount
    DiscountPolicy <|.. WeekdayCategoryDiscount
    DiscountPolicy <|.. BestDiscount
    BestDiscount "1" o-- "1..*" DiscountPolicy : policies
    PercentageDiscount ..> Percentages
    WeekdayCategoryDiscount ..> Percentages
    DiscountPolicy ..> Order : reads
    Order --> DiscountPolicy : discountPolicy

    note for BestDiscount "Composite: a policy made of policies;\ngives the largest discount, never the sum"
    note for NoDiscount "Null Object: default policy of a new order"
```

All policies throw `InvalidOrderException` for a missing order, and the
percentage policies throw `InvalidDiscountException` for a percentage that is
missing, not above 0 or above 100. `WeekdayCategoryDiscount` takes the day
from the order date, so it never reads the system clock.

## Payment

A `PaymentMethod` pays an order (**Strategy** pattern). `AbstractPaymentMethod`
fixes the steps of `pay(order, date)` (**Template Method**): it checks the
order and the date, refuses an empty order or a zero total, and then calls
the `charge(...)` step of the subclass. A successful payment returns an
immutable `Payment` receipt; it does not change the order status, which is
the job of `OrderService`.

```mermaid
classDiagram
    direction TB

    class PaymentMethod {
        <<interface>>
        +pay(Order order, LocalDate date) Payment
        +getType() PaymentType
    }

    class AbstractPaymentMethod {
        <<abstract>>
        +pay(Order order, LocalDate date) Payment
        #charge(Order order, BigDecimal amount, LocalDate date) Payment*
    }

    class CashPayment {
        -BigDecimal tenderedAmount
        +CashPayment(BigDecimal tenderedAmount)
        #charge(Order order, BigDecimal amount, LocalDate date) Payment
        +getType() PaymentType
        +getTenderedAmount() BigDecimal
    }

    class CreditCardPayment {
        +CreditCardPayment(CreditCard card)
        #charge(Order order, BigDecimal amount, LocalDate date) Payment
        +getType() PaymentType
        +getCard() CreditCard
    }

    class MealVoucherPayment {
        +MealVoucherPayment(MealVoucher voucher)
        #charge(Order order, BigDecimal amount, LocalDate date) Payment
        +getType() PaymentType
        +getVoucher() MealVoucher
    }

    class CreditCard {
        -String holderName
        -String number
        -YearMonth expiry
        -BigDecimal creditLimit
        -BigDecimal availableLimit
        +CreditCard(String holderName, String number, YearMonth expiry, BigDecimal creditLimit)
        +hasAvailableLimitFor(BigDecimal amount) boolean
        +isExpiredOn(LocalDate date) boolean
        +charge(BigDecimal amount) void
        +getMaskedNumber() String
        +getHolderName() String
        +getExpiry() YearMonth
        +getCreditLimit() BigDecimal
        +getAvailableLimit() BigDecimal
    }

    class MealVoucher {
        -String code
        -BigDecimal balance
        -LocalDate expiryDate
        +MealVoucher(String code, BigDecimal balance, LocalDate expiryDate)
        +isExpiredOn(LocalDate date) boolean
        +hasBalanceFor(BigDecimal amount) boolean
        +redeem(BigDecimal amount) void
        +getCode() String
        +getBalance() BigDecimal
        +getExpiryDate() LocalDate
    }

    class Payment {
        <<immutable>>
        -String orderId
        -PaymentType type
        -BigDecimal amount
        -LocalDate date
        -BigDecimal change
        -String reference
        +Payment(String orderId, PaymentType type, BigDecimal amount, LocalDate date)
        +Payment(String orderId, PaymentType type, BigDecimal amount, LocalDate date, BigDecimal change)
        +withReference(String newReference) Payment
        +getReference() Optional~String~
        +getOrderId() String
        +getType() PaymentType
        +getAmount() BigDecimal
        +getDate() LocalDate
        +getChange() BigDecimal
    }

    class PaymentType {
        <<enumeration>>
        CASH
        CREDIT_CARD
        MEAL_VOUCHER
    }

    PaymentMethod <|.. AbstractPaymentMethod
    AbstractPaymentMethod <|-- CashPayment
    AbstractPaymentMethod <|-- CreditCardPayment
    AbstractPaymentMethod <|-- MealVoucherPayment
    CreditCardPayment "1" --> "1" CreditCard : card
    MealVoucherPayment "1" --> "1" MealVoucher : voucher
    PaymentMethod ..> Payment : creates
    PaymentMethod ..> Order : pays
    Payment --> PaymentType : type

    note for AbstractPaymentMethod "Template Method: pay() checks order, date,\nempty order and zero total, then calls charge()"
```

Payment rules and their exceptions:

| Method | Rule | Exception |
|---|---|---|
| all | order and date given | `InvalidPaymentException` |
| all | order not empty | `EmptyOrderException` |
| all | total greater than zero | `InvalidPaymentException` |
| cash | tendered amount covers the total | `InsufficientPaymentException` |
| credit card | card not expired on the payment date | `CardExpiredException` |
| credit card | available limit covers the total | `CardLimitExceededException` |
| meal voucher | order has no alcoholic drink | `PaymentNotAllowedException` |
| meal voucher | voucher not expired on the payment date | `VoucherExpiredException` |
| meal voucher | balance covers the total | `InsufficientPaymentException` |

A failed payment leaves the card limit and the voucher balance unchanged.

## Service, repositories, events and sales report

`OrderService` is the entry point of the use cases. It gets every
collaborator through its constructor (**Dependency Injection**) and only
depends on interfaces such as `OrderRepository`, `PaymentRepository`,
`OrderIdGenerator` and `PaymentMethod` (**Dependency Inversion**). The
repositories hide where orders and payments are kept (**Repository**); the
in-memory versions are enough for the tests. After a payment or a
cancellation the service publishes an `OrderEvent`; `SalesReport` listens to
these events and keeps the revenue per day (**Observer**), so the service
does not know the report exists.

```mermaid
classDiagram
    direction TB

    class OrderService {
        -Menu menu
        -OrderRepository orderRepository
        -PaymentRepository paymentRepository
        -OrderIdGenerator orderIdGenerator
        -OrderEventPublisher eventPublisher
        +OrderService(Menu menu, OrderRepository orderRepository, OrderIdGenerator orderIdGenerator)
        +OrderService(Menu menu, OrderRepository orderRepository, OrderIdGenerator orderIdGenerator, OrderEventPublisher eventPublisher)
        +OrderService(Menu menu, OrderRepository orderRepository, PaymentRepository paymentRepository, OrderIdGenerator orderIdGenerator, OrderEventPublisher eventPublisher)
        +getMenu() List~MenuItem~
        +createOrder(Customer customer, LocalDate orderDate) Order
        +addItem(String orderId, String itemId, int quantity) Order
        +removeItem(String orderId, String itemId) Order
        +removeItem(String orderId, String itemId, int quantity) Order
        +getOrderTotal(String orderId) BigDecimal
        +getOrdersOf(String customerId) List~Order~
        +payOrder(String orderId, PaymentMethod method, LocalDate date) Payment
        +getPaymentFor(String orderId) Payment
        +cancelOrder(String orderId, LocalDate cancellationDate) Order
    }

    class OrderRepository {
        <<interface>>
        +save(Order order) void
        +findById(String orderId) Order
        +existsById(String orderId) boolean
        +findAll() List~Order~
        +findByCustomer(String customerId) List~Order~
    }

    class InMemoryOrderRepository {
        -Map orders
    }

    class PaymentRepository {
        <<interface>>
        +save(Payment payment) void
        +findByOrderId(String orderId) Optional~Payment~
        +findAll() List~Payment~
    }

    class InMemoryPaymentRepository {
        -Map payments
    }

    class OrderEventPublisher {
        -List~OrderEventListener~ listeners
        +subscribe(OrderEventListener listener) boolean
        +unsubscribe(OrderEventListener listener) boolean
        +publish(OrderEvent event) void
        +getListeners() List~OrderEventListener~
    }

    class OrderEventListener {
        <<interface>>
        +onOrderEvent(OrderEvent event) void
    }

    class OrderEvent {
        <<immutable>>
        -String orderId
        -OrderEventType type
        -LocalDate date
        -BigDecimal amount
        +OrderEvent(String orderId, OrderEventType type, LocalDate date, BigDecimal amount)
        +getOrderId() String
        +getType() OrderEventType
        +getDate() LocalDate
        +getAmount() BigDecimal
    }

    class OrderEventType {
        <<enumeration>>
        ORDER_PAID
        ORDER_CANCELLED
    }

    class SalesReport {
        -SortedMap revenueByDate
        -int paidOrderCount
        -int cancelledOrderCount
        +onOrderEvent(OrderEvent event) void
        +getRevenueOn(LocalDate date) BigDecimal
        +getRevenueBetween(LocalDate from, LocalDate to) BigDecimal
        +getTotalRevenue() BigDecimal
        +getDailyRevenue() Map
        +getPaidOrderCount() int
        +getCancelledOrderCount() int
    }

    OrderService --> Menu : menu
    OrderService --> OrderRepository : orderRepository
    OrderService --> PaymentRepository : paymentRepository
    OrderService --> OrderIdGenerator : orderIdGenerator
    OrderService --> OrderEventPublisher : eventPublisher
    OrderService ..> PaymentMethod : uses
    OrderService ..> Order : creates
    OrderRepository <|.. InMemoryOrderRepository
    PaymentRepository <|.. InMemoryPaymentRepository
    OrderRepository ..> Order : stores
    PaymentRepository ..> Payment : stores
    OrderEventPublisher "1" o-- "0..*" OrderEventListener : listeners
    OrderEventPublisher ..> OrderEvent : publishes
    OrderEventListener <|.. SalesReport
    OrderEvent --> OrderEventType : type

    note for OrderEventPublisher "Observer: the publisher only knows the\nlistener interface, not the report"
    note for OrderService "Collaborators come in through the constructor;\nthe short constructors use in-memory defaults"
```

What happens when an order is paid:

```mermaid
sequenceDiagram
    actor Caller
    participant S as OrderService
    participant OR as OrderRepository
    participant O as Order
    participant M as PaymentMethod
    participant PR as PaymentRepository
    participant P as OrderEventPublisher
    participant R as SalesReport

    Caller->>S: payOrder(orderId, method, date)
    S->>OR: findById(orderId)
    OR-->>S: order
    S->>O: getStatus()
    Note over S: not OPEN: InvalidOrderStateException, nothing is charged
    S->>M: pay(order, date)
    Note over M: rule broken: PaymentException, order stays OPEN
    M-->>S: payment
    S->>O: markAsPaid()
    S->>OR: save(order)
    S->>PR: save(payment)
    S->>P: publish(ORDER_PAID event)
    P->>R: onOrderEvent(event)
    S-->>Caller: payment
```

## Exception hierarchy

All exceptions are unchecked. The two base classes are abstract, so code can
catch a whole group but always throws a specific exception.

```mermaid
classDiagram
    direction LR

    class RuntimeException
    class RestaurantException {
        <<abstract>>
    }
    class PaymentException {
        <<abstract>>
    }

    RuntimeException <|-- RestaurantException
    RestaurantException <|-- MenuItemNotFoundException
    RestaurantException <|-- DuplicateMenuItemException
    RestaurantException <|-- InvalidMenuItemException
    RestaurantException <|-- ItemUnavailableException
    RestaurantException <|-- InvalidCustomerException
    RestaurantException <|-- InvalidOrderException
    RestaurantException <|-- InvalidQuantityException
    RestaurantException <|-- AgeRestrictionException
    RestaurantException <|-- InvalidDiscountException
    RestaurantException <|-- OrderNotFoundException
    RestaurantException <|-- ItemNotInOrderException
    RestaurantException <|-- InvalidOrderStateException
    RestaurantException <|-- EmptyOrderException
    RestaurantException <|-- InvalidReportException
    RestaurantException <|-- PaymentException
    PaymentException <|-- InvalidPaymentException
    PaymentException <|-- InsufficientPaymentException
    PaymentException <|-- CardExpiredException
    PaymentException <|-- CardLimitExceededException
    PaymentException <|-- VoucherExpiredException
    PaymentException <|-- PaymentNotAllowedException
```
