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
     * Creates a payment method that charges the given card.
     *
     * @param card the card to charge; the same card object keeps its available limit between payments
     * @throws InvalidPaymentException if the card is null
     */
    public CreditCardPayment(CreditCard card) {
        if (card == null) {
            throw new InvalidPaymentException("Credit card must not be null");
        }
        this.card = card;
    }

    /**
     * Charges the total to the card. The receipt carries the masked card number
     * as its reference.
     *
     * @throws CardExpiredException if the card is expired on the payment date
     * @throws com.restaurant.exception.CardLimitExceededException if the available limit does not cover the total
     */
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

    /**
     * @return {@link PaymentType#CREDIT_CARD}
     */
    @Override
    public PaymentType getType() {
        return PaymentType.CREDIT_CARD;
    }

    /**
     * Returns the card this method charges.
     *
     * @return the card
     */
    public CreditCard getCard() {
        return card;
    }
}
