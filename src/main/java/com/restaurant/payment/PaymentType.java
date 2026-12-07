package com.restaurant.payment;

/**
 * The ways an order can be paid. Each type has its own rules, implemented by a
 * {@link PaymentMethod} strategy:
 * <ul>
 *     <li>{@link #CASH}: the tendered amount must cover the total; change is returned.</li>
 *     <li>{@link #CREDIT_CARD}: the card must be valid on the payment date and have enough limit.</li>
 *     <li>{@link #MEAL_VOUCHER}: the voucher must be valid, have enough balance and
 *     cannot be used for age restricted items.</li>
 * </ul>
 */
public enum PaymentType {
    /** Paid in cash with {@link CashPayment}. */
    CASH,
    /** Paid with a credit card through {@link CreditCardPayment}. */
    CREDIT_CARD,
    /** Paid from a prepaid meal voucher through {@link MealVoucherPayment}. */
    MEAL_VOUCHER
}
