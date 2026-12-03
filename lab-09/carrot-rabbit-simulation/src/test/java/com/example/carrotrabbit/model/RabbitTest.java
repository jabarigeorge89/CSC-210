package com.example.carrotrabbit.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** One rabbit on its own: constant speed, walls, ageing and the carrot-overlap test. */
class RabbitTest {

    @Test
    void movesExactlyTwoPixelsPerTickAwayFromTheWalls() {
        Rabbit r = new Rabbit(400, 300, new Random(7));
        for (int i = 0; i < 20; i++) {
            double x0 = r.getX(), y0 = r.getY();
            r.move(800, 600);
            assertEquals(2.0, Math.hypot(r.getX() - x0, r.getY() - y0), 1e-9, "speed is 2.0 even after a wobble");
        }
    }

    @Test
    void bouncesOffTheWallsAndStaysInsideATinyWorld() {
        Rabbit r = new Rabbit(0, 0, new Random(3));
        for (int i = 0; i < 200; i++) {
            r.move(16, 16);                           // one pixel of room in each direction
            assertTrue(r.getX() >= 0 && r.getX() <= 1, "x " + r.getX());
            assertTrue(r.getY() >= 0 && r.getY() <= 1, "y " + r.getY());
        }
    }

    @Test
    void isPastItsLifespanOnlyAfterFiveHundredTicks() {
        Rabbit r = new Rabbit(0, 0, new Random(1));
        for (int i = 0; i < 500; i++) r.ageOneTick();
        assertFalse(r.isPastLifespan(), "age 500 is still alive");
        r.ageOneTick();
        assertTrue(r.isPastLifespan(), "age 501 is past the lifespan");
    }

    @Test
    void overlappingCarrotsIntersectButSharedEdgesDoNot() {
        Rabbit r = new Rabbit(0.9, 0.9, new Random(1));   // truncates to (0, 0), 15 × 15
        assertTrue(r.intersects(new Carrot(14, 14)), "one pixel of overlap in each direction");
        assertTrue(r.intersects(new Carrot(-9, -9)), "carrot reaching one pixel in from the corner");
        assertFalse(r.intersects(new Carrot(15, 0)), "touching along the right edge");
        assertFalse(r.intersects(new Carrot(0, 15)), "touching along the bottom edge");
        assertFalse(r.intersects(new Carrot(-10, -10)), "touching at the top-left corner");
        assertEquals(15, r.getSize());
    }
}
