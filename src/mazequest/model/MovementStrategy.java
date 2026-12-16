package mazequest.model;

/** Ghost movement strategy interface applying Dependency Inversion Principle. */
public interface MovementStrategy {
    // Determines next position for ghost to move to based on strategy.
    Position nextPosition(Ghost ghost, Maze maze, Player player);
}
