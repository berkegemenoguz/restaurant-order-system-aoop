/**
 * Ways to pay an order.
 * <p>
 * {@link com.restaurant.payment.PaymentMethod} is a <b>Strategy</b>: cash, credit card
 * and meal voucher each have their own rules. {@link com.restaurant.payment.AbstractPaymentMethod}
 * is a <b>Template Method</b>: it does the checks that all methods share and lets each
 * subclass charge the money. A successful payment returns an immutable
 * {@link com.restaurant.payment.Payment} receipt; a failed payment throws a
 * {@link com.restaurant.exception.PaymentException} and takes no money.
 */
package com.restaurant.payment;
