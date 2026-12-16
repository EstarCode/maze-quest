package mazequest.strategy;

import java.util.List;
import mazequest.model.Ghost;
import mazequest.model.Maze;
import mazequest.model.MovementStrategy;
import mazequest.model.Player;
import mazequest.model.Position;

/**
 * Moves to the walkable neighbor with the smallest Manhattan distance to the player.
 * Ties are broken in the order up, left, down, right, because the neighbors are
 * listed in that order and only a strictly smaller distance replaces the best cell.
 */
public class ChaseMovement implements MovementStrategy {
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
