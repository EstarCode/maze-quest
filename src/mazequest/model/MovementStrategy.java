package mazequest.model;

/** Ghost movement strategy interface (Dependency Inversion). */
public interface MovementStrategy {
    Position nextPosition(Ghost ghost, Maze maze, Player player);
}
