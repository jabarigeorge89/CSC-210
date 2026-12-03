/**
 * The world and its rules, with no Swing in it.
 *
 * <p>{@link com.example.arcadeeco.model.Ecosystem} owns the lists of
 * {@link com.example.arcadeeco.model.Carrot}s,
 * {@link com.example.arcadeeco.model.Rabbit}s and
 * {@link com.example.arcadeeco.model.Wolf}s and applies the rules once per
 * call to {@code update(tick)}: refill the carrots on the interval, move and
 * age every animal, let a rabbit that touches a carrot eat it and breed by its
 * logistic factor, then let a wolf that touches a rabbit eat it and breed by
 * its own.  Every random choice comes from the {@code java.util.Random}
 * passed to the constructor, so a seeded ecosystem replays the same run —
 * that is what the tests in {@code src/test/java} rely on; the GUI passes
 * {@code new Random()}.
 */
package com.example.arcadeeco.model;
