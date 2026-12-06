package com.restaurant.order;

import com.restaurant.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SequentialOrderIdGeneratorTest {

    @Test
    void defaultGeneratorStartsAtOne() {
        assertEquals("O-1", new SequentialOrderIdGenerator().nextId());
    }

    @Test
    void idsIncreaseByOne() {
        OrderIdGenerator generator = new SequentialOrderIdGenerator();
        generator.nextId();
        assertEquals("O-2", generator.nextId());
    }

    @Test
    void customPrefixAndStartAreUsed() {
        assertEquals("ORD-100", new SequentialOrderIdGenerator("ORD-", 100).nextId());
    }

    @Test
    void separateGeneratorsDoNotShareCounter() {
        new SequentialOrderIdGenerator().nextId();
        assertEquals("O-1", new SequentialOrderIdGenerator().nextId());
    }

    @Test
    void blankPrefixThrowsInvalidOrderException() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> new SequentialOrderIdGenerator(" ", 1));
        assertEquals("Order id prefix must not be blank", e.getMessage());
    }

    @Test
    void nullPrefixThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> new SequentialOrderIdGenerator(null, 1));
    }

    @Test
    void startBelowOneThrowsInvalidOrderException() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> new SequentialOrderIdGenerator("O-", 0));
        assertEquals("Order id counter must start at 1 or more, but was 0", e.getMessage());
    }

    @Test
    void counterCanStartAtOne() {
        assertEquals("T-1", new SequentialOrderIdGenerator("T-", 1).nextId());
    }

    @Test
    void negativeStartThrowsInvalidOrderException() {
        assertThrows(InvalidOrderException.class, () -> new SequentialOrderIdGenerator("O-", -3));
    }

    @Test
    void blankPrefixMessageExplainsTheRule() {
        InvalidOrderException e = assertThrows(InvalidOrderException.class,
                () -> new SequentialOrderIdGenerator("", 1));
        assertEquals("Order id prefix must not be blank", e.getMessage());
    }
}
