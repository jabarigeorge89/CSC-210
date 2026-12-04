package com.example.arcadegame;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URI;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class ArcadeGame extends JPanel implements ActionListener {

    private final Ecosystem ecosystem = new Ecosystem();
    private final InputHandler input = new InputHandler();
    private final Random rand = new Random();

    private BufferedImage wolfSheet;
    private BufferedImage rabbitSheet;

    private int currentFrame = 0;
    private int ticks = 0;

    private final Timer timer;
    private Thread spawner;
    private volatile boolean running = true;

    public ArcadeGame() {

        setPreferredSize(new Dimension(
            Ecosystem.WIDTH, Ecosystem.HEIGHT
        ));

        setBackground(new Color(0, 150, 0));

        addKeyListener(input);
        setFocusable(true);

        try {
            wolfSheet = ImageIO.read(
                getClass().getResource("/wolfSheet.png")
            );

            rabbitSheet = ImageIO.read(
                getClass().getResource("/rabbitSheet.png")
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                "Could not load sprite sheets", e
            );
        }

        timer = new Timer(30, this);
        timer.start();

        startSpawner();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        ecosystem.update(input);

        ticks++;

        if (ticks % 4 == 0) {
            currentFrame = (currentFrame + 1) % 4;
        }

        repaint();
    }

    private void drawSprite(Graphics g, BufferedImage sheet,
                            int x, int y, int size) {

        int sx = currentFrame * 64;

        g.drawImage(
            sheet,
            x, y, x + size, y + size,
            sx, 0, sx + 64, 64,
            null
        );
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Wolf wolf = ecosystem.wolf;

        if (wolf != null) {
            drawSprite(g, wolfSheet,
                       wolf.x, wolf.y, wolf.size);
        }

        for (Rabbit r : ecosystem.rabbits) {
            drawSprite(g, rabbitSheet,
                       r.x, r.y, r.size);
        }

        g.setColor(Color.ORANGE);

        for (Carrot c : ecosystem.carrots) {
            g.fillRect(c.x, c.y, c.size, c.size);
        }

        Fungus f = ecosystem.fungus;

        g.setColor(new Color(130, 50, 180));
        g.fillOval(f.x, f.y, f.size, f.size);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));

        g.drawString("Score: " + ecosystem.score, 10, 20);
        g.drawString("Rabbits: " + ecosystem.rabbits.size(), 10, 40);
        g.drawString("Carrots: " + ecosystem.carrots.size(), 10, 60);
        g.drawString("Fungus: 1", 10, 80);

        if (wolf == null) {
            g.setColor(Color.RED);
            g.setFont(new Font("SansSerif", Font.BOLD, 26));

            g.drawString("Game Over! Fungus ate the wolf.",
                         170, 300);
        }
    }

    private void startSpawner() {

        spawner = new Thread(() -> {

            while (running) {

                int x, y;

                try {
                    HttpURLConnection conn =
                        (HttpURLConnection) URI.create(
                            "https://www.random.org/cgi-bin/randbyte?nbytes=4&format=h"
                        ).toURL().openConnection();

                    conn.setConnectTimeout(3000);
                    conn.setReadTimeout(3000);

                    try (BufferedReader reader =
                        new BufferedReader(
                            new InputStreamReader(conn.getInputStream())
                        )) {

                        int[] pos = Ecosystem.spawnPosition(
                            reader.readLine(),
                            Ecosystem.WIDTH,
                            Ecosystem.HEIGHT
                        );

                        x = pos[0];
                        y = pos[1];

                    } finally {
                        conn.disconnect();
                    }

                } catch (Exception e) {

                    x = rand.nextInt(Ecosystem.WIDTH - 10);
                    y = rand.nextInt(Ecosystem.HEIGHT - 10);
                }

                final int fx = x;
                final int fy = y;

                SwingUtilities.invokeLater(() -> {
                    if (running) {
                        ecosystem.addCarrot(fx, fy);
                    }
                });

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });

        spawner.setDaemon(true);
        spawner.start();
    }

    public void stopSpawner() {
        running = false;
        timer.stop();

        if (spawner != null) {
            spawner.interrupt();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Wolf vs. Rabbits");
            ArcadeGame game = new ArcadeGame();

            frame.add(game);
            frame.pack();

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    game.stopSpawner();
                }
            });

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            game.requestFocusInWindow();
        });
    }
}