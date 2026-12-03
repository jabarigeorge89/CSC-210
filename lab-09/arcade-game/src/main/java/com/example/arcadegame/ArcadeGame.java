package com.example.arcadegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

/**
 * ArcadeGame — Wolf vs. Rabbits, the one-file game you refactor in step 15.
 *
 * <p>You steer the dark-grey wolf with the arrow keys.  Five white rabbits
 * bounce around the 800×600 field; every two seconds a {@link CarrotSpawner}
 * thread drops an orange carrot at a position taken from random.org (or from
 * {@link java.util.Random} when there is no network).  A rabbit that touches
 * a carrot eats it and produces a new rabbit next to itself; the wolf scores
 * a point for every rabbit it catches.  The HUD in the corner shows the
 * score and the two population counts.
 *
 * <p>Everything is in this one class on purpose: the panel is also the
 * {@link ActionListener} that the 30 ms {@link javax.swing.Timer} ticks, the
 * {@link KeyListener} that reads the arrow keys, and the owner of the
 * {@link Wolf}, {@link Rabbit} and {@link Carrot} inner classes and of the
 * game rules in {@code checkCollisions()}.  <strong>Step 15 of Lab 09 asks
 * you to take it apart</strong> into {@code InputHandler}, {@code Wolf},
 * {@code Carrot}, {@code Rabbit} and {@code Ecosystem}, each in its own file
 * in this package, then to add a {@code Fungus} and sprite sheets — see the
 * README.  The two static helpers {@link #collides} and
 * {@link #spawnPosition} are the parts with no window in them; the tests in
 * {@code src/test/java} exercise those, and should move with them.
 */
@SuppressWarnings("serial")
public class ArcadeGame extends JPanel implements ActionListener, KeyListener {

    /** Field size in pixels: the panel's preferred size and the bounds every creature stays inside. */
    private final int WIDTH = 800, HEIGHT = 600;
    /** The spawner adds no carrot while this many are on the field. */
    private static final int MAX_CARROTS = 30;

    /** The player. */
    private Wolf wolf;
    /** Every living rabbit: the wolf removes from this list, eaten carrots add to it. */
    private java.util.List<Rabbit> rabbits;
    /** Every uneaten carrot: the spawner thread adds, rabbits remove. */
    private java.util.List<Carrot> carrots;

    /** Fires {@link #actionPerformed} every 30 ms — the game loop. */
    private javax.swing.Timer timer;

    /** Which arrow keys are held down right now. */
    private boolean up, down, left, right;

    /** Shared Random instance — avoids creating a new Random per Rabbit/loop iteration. */
    private final Random rand = new Random();

    /** Rabbits caught so far. */
    private int score = 0;

    /** Reference held so the window-close listener can stop the spawner cleanly. */
    private CarrotSpawner spawner;

    /**
     * Builds the field: a green 800×600 panel, the wolf in the centre, five
     * rabbits at random positions, the 30 ms game-tick timer, keyboard focus,
     * and the carrot-spawning thread.
     */
    public ArcadeGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(0, 150, 0));

        wolf = new Wolf(WIDTH / 2, HEIGHT / 2);
        rabbits = new ArrayList<>();
        carrots = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            rabbits.add(new Rabbit(rand.nextInt(WIDTH), rand.nextInt(HEIGHT)));
        }

        timer = new javax.swing.Timer(30, this);
        timer.start();

        addKeyListener(this);
        setFocusable(true);
        requestFocusInWindow();

        spawner = new CarrotSpawner();
        spawner.start();
    }

    /** Stops the carrot spawner — called by the window-close listener. */
    public void stopSpawner() {
        spawner.stopRunning();
    }

    /**
     * One game tick, every 30 ms: move the wolf by the keys held down, move
     * every rabbit, apply the eating rules, redraw.
     *
     * @param e the timer event (unused)
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        updateWolf();
        updateRabbits();
        checkCollisions();
        repaint();
    }

    /** Moves the wolf 5 px per held arrow key and clamps it inside the field. */
    private void updateWolf() {
        int speed = 5;
        if (up)    wolf.y -= speed;
        if (down)  wolf.y += speed;
        if (left)  wolf.x -= speed;
        if (right) wolf.x += speed;
        wolf.x = Math.max(0, Math.min(WIDTH  - wolf.size, wolf.x));
        wolf.y = Math.max(0, Math.min(HEIGHT - wolf.size, wolf.y));
    }

    /** Advances every rabbit one step; they bounce off the field's edges. */
    private void updateRabbits() {
        for (Rabbit r : rabbits) r.move(WIDTH, HEIGHT);
    }

    /**
     * The eating rules.  The wolf eats every rabbit it overlaps (score +1).
     * Then each carrot is checked against the rabbits: the first rabbit that
     * overlaps it eats it, and a new rabbit appears 10 px down and right of
     * the eater.  Offspring are collected in a separate list and added after
     * the loop — adding to {@code rabbits} while iterating over it would
     * throw a {@link ConcurrentModificationException}.
     */
    private void checkCollisions() {
        // Wolf eats rabbits.
        Iterator<Rabbit> rit = rabbits.iterator();
        while (rit.hasNext()) {
            Rabbit r = rit.next();
            if (collides(wolf.x, wolf.y, wolf.size, r.x, r.y, r.size)) {
                rit.remove();
                score++;
            }
        }

        // Rabbits eat carrots → reproduce.
        // New offspring are collected separately to avoid ConcurrentModificationException
        // (adding to rabbits while iterating over it with an enhanced for-loop would
        // invalidate the iterator and throw CME).
        java.util.List<Rabbit> newRabbits = new ArrayList<>();
        Iterator<Carrot> cit = carrots.iterator();
        while (cit.hasNext()) {
            Carrot c = cit.next();
            for (Rabbit r : rabbits) {
                if (collides(r.x, r.y, r.size, c.x, c.y, c.size)) {
                    newRabbits.add(new Rabbit(r.x + 10, r.y + 10));
                    cit.remove();
                    break;
                }
            }
        }
        rabbits.addAll(newRabbits);
    }

    /**
     * Axis-aligned square overlap test, used for every collision in the
     * game.  Squares that merely touch along an edge do not count as
     * colliding: {@link Rectangle#intersects} needs a positive overlap.
     *
     * @param x1 left edge of the first square
     * @param y1 top edge of the first square
     * @param s1 side length of the first square
     * @param x2 left edge of the second square
     * @param y2 top edge of the second square
     * @param s2 side length of the second square
     * @return true if the two squares overlap
     */
    static boolean collides(int x1, int y1, int s1, int x2, int y2, int s2) {
        return new Rectangle(x1, y1, s1, s1).intersects(new Rectangle(x2, y2, s2, s2));
    }

    /**
     * Turns one line of random.org output into a carrot position.  The
     * service is asked for four random bytes in hex and answers with them
     * separated by spaces, e.g. {@code "3a 9f 00 c4"}; the first two bytes
     * become x and the last two y, each wrapped into the field with the
     * {@code %} operator so the 10 px carrot stays fully inside it.
     *
     * @param hexLine the line read from random.org (whitespace is ignored)
     * @param width   the field's width in pixels
     * @param height  the field's height in pixels
     * @return {@code {x, y}} with 0 ≤ x &lt; width − 10 and 0 ≤ y &lt; height − 10
     * @throws NullPointerException      if the line is null (nothing was read)
     * @throws NumberFormatException     if it is not hexadecimal
     * @throws IndexOutOfBoundsException if fewer than four bytes came back
     */
    static int[] spawnPosition(String hexLine, int width, int height) {
        String hex = hexLine.replaceAll("\\s+", "");
        int x = Integer.parseInt(hex.substring(0, 4), 16) % (width  - 10);
        int y = Integer.parseInt(hex.substring(4, 8), 16) % (height - 10);
        return new int[] { x, y };
    }

    /**
     * Draws one frame: the wolf (dark-grey disc), the rabbits (white discs),
     * the carrots (orange squares) and the score/population HUD.
     *
     * @param g the panel's graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Game objects
        g.setColor(Color.DARK_GRAY);
        g.fillOval(wolf.x, wolf.y, wolf.size, wolf.size);

        g.setColor(Color.WHITE);
        for (Rabbit r : rabbits) g.fillOval(r.x, r.y, r.size, r.size);

        g.setColor(Color.ORANGE);
        for (Carrot c : carrots) g.fillRect(c.x, c.y, c.size, c.size);

        // HUD
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Score:   " + score,           10, 20);
        g.drawString("Rabbits: " + rabbits.size(),  10, 40);
        g.drawString("Carrots: " + carrots.size(),  10, 60);
    }

    /**
     * Records an arrow key going down; the wolf keeps moving while it is held.
     *
     * @param e the key event
     */
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    up    = true; break;
            case KeyEvent.VK_DOWN:  down  = true; break;
            case KeyEvent.VK_LEFT:  left  = true; break;
            case KeyEvent.VK_RIGHT: right = true; break;
        }
    }

    /**
     * Records an arrow key being released.
     *
     * @param e the key event
     */
    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    up    = false; break;
            case KeyEvent.VK_DOWN:  down  = false; break;
            case KeyEvent.VK_LEFT:  left  = false; break;
            case KeyEvent.VK_RIGHT: right = false; break;
        }
    }

    /**
     * Unused; arrow keys do not produce typed characters, but
     * {@link KeyListener} requires the method.
     *
     * @param e the key event
     */
    @Override
    public void keyTyped(KeyEvent e) {}

    // --- Game object classes ---

    /**
     * The player.  A 30 px square the arrow keys push around; the wolf has
     * no velocity of its own, {@code updateWolf()} moves it directly.
     */
    class Wolf {
        /** Top-left corner, in pixels. */
        int x, y;
        /** Side of the square the wolf is drawn as and collides with. */
        int size = 30;

        /**
         * Places the wolf.
         *
         * @param x left edge in pixels
         * @param y top edge in pixels
         */
        public Wolf(int x, int y) { this.x = x; this.y = y; }
    }

    /**
     * A prey animal: a 20 px square with a constant velocity that reflects
     * off the field's edges.  Rabbits are born with a random non-zero
     * velocity (each component −2 … 2 px per tick) drawn from the game's
     * shared {@link Random}.
     */
    class Rabbit {
        /** Top-left corner, in pixels. */
        int x, y;
        /** Side of the square the rabbit is drawn as and collides with. */
        int size = 20;
        /** Velocity in pixels per tick; a component flips sign at the edge it hits. */
        int dx, dy;

        /**
         * Places a rabbit and gives it a random velocity that is never
         * (0, 0), so every rabbit moves.
         *
         * @param x left edge in pixels
         * @param y top edge in pixels
         */
        public Rabbit(int x, int y) {
            this.x = x; this.y = y;
            // Ensure non-zero velocity so the rabbit always moves.
            do {
                dx = rand.nextInt(5) - 2;
                dy = rand.nextInt(5) - 2;
            } while (dx == 0 && dy == 0);
        }

        /**
         * One tick of motion: add the velocity, then reverse whichever
         * component carried the rabbit past an edge of the field.
         *
         * @param width  the field's width in pixels
         * @param height the field's height in pixels
         */
        public void move(int width, int height) {
            x += dx; y += dy;
            if (x < 0 || x > width  - size) dx = -dx;
            if (y < 0 || y > height - size) dy = -dy;
        }
    }

    /**
     * Food for rabbits: a 10 px square that sits where the spawner put it
     * until a rabbit overlaps it.
     */
    class Carrot {
        /** Top-left corner, in pixels. */
        int x, y;
        /** Side of the square the carrot is drawn as and collides with. */
        int size = 10;

        /**
         * Places a carrot.
         *
         * @param x left edge in pixels
         * @param y top edge in pixels
         */
        public Carrot(int x, int y) { this.x = x; this.y = y; }
    }

    // --- Carrot spawner thread ---
    // Fetches true-random coordinates from random.org; falls back to java.util.Random
    // when the network is unavailable (e.g., offline classroom environments).
    // Respects a volatile flag so the thread can be stopped cleanly on window close.

    /**
     * Background thread that adds a carrot every two seconds.  It asks
     * random.org for four truly random bytes and turns them into a position
     * with {@link ArcadeGame#spawnPosition}; if the request fails for any
     * reason (offline classroom, timeout, odd reply) it falls back to the
     * game's {@link Random}.  The carrot itself is added on the Swing thread
     * via {@link SwingUtilities#invokeLater} so the game loop never sees a
     * half-updated list, and never beyond {@code MAX_CARROTS}.  The
     * {@code volatile running} flag plus {@link Thread#interrupt()} let
     * {@link #stopRunning()} end the thread cleanly when the window closes.
     */
    class CarrotSpawner extends Thread {
        private volatile boolean running = true;

        /** Creates the spawner; nothing happens until {@link #start()} is called. */
        CarrotSpawner() {}

        /** Asks the thread to stop: clears the flag and interrupts its sleep. */
        public void stopRunning() {
            running = false;
            interrupt();
        }

        /** The spawn loop; runs until {@link #stopRunning()} is called. */
        @Override
        public void run() {
            while (running) {
                int spawnX, spawnY;
                try {
                    URL url = URI.create("https://www.random.org/cgi-bin/randbyte?nbytes=4&format=h").toURL();
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(3000);
                    conn.setReadTimeout(3000);

                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    String hex = in.readLine();
                    in.close();
                    conn.disconnect();

                    int[] pos = spawnPosition(hex, WIDTH, HEIGHT);
                    spawnX = pos[0];
                    spawnY = pos[1];
                } catch (Exception e) {
                    // Network unavailable — use local random as fallback.
                    spawnX = rand.nextInt(WIDTH  - 10);
                    spawnY = rand.nextInt(HEIGHT - 10);
                }

                final int fx = spawnX, fy = spawnY;
                SwingUtilities.invokeLater(() -> {
                    if (carrots.size() < MAX_CARROTS) {
                        carrots.add(new Carrot(fx, fy));
                    }
                });

                try { Thread.sleep(2000); } catch (InterruptedException ex) { break; }
            }
        }
    }

    /**
     * Opens the game in a "Wolf vs. Rabbits" window.  A window listener
     * stops the spawner thread when the window closes, so the JVM can exit.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        JFrame frame = new JFrame("Wolf vs. Rabbits");
        ArcadeGame game = new ArcadeGame();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Stop the spawner thread cleanly when the window is closed.
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                game.stopSpawner();
            }
        });
        frame.setVisible(true);
    }
}
