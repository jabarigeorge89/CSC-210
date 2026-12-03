/**
 * The logistic growth model, with no Swing in it.
 *
 * <p>{@link com.example.interactivelogistic.model.LogisticModel} holds the
 * three parameters the window's sliders control (r, K, x₀), integrates
 * dx/dt = r·x·(1 − x/K) with Euler's method from t = 0 to
 * {@link com.example.interactivelogistic.model.LogisticModel#T_MAX}, and
 * keeps the resulting (t, x) samples for the panel in the {@code gui}
 * package to draw.  Because nothing here needs a display, the JUnit tests in
 * {@code src/test/java} step the model headless and check that it climbs
 * toward K.
 */
package com.example.interactivelogistic.model;
