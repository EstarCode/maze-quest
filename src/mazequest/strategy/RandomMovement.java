package mazequest.strategy;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import mazequest.model.Ghost;
import mazequest.model.Maze;
import mazequest.model.MovementStrategy;
import mazequest.model.Player;
import mazequest.model.Position;

/** Random movement selecting uniformly among walkable neighbors. */
public class RandomMovement implements MovementStrategy {
    private final Random random;

    public RandomMovement() { this(new Random()); }

    // Creates strategy with specified Random for deterministic testing.
    public RandomMovement(Random random) { 
        this.random = Objects.requireNonNull(random, "random"); 
    }

    // Selects random walkable neighbor or stays in place if none exist.
    @Override
    public Position nextPosition(Ghost ghost, Maze maze, Player player) {
        List<Position> options = maze.getWalkableNeighbors(ghost.getPosition());
        if (options.isEmpty()) return ghost.getPosition();
        return options.get(random.nextInt(options.size()));
    }
}
