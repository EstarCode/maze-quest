package mazequest.strategy;

import java.util.List;
import mazequest.model.Ghost;
import mazequest.model.Maze;
import mazequest.model.MovementStrategy;
import mazequest.model.Player;
import mazequest.model.Position;

/** Greedy chase strategy using Manhattan distance. */
public class ChaseMovement implements MovementStrategy {
    
    // Selects walkable neighbor closest to player; ties broken by order: up, left, down, right.
    @Override
    public Position nextPosition(Ghost ghost, Maze maze, Player player) {
        List<Position> options = maze.getWalkableNeighbors(ghost.getPosition());
        Position best = ghost.getPosition();
        int bestDistance = Integer.MAX_VALUE;
        for (Position option : options) {
            int d = distance(option, player.getPosition());
            if (d < bestDistance) {
                best = option;
                bestDistance = d;
            }
        }
        return best;
    }

    private int distance(Position a, Position b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getCol() - b.getCol());
    }
}
