# Carrot–Rabbit Simulation

Lab 09, steps 12 and 13.  Rabbits wander an 800 × 600 field, eat the carrots
they bump into and breed when they do; the carrots are refilled every so many
ticks.  The graph beside the field plots the rabbit population tick by tick,
so you can watch an agent-based model trace out the logistic curve the lab's
equations predict — and, after the step-13 edit, watch it stop doing so.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-09/carrot-rabbit-simulation/`).

## Build and run

```bash
mvn package
java -jar target/carrot-rabbit-simulation.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

Type the initial number of rabbits, the carrot maximum and the refill interval
(in 50 ms ticks), then press Play.  Pause/Resume and Back to Setup are above
the field.

## Running the tests

```bash
mvn test
```

The tests step `Ecosystem` with a seeded `java.util.Random` and no window:
starting counts, the same seed replaying the same run, rabbits dying at tick
501, carrots refilled on the interval, no offspring above the carrying
capacity, and nobody leaving the field.  A passing run ends with
`Tests run: 14, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

## Project layout

```
pom.xml                                   Maven build; artifactId carrot-rabbit-simulation
src/main/java/com/example/carrotrabbit/
  CarrotRabbitSimulation.java             the window: main() and the two cards
  model/                                  no Swing: Carrot, Rabbit (move, age, intersects),
                                          Ecosystem (the rules: refill, move, eat, breed by the
                                          logistic factor; takes a Random so a seed replays a run)
  gui/                                    SetupPanel (the form), SimulationContainer (timer, buttons),
                                          SimulationArea (owns and paints the Ecosystem), GraphPanel
src/test/java/com/example/carrotrabbit/model/   JUnit 5 tests of the model
```

For step 13: `rabbitCarryingCapacity`, `rabbitFecundity` and the
`logisticFactor` line are in `src/main/java/com/example/carrotrabbit/model/Ecosystem.java`.
The `maxPop` in `gui/GraphPanel.java` is only axis scaling.  Rebuild with
`mvn package` after editing.
