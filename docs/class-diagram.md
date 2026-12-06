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
