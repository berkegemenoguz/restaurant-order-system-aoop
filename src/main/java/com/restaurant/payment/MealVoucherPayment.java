package com.restaurant.payment;

import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.exception.PaymentNotAllowedException;
import com.restaurant.exception.VoucherExpiredException;
import com.restaurant.order.Order;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payment with a prepaid meal voucher. The voucher must not be expired on the
 * payment date ({@link VoucherExpiredException}) and its balance must cover the
 * order total ({@link com.restaurant.exception.InsufficientPaymentException}).
 * Meal vouchers cannot pay for alcoholic drinks, so an order with an age
 * restricted item is refused with {@link PaymentNotAllowedException}.
 * A successful payment reduces the voucher balance.
 */
public class MealVoucherPayment extends AbstractPaymentMethod {

    private final MealVoucher voucher;

    /**
     * @throws InvalidPaymentException if the voucher is null
     */
    public MealVoucherPayment(MealVoucher voucher) {
        if (voucher == null) {
            throw new InvalidPaymentException("Meal voucher must not be null");
        }
        this.voucher = voucher;
    }

    @Override
    protected Payment charge(Order order, BigDecimal amount, LocalDate date) {
        if (order.hasAgeRestrictedItems()) {
            throw new PaymentNotAllowedException("Meal voucher " + voucher.getCode()
                    + " cannot pay order " + order.getId() + " because it contains alcoholic drinks");
        }
        if (voucher.isExpiredOn(date)) {
            throw new VoucherExpiredException("Voucher " + voucher.getCode() + " expired on "
                    + voucher.getExpiryDate() + " and cannot be used on " + date);
        }
        voucher.redeem(amount);
        return new Payment(order.getId(), getType(), amount, date).withReference(voucher.getCode());
    }

    @Override
    public PaymentType getType() {
        return PaymentType.MEAL_VOUCHER;
    }

    public MealVoucher getVoucher() {
        return voucher;
    }
}
