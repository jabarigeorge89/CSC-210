package com.example.arcadegame;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Ecosystem {

    static final int WIDTH = 800;
    static final int HEIGHT = 600;
    static final int MAX_CARROTS = 30;

    Wolf wolf;
    Fungus fungus;

    List<Rabbit> rabbits = new ArrayList<>();
    List<Carrot> carrots = new ArrayList<>();

    Random rand = new Random();
    int score = 0;

    public Ecosystem() {

        wolf = new Wolf(WIDTH / 2, HEIGHT / 2);
        fungus = new Fungus(200, 200);

        for (int i = 0; i < 5; i++) {
            rabbits.add(new Rabbit(
                rand.nextInt(WIDTH - 20),
                rand.nextInt(HEIGHT - 20)
            ));
        }
    }

    public void update(InputHandler input) {

        if (wolf != null) {
            wolf.move(input, WIDTH, HEIGHT);
        }

        for (Rabbit r : rabbits) {
            r.move(WIDTH, HEIGHT);
        }

        checkCollisions();
    }

    public void addCarrot(int x, int y) {
        if (carrots.size() < MAX_CARROTS) {
            carrots.add(new Carrot(x, y));
        }
    }

    void checkCollisions() {

        // Fungus eats the wolf.
        if (fungus.eatsWolf(wolf)) {
            wolf = null;
        }

        // Fungus eats carrots.
        carrots.removeIf(fungus::eatsCarrot);

        // Wolf eats rabbits.
        if (wolf != null) {
            Iterator<Rabbit> rit = rabbits.iterator();

            while (rit.hasNext()) {
                Rabbit r = rit.next();

                if (collides(wolf.x, wolf.y, wolf.size,
                             r.x, r.y, r.size)) {
                    rit.remove();
                    score++;
                }
            }
        }

        // Rabbits eat carrots and reproduce.
        List<Rabbit> newRabbits = new ArrayList<>();
        Iterator<Carrot> cit = carrots.iterator();

        while (cit.hasNext()) {
            Carrot c = cit.next();

            for (Rabbit r : rabbits) {
                if (collides(r.x, r.y, r.size,
                             c.x, c.y, c.size)) {

                    newRabbits.add(new Rabbit(
                        r.x + 10, r.y + 10
                    ));

                    cit.remove();
                    break;
                }
            }
        }

        rabbits.addAll(newRabbits);
    }

    static boolean collides(int x1, int y1, int s1,
                            int x2, int y2, int s2) {

        return new Rectangle(x1, y1, s1, s1)
            .intersects(new Rectangle(x2, y2, s2, s2));
    }

    static int[] spawnPosition(String hexLine,
                               int width, int height) {

        String hex = hexLine.replaceAll("\\s+", "");

        int x = Integer.parseInt(hex.substring(0, 4), 16)
                % (width - 10);

        int y = Integer.parseInt(hex.substring(4, 8), 16)
                % (height - 10);

        return new int[] {x, y};
    }
}