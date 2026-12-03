/**
 * The generation rules, with no Swing in them.
 *
 * <p>An {@link com.example.rabbitdiscrete.model.Ecosystem} holds a list of
 * {@link com.example.rabbitdiscrete.model.Rabbit}s and a carrot budget per
 * generation.  Each {@code simulateGeneration()} hands out a fresh
 * {@link com.example.rabbitdiscrete.model.CarrotSupply}, lets the rabbits
 * forage in random order, charges every rabbit its metabolism, removes the
 * ones with no energy left, and pairs the survivors off at random to breed.
 * The shuffles draw from a {@code java.util.Random} the ecosystem is given,
 * so a seeded ecosystem replays the same run — that is what the tests in
 * {@code src/test/java} rely on; the GUI uses the constructor that seeds
 * from the clock.
 */
package com.example.rabbitdiscrete.model;
