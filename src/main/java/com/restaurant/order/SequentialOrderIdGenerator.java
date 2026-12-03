package com.restaurant.order;

import com.restaurant.exception.InvalidOrderException;

/**
 * Creates ids from a prefix and a counter: {@code O-1}, {@code O-2}, ...
 * The ids are predictable, which keeps tests simple.
 */
public class SequentialOrderIdGenerator implements OrderIdGenerator {

    /** Prefix used by the no-argument constructor. */
    public static final String DEFAULT_PREFIX = "O-";

    private final String prefix;
    private long next;

    /**
     * Creates a generator that starts at {@code O-1}.
     */
    public SequentialOrderIdGenerator() {
        this(DEFAULT_PREFIX, 1);
    }

    /**
     * @param prefix the text before the number, not blank
     * @param start  the first number, at least 1
     * @throws InvalidOrderException if the prefix is blank or the start is less than 1
     */
    public SequentialOrderIdGenerator(String prefix, long start) {
        if (prefix == null || prefix.isBlank()) {
            throw new InvalidOrderException("Order id prefix must not be blank");
        }
        if (start < 1) {
            throw new InvalidOrderException("Order id counter must start at 1 or more, but was " + start);
        }
        this.prefix = prefix;
        this.next = start;
    }

    @Override
    public String nextId() {
        return prefix + next++;
    }
}
