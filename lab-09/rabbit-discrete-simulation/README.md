# Rabbit Discrete Simulation

Lab 09, step 3.  A rabbit population that changes in whole generations: each
generation every rabbit forages for one carrot from a fixed supply, burns half
a unit of energy, dies if it has none left, and pairs off to breed if it has
two or more.  The window plots the population generation by generation and
lets you play, step or reset the run, change its speed, and export the numbers
as CSV or the graph as PNG — so you can hold it next to the continuous model
and see where the two agree and where they diverge.

## Requirements

JDK 17 or later and Maven.  Run every command from this directory
(`labs/lab-09/rabbit-discrete-simulation/`).

## Build and run

```bash
mvn package
java -jar target/rabbit-discrete-simulation.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

Set the initial population and the carrots per generation, press Reset to
apply them, then Play (or Step).  The slider's right end is fast.

## Running the tests

```bash
mvn test
```

The tests run `Ecosystem` with a seeded `java.util.Random` and no window: the
energy rules of one rabbit, the carrot budget, starvation in two generations
without carrots, the exact 50 → 75 → 112 growth sequence with unlimited
carrots, the same seed replaying the same run, and a 300-generation run that
neither dies out nor explodes.  A passing run ends with
`Tests run: 13, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

## Project layout

```
pom.xml                                   Maven build; artifactId rabbit-discrete-simulation
src/main/java/com/example/rabbitdiscrete/
  RabbitDiscreteSimulationGUI.java        the window: main(), the controls, the timer, CSV/PNG export
  model/                                  no Swing: Rabbit (energy rules), CarrotSupply (the budget),
                                          Ecosystem (one generation; takes a Random so a seed replays a run)
  gui/                                    GraphPanel (the plot; keeps the population history)
src/test/java/com/example/rabbitdiscrete/model/   JUnit 5 tests of the model
```
