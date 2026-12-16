package mazequest.model;

/**
 * Decides the cell that a ghost wants to move to. The interface belongs to the
 * model package, so that Ghost depends on an abstraction in its own package and
 * the strategy package depends on the model, never the other way round.
 */
public interface MovementStrategy {
    /**
     * Determines the next position for the ghost to move to.
     * 
     * @param ghost the ghost that is moving (must not be null)
     * @param maze the maze layout (must not be null)
     * @param player the player being pursued or avoided (must not be null)
     * @return the next position (never null; returns current position if no move is possible)
     * @throws NullPointerException if any parameter is null
     */
    Position nextPosition(Ghost ghost, Maze maze, Player player);
}
