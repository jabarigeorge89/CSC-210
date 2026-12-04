package com.example.arcadegame;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EcosystemTest {

    @Test
    void rabbitBouncesOffWall() {
        Rabbit rabbit = new Rabbit(780, 100);
        rabbit.dx = 2;
        rabbit.dy = 0;
        rabbit.move(800, 600);

        assertEquals(-2, rabbit.dx);
        assertEquals(780, rabbit.x);
    }

    @Test
    void fungusEatsWolf() {
        Ecosystem ecosystem = new Ecosystem();
        ecosystem.wolf = new Wolf(200, 200);
        ecosystem.checkCollisions();

        assertNull(ecosystem.wolf);
    }

    @Test
    void fungusEatsCarrot() {
        Ecosystem ecosystem = new Ecosystem();
        ecosystem.rabbits.clear();
        ecosystem.carrots.add(new Carrot(200, 200));
        ecosystem.checkCollisions();

        assertTrue(ecosystem.carrots.isEmpty());
    }

    @Test
    void fungusDoesNotEatDistantWolf() {
        Ecosystem ecosystem = new Ecosystem();
        ecosystem.wolf = new Wolf(500, 500);
        ecosystem.checkCollisions();

        assertNotNull(ecosystem.wolf);
    }
}
