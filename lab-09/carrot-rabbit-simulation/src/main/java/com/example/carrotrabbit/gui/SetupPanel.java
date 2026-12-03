package com.example.carrotrabbit.gui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The first card of the window: three text fields (initial rabbits, carrot
 * maximum, carrot refill interval in ticks) and a Play button.  The panel only
 * validates the three numbers and hands them to its {@link PlayListener}; it
 * never touches the simulation, which keeps the window in charge of building
 * the simulation card and switching to it.
 */
public class SetupPanel extends JPanel {

    /** Receives the three validated numbers when Play is pressed. */
    @FunctionalInterface
    public interface PlayListener {
        /**
         * Starts a run with the numbers typed into the form.
         *
         * @param initialRabbits       how many rabbits to scatter at the start
         * @param carrotMax            how many carrots each refill scatters
         * @param carrotRefillInterval ticks between carrot refills
         */
        void play(int initialRabbits, int carrotMax, int carrotRefillInterval);
    }

    /** "Initial Rabbits". */
    private final JTextField rabbitField;
    /** "Carrot Maximum". */
    private final JTextField carrotMaxField;
    /** "Carrot Refill Interval", in ticks. */
    private final JTextField carrotIntervalField;
    /** Validates the three fields and calls the listener. */
    private final JButton playButton;

    /**
     * Lays out the form with the lab's defaults (5 rabbits, 20 carrots, refill
     * every 500 ticks) and wires Play to the listener.  Non-integer input shows
     * an error dialog and leaves the listener uncalled.
     *
     * @param listener what to do with the three numbers when Play is pressed
     */
    public SetupPanel(PlayListener listener) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Ecosystem Simulation Setup", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Initial Rabbits:"), gbc);
        rabbitField = new JTextField("5", 10);
        gbc.gridx = 1;
        add(rabbitField, gbc);

        // Rows are now consecutive — no gap between rabbits and carrot max.
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Carrot Maximum:"), gbc);
        carrotMaxField = new JTextField("20", 10);
        gbc.gridx = 1;
        add(carrotMaxField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Carrot Refill Interval (ticks):"), gbc);
        carrotIntervalField = new JTextField("500", 10);
        gbc.gridx = 1;
        add(carrotIntervalField, gbc);

        playButton = new JButton("Play");
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        add(playButton, gbc);

        playButton.addActionListener(e -> {
            int initialRabbits, carrotMax, carrotRefillInterval;
            try {
                initialRabbits = Integer.parseInt(rabbitField.getText());
                carrotMax = Integer.parseInt(carrotMaxField.getText());
                carrotRefillInterval = Integer.parseInt(carrotIntervalField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(SetupPanel.this,
                        "Please enter valid integer values.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            listener.play(initialRabbits, carrotMax, carrotRefillInterval);
        });
    }
}
