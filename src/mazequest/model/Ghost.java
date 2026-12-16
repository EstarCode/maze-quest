package mazequest.model;

import java.util.Objects;

/** An opponent whose movement is decided by a replaceable strategy. */
public class Ghost extends GameEntity {
    private MovementStrategy strategy;

    /**
     * Creates a new ghost with the given position and movement strategy.
     * 
     * @param position the initial position (must not be null)
     * @param strategy the movement strategy (must not be null)
     * @throws NullPointerException if position or strategy is null
     */
    public Ghost(Position position, MovementStrategy strategy) {
        super(position);
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    /**
     * Moves the ghost to the next position determined by its strategy.
     * 
     * @param maze the maze to check walkability (must not be null)
     * @param player the player for strategy decisions (must not be null)
     * @throws NullPointerException if maze or player is null
     */
    public void move(Maze maze, Player player) {
        Position next = strategy.nextPosition(this, maze, player);
        tryMoveTo(next, maze);
    }

    /**
     * Changes the ghost's movement strategy.
     * 
     * @param strategy the new strategy (must not be null)
     * @throws NullPointerException if strategy is null
     */
    public void setStrategy(MovementStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    @Override
    public char getSymbol() { return 'G'; }
}
