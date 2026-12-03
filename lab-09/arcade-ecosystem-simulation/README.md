# Arcade Ecosystem Simulation

Lab 09, step 14.  Carrots, rabbits and wolves on an 800 × 600 field: rabbits
eat the carrots they bump into and breed when they do, wolves eat the rabbits
they bump into and breed when they do, each species breeds by a logistic
factor with its own carrying capacity, and both animals die of old age.  Two
graphs beside the field plot the rabbit and wolf populations, so you can tune
the parameters until this agent-based run tracks the smooth curves of the
multispecies model.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-09/arcade-ecosystem-simulation/`).

## Build and run

```bash
mvn package
java -jar target/arcade-ecosystem-simulation.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

Type the initial rabbits and wolves, the carrot maximum and the refill
interval (in 50 ms ticks), then press Play.  Pause/Resume and Back to Setup
are above the field.

## Running the tests

```bash
mvn test
```

The tests step `Ecosystem` with a seeded `java.util.Random` and no window:
starting counts, the same seed replaying the same run, rabbits dying at tick
501 and wolves at 601, carrots refilled on the interval, wolves eating rabbits,
no offspring at or above either carrying capacity, and nobody leaving the
field.  A passing run ends with
`Tests run: 19, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

## Project layout

```
pom.xml                                   Maven build; artifactId arcade-ecosystem-simulation
src/main/java/com/example/arcadeeco/
  ArcadeEcosystemSimulation.java          the window: main() and the two cards
  model/                                  no Swing: Carrot, Rabbit, Wolf (move, age, intersects),
                                          Ecosystem (the rules: refill, move, eat, breed by each
                                          logistic factor; takes a Random so a seed replays a run)
  gui/                                    SetupPanel (the form), SimulationContainer (timer, buttons),
                                          SimulationArea (owns and paints the Ecosystem), GraphPanel
src/test/java/com/example/arcadeeco/model/   JUnit 5 tests of the model
```

For step 14: the four knobs — `rabbitCarryingCapacity`, `wolfCarryingCapacity`,
`rabbitFecundity`, `wolfFecundity` — and the two logistic-factor lines are in
`src/main/java/com/example/arcadeeco/model/Ecosystem.java`; speeds and
lifespans are in `Rabbit.java` and `Wolf.java`.  Rebuild with `mvn package`
after editing.
