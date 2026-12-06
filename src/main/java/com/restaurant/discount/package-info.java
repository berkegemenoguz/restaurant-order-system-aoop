/**
 * Discount rules that can be applied to an open order.
 * <p>
 * Patterns used here:
 * <ul>
 *   <li><b>Strategy</b>: {@link com.restaurant.discount.DiscountPolicy} is the common
 *       interface; each rule is its own class, so a new rule needs no change in the order.</li>
 *   <li><b>Null Object</b>: {@link com.restaurant.discount.NoDiscount} is the policy of a new
 *       order, so the total never needs a {@code null} check.</li>
 *   <li><b>Composite</b>: {@link com.restaurant.discount.BestDiscount} groups several policies
 *       and is used like one policy, giving the highest discount.</li>
 * </ul>
 * Invalid rules throw {@link com.restaurant.exception.InvalidDiscountException}.
 */
package com.restaurant.discount;
