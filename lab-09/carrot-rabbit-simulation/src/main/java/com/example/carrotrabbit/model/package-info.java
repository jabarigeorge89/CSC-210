/**
 * The world and its rules, with no Swing in it.
 *
 * <p>{@link com.example.carrotrabbit.model.Ecosystem} owns the lists of
 * {@link com.example.carrotrabbit.model.Carrot}s and
 * {@link com.example.carrotrabbit.model.Rabbit}s and applies the rules once
 * per call to {@code update(tick)}: refill the carrots on the interval, move
 * and age every rabbit, let a rabbit that touches a carrot eat it and breed
 * by the logistic factor.  Every random choice comes from the
 * {@code java.util.Random} passed to the constructor, so a seeded ecosystem
 * replays the same run — that is what the tests in {@code src/test/java}
 * rely on; the GUI passes {@code new Random()}.
 */
package com.example.carrotrabbit.model;
