# Interactive Logistic Growth

Lab 09, step 2.  A window with three sliders — growth rate r, carrying
capacity K and starting population x₀ — above a graph of the continuous
logistic model dx/dt = r·x·(1 − x/K), integrated with Euler's method.  Move a
slider and the curve redraws at once, so you can work through step 2's
questions (is it ever chaotic? does it always settle at K? can it collapse or
explode?) without editing and recompiling `sketches/ContinuousLogisticGrowth.java`.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-09/interactive-logistic-growth/`).

## Build and run

```bash
mvn package
java -jar target/interactive-logistic-growth.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

## Running the tests

```bash
mvn test
```

The tests in `src/test/java` step `LogisticModel` with no window: one Euler
step from the defaults is the hand-computed 0.1045, the default curve climbs
monotonically to within a millionth of K by t = 20, a start above K falls
back down to K, r = 0 stays flat, doubling r halves the time to reach 90 % of
K (step 88 → step 44), and a step can never leave a population negative.  A
passing run ends with:

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Project layout

```
pom.xml                                          Maven build; artifactId interactive-logistic-growth
src/main/java/com/example/interactivelogistic/
  InteractiveLogisticGrowth.java                 the window: three sliders under the graph
  model/LogisticModel.java                       the equation, no Swing: eulerStep(), simulate(),
                                                 the (t, x) series, r/K/x₀ setters
  gui/LogisticPanel.java                         paints the curve, axes, grid and the dashed K line
src/test/java/com/example/interactivelogistic/model/   JUnit 5 tests of the model
```

No data files.
