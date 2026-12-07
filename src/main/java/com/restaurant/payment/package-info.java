/**
 * Ways to pay an order.
 * <p>
 * {@link com.restaurant.payment.PaymentMethod} is a <b>Strategy</b>: cash, credit card
 * and meal voucher each have their own rules. {@link com.restaurant.payment.AbstractPaymentMethod}
 * is a <b>Template Method</b>: it does the checks that all methods share and lets each
 * subclass charge the money. A successful payment returns an immutable
 * {@link com.restaurant.payment.Payment} receipt. A failed payment throws an
 * exception and takes no money: an empty order is refused with
 * {@link com.restaurant.exception.EmptyOrderException}, every other failure is a
 * {@link com.restaurant.exception.PaymentException}.
 * <p>
 * {@link com.restaurant.payment.CreditCard} and {@link com.restaurant.payment.MealVoucher}
 * are the means of payment; their limit and balance only go down after a
 * successful payment.
 */
package com.restaurant.payment;
