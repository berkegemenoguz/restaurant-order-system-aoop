# Changelog

All notable changes to this project are listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-12-08

The first version of the project, built from 25 November to 8 December 2026.
The git history shows each step on its own.

### Added

- **Build:** Maven project for Java 17 with JUnit 5. `mvn test` also writes a
  JaCoCo coverage report, and a GitHub Actions workflow runs the tests on every
  push and keeps the coverage report as an artifact.
- **Exceptions:** an unchecked hierarchy with the abstract bases
  `RestaurantException` and `PaymentException` and 20 concrete exceptions, each
  with a clear message.
- **Menu:** `MenuItem` with `Food`, `Drink` (20% tax on alcoholic drinks) and
  `Dessert` (15.00 extra with ice cream); `MenuItemFactory`, which creates the
  right item and gives it an id such as `F-1`; `Menu`, which finds, adds and
  removes items and can mark an item as unavailable without removing it.
- **Orders:** `Customer`, whose age is worked out on a given date; `Order` and
  `OrderLine`; the order life cycle OPEN → PAID or CANCELLED with the State
  pattern; alcoholic drinks only for customers aged 18 or older.
- **Money:** one rounding rule for every amount (2 decimals, half up) in `Money`.
- **Payments:** the `PaymentMethod` strategy and the `AbstractPaymentMethod`
  template; `CashPayment` with change; `CreditCardPayment` with `CreditCard`
  (expiry month, limit, masked number); `MealVoucherPayment` with `MealVoucher`
  (expiry date, balance, no alcoholic drinks); the immutable `Payment` receipt
  with an optional reference.
- **Discounts:** the `DiscountPolicy` strategy with `NoDiscount` (Null Object),
  `PercentageDiscount`, `WeekdayCategoryDiscount` and `BestDiscount` (Composite).
- **Service and storage:** `OrderRepository` and `PaymentRepository` with
  in-memory versions; `OrderIdGenerator` with `SequentialOrderIdGenerator`;
  `OrderService` with constructor injection and the operations of the brief
  (get the menu, create an order, add and remove items, get the total, pay,
  cancel), plus `getPaymentFor` and `getOrdersOf`.
- **Events:** `OrderEvent`, `OrderEventListener` and `OrderEventPublisher`
  (Observer); the service publishes `ORDER_PAID` and `ORDER_CANCELLED`;
  `SalesReport` listens and adds up the revenue of each day.
- **Tests:** 608 tests in 40 test classes with shared `TestData` fixtures; a
  test that fails when a custom exception is never thrown; `docs/test-matrix.md`
  with a working and a failing test for every public method.
- **Documentation:** the README; a `package-info.java` for every package;
  Javadoc on the public API; UML class diagrams in Mermaid (`docs/class-diagram.md`)
  and as PNG files (`docs/images`); the project report (`docs/report.md` and
  `docs/report.docx`); `.editorconfig`.

### Changed

- Failure tests are named after the exception they expect (6 December).
- The tests build their objects from shared fixtures instead of repeating them
  in every class (6 December).
- Every exception class declares a `serialVersionUID`, so the main and test
  code compile without warnings under `javac -Xlint:all` (8 December).
- The version in `pom.xml` is `1.0.0` instead of `1.0-SNAPSHOT` (8 December).

### Fixed

- `Order` refuses a discount policy that returns a negative or missing discount
  with `InvalidDiscountException`. Before, a negative discount raised the total
  and a missing one caused a `NullPointerException` (6 December).
- `BestDiscount` checks the discount of each of its parts in the same way
  (7 December).
- An order with a total of zero, for example after a 100% discount, is refused
  before any payment method runs, with a message that says why (6 December).
- `MenuItemFactory` no longer uses up an id when creating an item fails
  (6 December).
- The test of `MenuItem.equals(null)` now really calls `equals` on the item; it
  used to compare `null` with the item and checked nothing (6 December).

[Unreleased]: https://github.com/berkegemenoguz/restaurant-order-system-aoop/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/berkegemenoguz/restaurant-order-system-aoop/releases/tag/v1.0.0
