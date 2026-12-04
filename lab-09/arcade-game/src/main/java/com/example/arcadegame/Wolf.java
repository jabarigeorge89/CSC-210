package com.example.arcadegame;

public class Wolf {

    int x, y;
    int size = 30;
    int speed = 5;

    public Wolf(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void move(InputHandler input, int width, int height) {

        if (input.up) y -= speed;
        if (input.down) y += speed;
        if (input.left) x -= speed;
        if (input.right) x += speed;

        x = Math.max(0, Math.min(width - size, x));
        y = Math.max(0, Math.min(height - size, y));
    }
}