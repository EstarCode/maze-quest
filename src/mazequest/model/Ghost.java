package mazequest.model;

import java.util.Objects;

/** Ghost entity with pluggable movement strategy. */
public class Ghost extends GameEntity {
    private MovementStrategy strategy;

    public Ghost(Position position, MovementStrategy strategy) {
        super(position);
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    // Moves ghost to next position determined by its strategy.
    public void move(Maze maze, Player player) {
        Position next = strategy.nextPosition(this, maze, player);
        tryMoveTo(next, maze);
    }

    // Changes ghost movement strategy at runtime.
    public void setStrategy(MovementStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    @Override
    public char getSymbol() { return 'G'; }
}
