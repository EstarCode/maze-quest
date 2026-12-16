# MazeQuest (logic and console version, no graphics)

Packages: model, strategy, level, controller (rules), console (text front end).
Tests: test/mazequest (40 JUnit 4 tests: model, level, game rules, random-play invariants, solvability), plus Simulation (1,000 games).

Requires JDK 17 or later. JUnit 4.13.2 and Hamcrest 1.3 jars are needed only for the tests.

## Compile
    mkdir -p out
    javac -d out $(find src -name "*.java")

## Play (text mode)
    java -cp out mazequest.console.ConsoleApp resources/level1.txt
Keys: w a s d then Enter to move, r restart, q quit.

## Deterministic mode (for testing)
To play with a fixed random seed for reproducible ghost behavior, modify ConsoleApp to use:
    GameController game = new GameController(layout, 42L);

## Test
    javac -d out -cp junit-4.13.2.jar:hamcrest-core-1.3.jar $(find src test -name "*.java")
    java -cp out:junit-4.13.2.jar:hamcrest-core-1.3.jar org.junit.runner.JUnitCore mazequest.ModelTest mazequest.LevelAndGameTest mazequest.RobustnessTest mazequest.SolvabilityTest
    java -cp out mazequest.Simulation
(On Windows use ; instead of : in the classpath.)

## Layout file legend
# wall, . path, P player (exactly one), o coin (10), * gem (50).
Ghosts: C (chase), R (random), or G (alternates chase/random for backward compatibility).
The outer boundary must be walls and all rows must have the same length.

Examples:
- C: Ghost with chase strategy (follows player)
- R: Ghost with random movement strategy
- G: Ghost (legacy format, alternates chase/random based on order)
