# Multispecies Simulation

Lab 09, steps 11 and 14.  Carrots, rabbits and wolves as three coupled
differential equations (see `growth-models.md`), integrated with Euler's
method and plotted against time.  Ten sliders set each species' growth rate
and carrying capacity and the four interaction coefficients a, b, c, d; "Run
Simulation" recomputes the curves, "Show Phase Plot" opens the same run as
rabbits against wolves with carrots as colour, and "Reset to Defaults" puts
every slider back.  In step 14 these curves are the prediction you try to
match with the agent-based `ArcadeEcosystemSimulation`.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-09/multispecies-simulation/`).

## Build and run

```bash
mvn package
java -jar target/multispecies-simulation.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

## Running the tests

```bash
mvn test
```

The tests in `src/test/java` run `MultispeciesModel` with no window: the
first Euler step from the defaults is the hand-computed (0.89595, 0.5045,
0.2012), no step can drive a population negative, a species at zero stays at
zero (while wolves persist without rabbits — the model's logistic wolf term,
noted in the code), and with the default sliders all three species survive
and settle to a steady state (≈ 0.647, 0.441, 1.353) by t = 50.  A passing
run ends with:

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Project layout

```
pom.xml                                        Maven build; artifactId multispecies-simulation
src/main/java/com/example/multispecies/
  MultispeciesSimulationUI.java                the window: ten sliders, three buttons, the plot
  model/MultispeciesModel.java                 the three equations, no Swing: step(), simulate(),
                                               the C/R/W series, the ten parameter setters
  gui/SimulationPanel.java                     plots the three series against time
  gui/PhasePanel.java                          plots rabbits against wolves, carrots as colour
src/test/java/com/example/multispecies/model/  JUnit 5 tests of the model
```

No data files.
