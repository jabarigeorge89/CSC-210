package com.example.arcadeeco.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** One wolf on its own: faster than a rabbit, longer-lived, and the rabbit-overlap test. */
class WolfTest {

    @Test
    void movesExactlyThreePixelsPerTickAwayFromTheWalls() {
        Wolf w = new Wolf(400, 300, new Random(7));
        for (int i = 0; i < 20; i++) {
            double x0 = w.getX(), y0 = w.getY();
            w.move(800, 600);
            assertEquals(3.0, Math.hypot(w.getX() - x0, w.getY() - y0), 1e-9, "speed is 3.0 even after a wobble");
        }
    }

    @Test
    void bouncesOffTheWallsAndStaysInsideATinyWorld() {
        Wolf w = new Wolf(0, 0, new Random(3));
        for (int i = 0; i < 200; i++) {
            w.move(21, 21);                           // one pixel of room in each direction
            assertTrue(w.getX() >= 0 && w.getX() <= 1, "x " + w.getX());
            assertTrue(w.getY() >= 0 && w.getY() <= 1, "y " + w.getY());
        }
    }

    @Test
    void isPastItsLifespanOnlyAfterSixHundredTicks() {
        Wolf w = new Wolf(0, 0, new Random(1));
        for (int i = 0; i < 600; i++) w.ageOneTick();
        assertFalse(w.isPastLifespan(), "age 600 is still alive");
        w.ageOneTick();
        assertTrue(w.isPastLifespan(), "age 601 is past the lifespan");
    }

    @Test
    void overlappingRabbitsIntersectButSharedEdgesDoNot() {
        Wolf w = new Wolf(0.5, 0.5, new Random(1));       // truncates to (0, 0), 20 × 20
        Random rnd = new Random(2);
        assertTrue(w.intersects(new Rabbit(19.9, 0, rnd)), "rabbit truncates to x = 19, one pixel inside");
        assertTrue(w.intersects(new Rabbit(-14, -14, rnd)), "rabbit reaching one pixel in from the corner");
        assertFalse(w.intersects(new Rabbit(20, 0, rnd)), "touching along the right edge");
        assertFalse(w.intersects(new Rabbit(0, 20, rnd)), "touching along the bottom edge");
        assertFalse(w.intersects(new Rabbit(-15, -15, rnd)), "touching at the top-left corner");
        assertEquals(20, w.getSize());
    }
}
