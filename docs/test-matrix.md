# Test matrix

The project rules ask for every public method (except plain getters and
setters) to be tested both when it works and when it fails. This file lists,
for each such method, one test for each case. Most methods have more tests;
the one shown is the clearest example.

Test names follow one rule: the name says the situation and what happens.
A test that only checks an exception is called `<situation>Throws<Exception>`
(for example `payingEmptyOrderThrowsEmptyOrderException`); a test that checks
what is left after a failure says that instead (for example
`failedChargeKeepsAvailableLimit`).

How to read the table:

- **Works** is a test where the method does its job with valid input.
- **Fails** is a test where the method is used in a wrong way and throws the
  exception its Javadoc names. For a method that only answers a yes/no or
  "how many" question, the failing case is the *negative answer* (for example
  an unknown id gives `false` or `0`).
- **—** means the method has no input and no state that could be invalid, so
  there is no way to make it fail; the reason is given in the cell.

Not listed on purpose:

- plain getters such as `getId()` or `getName()`;
- the exception constructors: every concrete exception is thrown by
  `EveryExceptionIsThrownTest`, which also fails when a new exception has no
  scenario, and the hierarchy is checked by `ExceptionHierarchyTest`;
- the package-private state classes (`OpenOrderState`, `PaidOrderState`,
  `CancelledOrderState`) and the protected template steps
  (`extraCharge()`, `charge(...)`): they are not part of the public API and
  are tested through `Order` and `pay(order, date)`.

90 methods are listed; 81 of them have a failure test and
9 cannot fail.

## `common`

| Class | Method | Works | Fails |
|---|---|---|---|
| `Money` | `round(amount)` | `MoneyTest.roundRoundsHalfUp` | `MoneyTest.roundingMissingAmountThrowsNullPointerException` |
| `Money` | `isPositive(amount)` | `MoneyTest.positiveAmountIsPositive` | `MoneyTest.nullIsNotPositive` (negative answer) |

## `customer`

| Class | Method | Works | Fails |
|---|---|---|---|
| `Customer` | `Customer(id, name, birthDate)` | `CustomerTest.newCustomerKeepsGivenValues` | `CustomerTest.blankIdThrowsInvalidCustomerException` |
| `Customer` | `getAgeOn(date)` | `CustomerTest.ageIncreasesOnBirthday` | `CustomerTest.ageOnNullDateThrowsInvalidCustomerException` |
| `Customer` | `isAdultOn(date)` | `CustomerTest.customerIsAdultOnEighteenthBirthday` | `CustomerTest.adultCheckOnNullDateThrowsInvalidCustomerException` |
| `Customer` | `equals / hashCode` | `CustomerTest.customersWithSameIdAreEqual` | `CustomerTest.customersWithDifferentIdsAreNotEqual` (negative answer) |

## `discount`

| Class | Method | Works | Fails |
|---|---|---|---|
| `BestDiscount` | `BestDiscount(policies...)` | `BestDiscountTest.getPoliciesKeepsTheGivenOrder` | `BestDiscountTest.noPoliciesThrowsInvalidDiscountException` |
| `BestDiscount` | `discountFor(order)` | `BestDiscountTest.picksTheHighestDiscount` | `BestDiscountTest.discountForNullOrderThrowsInvalidOrderException` |
| `NoDiscount` | `discountFor(order)` | `NoDiscountTest.discountForEmptyOrderIsZero` | `NoDiscountTest.discountForNullOrderThrowsInvalidOrderException` |
| `PercentageDiscount` | `PercentageDiscount(percentage)` | `PercentageDiscountTest.getPercentageReturnsGivenValue` | `PercentageDiscountTest.percentageAboveHundredThrowsInvalidDiscountException` |
| `PercentageDiscount` | `discountFor(order)` | `PercentageDiscountTest.tenPercentOfSubtotalIsDiscounted` | `PercentageDiscountTest.discountForNullOrderThrowsInvalidOrderException` |
| `WeekdayCategoryDiscount` | `WeekdayCategoryDiscount(day, category, percentage)` | `WeekdayCategoryDiscountTest.gettersReturnGivenValues` | `WeekdayCategoryDiscountTest.nullDayThrowsInvalidDiscountException` |
| `WeekdayCategoryDiscount` | `discountFor(order)` | `WeekdayCategoryDiscountTest.discountsOnlyCategoryLinesOnDiscountDay` | `WeekdayCategoryDiscountTest.discountForNullOrderThrowsInvalidOrderException` |

## `event`

| Class | Method | Works | Fails |
|---|---|---|---|
| `OrderEvent` | `OrderEvent(orderId, type, date, amount)` | `OrderEventTest.eventKeepsItsValues` | `OrderEventTest.negativeAmountThrowsInvalidOrderException` |
| `OrderEventPublisher` | `subscribe(listener)` | `OrderEventPublisherTest.subscribedListenerReceivesPublishedEvent` | `OrderEventPublisherTest.subscribingNullListenerThrowsNullPointerException` |
| `OrderEventPublisher` | `unsubscribe(listener)` | `OrderEventPublisherTest.unsubscribedListenerGetsNoMoreEvents` | `OrderEventPublisherTest.unsubscribingNullListenerThrowsNullPointerException` |
| `OrderEventPublisher` | `publish(event)` | `OrderEventPublisherTest.listenersAreNotifiedInSubscriptionOrder` | `OrderEventPublisherTest.publishingNullEventThrowsNullPointerException` |

## `menu`

| Class | Method | Works | Fails |
|---|---|---|---|
| `Food` | `Food(id, name, basePrice, preparationMinutes, vegetarian)` | `FoodTest.foodPriceEqualsBasePrice` | `FoodTest.zeroPreparationTimeThrowsInvalidMenuItemException` |
| `Drink` | `Drink(id, name, basePrice, volumeMl, alcoholic)` | `DrinkTest.alcoholicDrinkPriceIncludesAlcoholTax` | `DrinkTest.zeroVolumeThrowsInvalidMenuItemException` |
| `Dessert` | `Dessert(id, name, basePrice, withIceCream)` | `DessertTest.dessertWithIceCreamPriceIncludesIceCreamPrice` | `DessertTest.dessertWithNegativePriceThrowsInvalidMenuItemException` |
| `MenuItem` | `getPrice()` | `DrinkTest.alcoholicDrinkPriceIncludesAlcoholTax` | — The price is calculated from values that the constructor has already checked, so it has no invalid input. |
| `MenuItem` | `equals / hashCode / toString` | `MenuItemTest.itemsWithSameIdAreEqual` | `MenuItemTest.itemIsNotEqualToNullOrAnotherType` (negative answer) |
| `Menu` | `addItem(item)` | `MenuTest.addedItemCanBeFoundById` | `MenuTest.addingNullItemThrowsInvalidMenuItemException` |
| `Menu` | `removeItem(id)` | `MenuTest.removeItemDeletesItFromMenu` | `MenuTest.removeUnknownItemThrowsMenuItemNotFoundException` |
| `Menu` | `findById(id)` | `MenuTest.addedItemCanBeFoundById` | `MenuTest.findByUnknownIdThrowsMenuItemNotFoundException` |
| `Menu` | `contains(id)` | `MenuTest.containsReturnsTrueForAddedItem` | `MenuTest.containsReturnsFalseForUnknownOrRemovedItem` (negative answer) |
| `Menu` | `getItemsByCategory(category)` | `MenuTest.getItemsByCategoryReturnsOnlyThatCategory` | `MenuTest.getItemsByNullCategoryThrowsInvalidMenuItemException` |
| `Menu` | `markUnavailable(id)` | `MenuAvailabilityTest.markedItemIsUnavailable` | `MenuAvailabilityTest.markingUnknownItemUnavailableThrowsMenuItemNotFoundException` |
| `Menu` | `markAvailable(id)` | `MenuAvailabilityTest.itemCanBeMarkedAvailableAgain` | `MenuAvailabilityTest.markingUnknownItemAvailableThrowsMenuItemNotFoundException` |
| `Menu` | `isAvailable(id)` | `MenuAvailabilityTest.newItemIsAvailable` | `MenuAvailabilityTest.availabilityOfUnknownItemThrowsMenuItemNotFoundException` |
| `Menu` | `getItems() / getAvailableItems()` | `MenuAvailabilityTest.availableItemsLeaveOutUnavailableOnesAndKeepMenuOrder` | — Read-only views of the menu; there is no input that could be wrong. |
| `MenuItemFactory` | `create(category, name, price)` | `MenuItemFactoryTest.createWithFoodCategoryReturnsFood` | `MenuItemFactoryTest.createWithNullCategoryThrowsInvalidMenuItemException` |
| `MenuItemFactory` | `createFood(...)` | `MenuItemFactoryTest.consecutiveItemsGetDifferentIds` | `MenuItemFactoryTest.createFoodWithZeroPreparationTimeThrowsInvalidMenuItemException` |
| `MenuItemFactory` | `createDrink(...)` | `MenuItemFactoryTest.createDrinkKeepsGivenAttributes` | `MenuItemFactoryTest.createDrinkWithZeroVolumeThrowsInvalidMenuItemException` |
| `MenuItemFactory` | `createDessert(...)` | `MenuItemFactoryTest.createDessertKeepsIceCreamOption` | `MenuItemFactoryTest.createDessertWithBlankNameThrowsInvalidMenuItemException` |

## `order`

| Class | Method | Works | Fails |
|---|---|---|---|
| `Order` | `Order(id, customer, orderDate)` | `OrderTest.newOrderKeepsGivenIdCustomerAndDate` | `OrderTest.blankIdThrowsInvalidOrderException` |
| `Order` | `addItem(item, quantity)` | `OrderTest.addItemCreatesLineWithQuantity` | `OrderTest.minorOrderingAlcoholicDrinkThrowsAgeRestrictionException` |
| `Order` | `removeItem(itemId)` | `OrderTest.removeItemDeletesWholeLine` | `OrderTest.removeItemNotInOrderThrowsItemNotInOrderException` |
| `Order` | `removeItem(itemId, quantity)` | `OrderTest.removePartOfQuantityKeepsRemainingQuantity` | `OrderTest.removeMoreThanOrderedThrowsInvalidQuantityException` |
| `Order` | `applyDiscount(policy)` | `OrderDiscountTest.weekdayCategoryDiscountReducesTotalOnDiscountDay` | `OrderDiscountTest.applyDiscountToPaidOrderThrowsInvalidOrderStateException` |
| `Order` | `markAsPaid()` | `OrderStateTest.payingOpenOrderMakesItPaid` | `OrderStateTest.payingEmptyOrderThrowsEmptyOrderException` |
| `Order` | `cancel()` | `OrderStateTest.cancellingOpenOrderMakesItCancelled` | `OrderStateTest.cancellingPaidOrderThrowsInvalidOrderStateException` |
| `Order` | `getSubtotal()` | `OrderTest.appliedDiscountReducesTotalButNotSubtotal` | — Sums lines that were checked when they were added; there is no input that could be wrong. |
| `Order` | `getDiscount() / getTotal()` | `OrderDiscountTest.discountIsCappedAtSubtotal` | `OrderDiscountTest.policyGivingNegativeDiscountThrowsInvalidDiscountException` |
| `Order` | `getQuantityOf(itemId)` | `OrderTest.addingSameItemTwiceIncreasesQuantity` | `OrderTest.quantityOfItemNotInOrderIsZero` (negative answer) |
| `Order` | `hasAgeRestrictedItems()` | `OrderTest.orderWithAlcoholicDrinkHasAgeRestrictedItems` | `OrderTest.orderWithoutAlcoholHasNoAgeRestrictedItems` (negative answer) |
| `OrderLine` | `OrderLine(item, quantity)` | `OrderLineTest.lineKeepsGivenItemAndQuantity` | `OrderLineTest.nullItemThrowsInvalidMenuItemException` |
| `OrderLine` | `withQuantity(newQuantity)` | `OrderLineTest.withQuantityReturnsLineWithNewQuantity` | `OrderLineTest.withZeroQuantityThrowsInvalidQuantityException` |
| `SequentialOrderIdGenerator` | `SequentialOrderIdGenerator(prefix, start)` | `SequentialOrderIdGeneratorTest.customPrefixAndStartAreUsed` | `SequentialOrderIdGeneratorTest.startBelowOneThrowsInvalidOrderException` |
| `SequentialOrderIdGenerator` | `nextId()` | `SequentialOrderIdGeneratorTest.idsIncreaseByOne` | — Only adds 1 to a counter that the constructor checked; it has no input. |

## `payment`

| Class | Method | Works | Fails |
|---|---|---|---|
| `CashPayment` | `CashPayment(tenderedAmount)` | `CashPaymentTest.tenderedAmountIsRoundedToTwoDecimals` | `CashPaymentTest.zeroTenderedAmountThrowsInvalidPaymentException` |
| `CashPayment` | `pay(order, date)` | `CashPaymentTest.changeIsTenderedMinusTotal` | `CashPaymentTest.notEnoughCashThrowsInsufficientPaymentException` |
| `CreditCard` | `CreditCard(holderName, number, expiry, creditLimit)` | `CreditCardTest.validCardKeepsItsData` | `CreditCardTest.numberWithFifteenDigitsThrowsInvalidPaymentException` |
| `CreditCard` | `hasAvailableLimitFor(amount)` | `CreditCardTest.limitIsEnoughForAmountEqualToLimit` | `CreditCardTest.limitCheckWithNullAmountThrowsInvalidPaymentException` |
| `CreditCard` | `isExpiredOn(date)` | `CreditCardTest.cardIsNotExpiredOnLastDayOfExpiryMonth` | `CreditCardTest.expiryCheckWithNullDateThrowsInvalidPaymentException` |
| `CreditCard` | `charge(amount)` | `CreditCardTest.chargeReducesAvailableLimit` | `CreditCardTest.chargeAboveAvailableLimitThrowsCardLimitExceededException` |
| `CreditCard` | `getMaskedNumber()` | `CreditCardTest.maskedNumberShowsOnlyLastFourDigits` | — Formats a number that the constructor checked; it has no input. |
| `CreditCardPayment` | `CreditCardPayment(card)` | `CreditCardPaymentTest.getCardReturnsGivenCard` | `CreditCardPaymentTest.nullCardThrowsInvalidPaymentException` |
| `CreditCardPayment` | `pay(order, date)` | `CreditCardPaymentTest.paymentReducesAvailableLimit` | `CreditCardPaymentTest.expiredCardThrowsCardExpiredException` |
| `MealVoucher` | `MealVoucher(code, balance, expiryDate)` | `MealVoucherTest.voucherKeepsItsData` | `MealVoucherTest.negativeBalanceThrowsInvalidPaymentException` |
| `MealVoucher` | `isExpiredOn(date)` | `MealVoucherTest.voucherIsNotExpiredOnExpiryDate` | `MealVoucherTest.expiryCheckWithNullDateThrowsInvalidPaymentException` |
| `MealVoucher` | `hasBalanceFor(amount)` | `MealVoucherTest.balanceIsEnoughForEqualAmount` | `MealVoucherTest.balanceCheckWithNullAmountThrowsInvalidPaymentException` |
| `MealVoucher` | `redeem(amount)` | `MealVoucherTest.redeemReducesBalance` | `MealVoucherTest.redeemAboveBalanceThrowsInsufficientPaymentException` |
| `MealVoucherPayment` | `MealVoucherPayment(voucher)` | `MealVoucherPaymentTest.getVoucherReturnsGivenVoucher` | `MealVoucherPaymentTest.nullVoucherThrowsInvalidPaymentException` |
| `MealVoucherPayment` | `pay(order, date)` | `MealVoucherPaymentTest.paymentReducesVoucherBalance` | `MealVoucherPaymentTest.orderWithAlcoholThrowsPaymentNotAllowedException` |
| `Payment` | `Payment(orderId, type, amount, date[, change])` | `PaymentTest.paymentKeepsItsData` | `PaymentTest.zeroAmountThrowsInvalidPaymentException` |
| `Payment` | `withReference(reference)` | `PaymentTest.withReferenceKeepsOtherData` | `PaymentTest.nullReferenceThrowsInvalidPaymentException` |

## `report`

| Class | Method | Works | Fails |
|---|---|---|---|
| `SalesReport` | `onOrderEvent(event)` | `SalesReportTest.paidAmountsOfOneDayAreAddedUp` | `SalesReportTest.nullEventThrowsNullPointerException` |
| `SalesReport` | `getRevenueOn(date)` | `SalesReportTest.revenueIsKeptPerDay` | `SalesReportTest.revenueOnNullDateThrowsInvalidReportException` |
| `SalesReport` | `getRevenueBetween(from, to)` | `SalesReportTest.revenueBetweenIncludesBothEndDays` | `SalesReportTest.revenueBetweenWithStartAfterEndThrowsInvalidReportException` |
| `SalesReport` | `getTotalRevenue() / getDailyRevenue()` | `SalesReportTest.totalRevenueIsTheSumOfAllDays` | — Read the totals that onOrderEvent collected; there is no input that could be wrong. |

## `repository`

| Class | Method | Works | Fails |
|---|---|---|---|
| `InMemoryOrderRepository` | `save(order)` | `InMemoryOrderRepositoryTest.savedOrderCanBeFoundById` | `InMemoryOrderRepositoryTest.saveNullOrderThrowsInvalidOrderException` |
| `InMemoryOrderRepository` | `findById(orderId)` | `InMemoryOrderRepositoryTest.savedOrderCanBeFoundById` | `InMemoryOrderRepositoryTest.findBlankIdThrowsInvalidOrderException` |
| `InMemoryOrderRepository` | `existsById(orderId)` | `InMemoryOrderRepositoryTest.existsByIdIsTrueForSavedOrder` | `InMemoryOrderRepositoryTest.existsByIdIsFalseForUnknownOrder` (negative answer) |
| `InMemoryOrderRepository` | `findAll()` | `InMemoryOrderRepositoryTest.findAllKeepsSaveOrder` | — Returns a read-only copy; there is no input that could be wrong. |
| `InMemoryOrderRepository` | `findByCustomer(customerId)` | `InMemoryOrderRepositoryTest.findByCustomerReturnsOnlyOrdersOfThatCustomer` | `InMemoryOrderRepositoryTest.findByBlankCustomerIdThrowsInvalidCustomerException` |
| `InMemoryPaymentRepository` | `save(payment)` | `InMemoryPaymentRepositoryTest.savedPaymentCanBeFoundByOrderId` | `InMemoryPaymentRepositoryTest.secondPaymentForSameOrderThrowsInvalidPaymentException` |
| `InMemoryPaymentRepository` | `findByOrderId(orderId)` | `InMemoryPaymentRepositoryTest.orderWithoutPaymentGivesEmptyOptional` | `InMemoryPaymentRepositoryTest.findByNullOrderIdThrowsInvalidOrderException` |
| `InMemoryPaymentRepository` | `findAll()` | `InMemoryPaymentRepositoryTest.findAllKeepsSaveOrder` | — Returns a read-only copy; there is no input that could be wrong. |

## `service`

| Class | Method | Works | Fails |
|---|---|---|---|
| `OrderService` | `OrderService(menu, repositories, idGenerator, publisher)` | `OrderServiceGetPaymentTest.shortConstructorStillStoresPayments` | `OrderServiceTest.missingRepositoryThrowsNullPointerException` |
| `OrderService` | `getMenu()` | `OrderServiceTest.getMenuReturnsMenuItems` | — Returns a read-only copy of the menu items; there is no input that could be wrong. |
| `OrderService` | `createOrder(customer, orderDate)` | `OrderServiceTest.createOrderReturnsOpenEmptyOrder` | `OrderServiceTest.createOrderWithoutCustomerThrowsInvalidCustomerException` |
| `OrderService` | `addItem(orderId, itemId, quantity)` | `OrderServiceTest.addItemAddsMenuItemToOrder` | `OrderServiceTest.addUnknownMenuItemThrowsMenuItemNotFoundException` |
| `OrderService` | `removeItem(orderId, itemId)` | `OrderServiceTest.removeItemRemovesWholeLine` | `OrderServiceTest.removeItemNotInOrderThrowsItemNotInOrderException` |
| `OrderService` | `removeItem(orderId, itemId, quantity)` | `OrderServiceTest.removeItemQuantityKeepsRestOfLine` | `OrderServiceTest.removeMoreThanOrderedThrowsInvalidQuantityException` |
| `OrderService` | `getOrderTotal(orderId)` | `OrderServiceTest.totalIncludesOrderDiscount` | `OrderServiceTest.totalOfUnknownOrderThrowsOrderNotFoundException` |
| `OrderService` | `getOrdersOf(customerId)` | `OrderServiceCustomerOrdersTest.returnsTheOrdersOfTheCustomerInCreationOrder` | `OrderServiceCustomerOrdersTest.blankCustomerIdThrowsInvalidCustomerException` |
| `OrderService` | `payOrder(orderId, method, date)` | `OrderServicePaymentTest.successfulPaymentMarksOrderAsPaid` | `OrderServicePaymentFailureTest.payingEmptyOrderThrowsEmptyOrderException` |
| `OrderService` | `getPaymentFor(orderId)` | `OrderServiceGetPaymentTest.paymentOfPaidOrderCanBeReadAgain` | `OrderServiceGetPaymentTest.paymentOfOpenOrderThrowsInvalidOrderStateException` |
| `OrderService` | `cancelOrder(orderId, cancellationDate)` | `OrderServiceCancelTest.cancelOrderMarksOrderAsCancelled` | `OrderServiceCancelTest.cancellationDateBeforeOrderDateThrowsInvalidOrderException` |
