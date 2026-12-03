package com.example.rabbitdiscrete.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The energy rules of one rabbit: birth, foraging, metabolism, death and mating. */
class RabbitTest {

    @Test
    void aNewbornHasOneUnitOfEnergyAndIsNotYetWillingToMate() {
        Rabbit r = new Rabbit();
        assertEquals(1.0, r.getEnergy(), 0.0);
        assertTrue(r.isAlive());
        assertFalse(r.isWillingToMate());
    }

    @Test
    void foragingTakesOneCarrotAndIsWorthOneUnit() {
        Rabbit r = new Rabbit();
        CarrotSupply supply = new CarrotSupply(1);
        r.forage(supply);
        assertEquals(2.0, r.getEnergy(), 0.0);
        assertEquals(0, supply.getAvailableCarrots());
        assertTrue(r.isWillingToMate(), "2.0 is the mating threshold");
        r.forage(supply);                                  // the supply is empty now
        assertEquals(2.0, r.getEnergy(), 0.0, "nothing to eat, nothing gained");
    }

    @Test
    void metabolismCostsHalfAUnitAndTwoHungryGenerationsAreFatal() {
        Rabbit r = new Rabbit();
        r.metabolize();
        assertEquals(0.5, r.getEnergy(), 0.0);
        assertTrue(r.isAlive());
        r.metabolize();
        assertEquals(0.0, r.getEnergy(), 0.0);
        assertFalse(r.isAlive(), "energy must be strictly positive to live");
    }

    @Test
    void twoWillingRabbitsEachPayOneUnitForANewborn() {
        Rabbit a = new Rabbit(), b = new Rabbit();
        CarrotSupply supply = new CarrotSupply(2);
        a.forage(supply);
        b.forage(supply);
        Rabbit child = a.mateWith(b);
        assertNotNull(child);
        assertEquals(1.0, child.getEnergy(), 0.0, "the newborn starts at 1.0");
        assertEquals(1.0, a.getEnergy(), 0.0);
        assertEquals(1.0, b.getEnergy(), 0.0);
    }

    @Test
    void anUnwillingPartnerMeansNoLitterAndNoCost() {
        Rabbit willing = new Rabbit(), hungry = new Rabbit();
        willing.forage(new CarrotSupply(1));
        assertNull(willing.mateWith(hungry));
        assertNull(hungry.mateWith(willing));
        assertEquals(2.0, willing.getEnergy(), 0.0);
        assertEquals(1.0, hungry.getEnergy(), 0.0);
    }
}
