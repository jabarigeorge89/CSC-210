package com.example.arcadegame;

import java.util.Random;

public class Rabbit {

    int x, y;
    int size = 20;
    int dx, dy;

    private static final Random rand = new Random();

    public Rabbit(int x, int y) {
        this.x = x;
        this.y = y;

        do {
            dx = rand.nextInt(5) - 2;
            dy = rand.nextInt(5) - 2;
        } while (dx == 0 && dy == 0);
    }

    public void move(int width, int height) {
        x += dx;
        y += dy;

        if (x < 0 || x > width - size) {
            dx = -dx;
            x = Math.max(0, Math.min(width - size, x));
        }

        if (y < 0 || y > height - size) {
            dy = -dy;
            y = Math.max(0, Math.min(height - size, y));
        }
    }
}