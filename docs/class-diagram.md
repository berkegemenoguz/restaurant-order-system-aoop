# Class diagram

The diagrams below are written in [Mermaid](https://mermaid.js.org/), so GitHub
draws them directly from this file and they change together with the code.
Each section shows one part of the model with its fields and public methods.

Notation:

- `+` public, `-` private, `#` protected, `~` package-private;
- a method marked with `*` is abstract, a field marked with `$` is static;
- `<|--` inheritance, `..|>` implements an interface, `o--` aggregation
  (the whole keeps the parts), `-->` association, `..>` uses or creates.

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
        #extraCharge()* BigDecimal
        +getCategory()* MenuCategory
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
