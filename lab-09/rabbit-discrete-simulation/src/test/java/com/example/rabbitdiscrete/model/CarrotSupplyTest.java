package com.example.rabbitdiscrete.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The carrot budget: exactly {@code count} carrots can be taken, then none. */
class CarrotSupplyTest {

    @Test
    void handsOutExactlyAsManyCarrotsAsItWasGiven() {
        CarrotSupply supply = new CarrotSupply(3);
        assertEquals(3, supply.getAvailableCarrots());
        assertTrue(supply.takeCarrot());
        assertTrue(supply.takeCarrot());
        assertTrue(supply.takeCarrot());
        assertFalse(supply.takeCarrot(), "the fourth taker goes hungry");
        assertFalse(supply.takeCarrot(), "and so does everyone after");
        assertEquals(0, supply.getAvailableCarrots());
    }

    @Test
    void anEmptySupplyNeverHandsOutACarrot() {
        CarrotSupply supply = new CarrotSupply(0);
        assertFalse(supply.takeCarrot());
        assertEquals(0, supply.getAvailableCarrots());
    }
}
