package com.restaurant.payment;

import com.restaurant.exception.CardExpiredException;
import com.restaurant.exception.InvalidPaymentException;
import com.restaurant.order.Order;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payment with a credit card. The card must not be expired on the payment date
 * and its available limit must cover the order total. A successful payment
 * reduces the available limit of the card.
 */
public class CreditCardPayment extends AbstractPaymentMethod {

    private final CreditCard card;

    /**
     * @throws InvalidPaymentException if the card is null
     */
    public CreditCardPayment(CreditCard card) {
        if (card == null) {
            throw new InvalidPaymentException("Credit card must not be null");
        }
        this.card = card;
    }

    @Override
    protected Payment charge(Order order, BigDecimal amount, LocalDate date) {
        if (card.isExpiredOn(date)) {
            throw new CardExpiredException("Card " + card.getMaskedNumber() + " expired in "
                    + card.getExpiry() + " and cannot be used on " + date);
        }
        card.charge(amount);
        return new Payment(order.getId(), getType(), amount, date)
                .withReference(card.getMaskedNumber());
    }

    @Override
    public PaymentType getType() {
        return PaymentType.CREDIT_CARD;
    }

    public CreditCard getCard() {
        return card;
    }
}
