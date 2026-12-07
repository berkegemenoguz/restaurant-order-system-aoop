package com.restaurant.discount;

import com.restaurant.common.Money;
import com.restaurant.exception.InvalidDiscountException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.order.Order;

import java.math.BigDecimal;
import java.util.List;

/**
 * A discount policy made of other policies that gives the customer the
 * highest of their discounts (<b>Composite</b> pattern).
 * <p>
 * A {@code BestDiscount} is itself a {@link DiscountPolicy}, so the order
 * uses it like any single policy and does not know that several rules are
 * checked. Because the parts are also policies, a best discount can contain
 * another best discount.
 * <p>
 * Discounts are not added together: only the highest one is applied.
 */
public final class BestDiscount implements DiscountPolicy {

    private final List<DiscountPolicy> policies;

    /**
     * Creates a best discount from the given policies.
     *
     * @param policies the policies to compare, at least one
     * @throws InvalidDiscountException if no policy is given or one of them is {@code null}
     */
    public BestDiscount(DiscountPolicy... policies) {
        if (policies == null || policies.length == 0) {
            throw new InvalidDiscountException("Best discount needs at least one policy");
        }
        for (DiscountPolicy policy : policies) {
            if (policy == null) {
                throw new InvalidDiscountException("Best discount policies must not be null");
            }
        }
        this.policies = List.of(policies);
    }

    /**
     * Returns the highest discount that one of the policies gives for the order.
     * Every part is asked, and the discount of each part is checked before it is
     * compared, so a wrong part is reported even when another part gives more.
     *
     * @param order the order to calculate the discount for
     * @return the highest discount, rounded to 2 decimals; zero when no part gives a discount
     * @throws InvalidOrderException    if the order is {@code null}
     * @throws InvalidDiscountException if one of the policies returns a missing or negative discount
     */
    @Override
    public BigDecimal discountFor(Order order) {
        PolicyChecks.requireOrder(order);
        BigDecimal best = Money.ZERO;
        for (DiscountPolicy policy : policies) {
            BigDecimal discount = PolicyChecks.requireValidDiscount(policy.discountFor(order));
            best = best.max(Money.round(discount));
        }
        return best;
    }

    /**
     * Returns the policies of this composite in the order they were given.
     *
     * @return a read-only list of the policies
     */
    public List<DiscountPolicy> getPolicies() {
        return policies;
    }
}
