package mazequest;

import static org.junit.Assert.*;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mazequest.controller.GameController;
import mazequest.controller.GameState;
import mazequest.level.Level;
import mazequest.model.Direction;
import mazequest.model.Ghost;
import mazequest.model.Maze;
import mazequest.model.Position;
import org.junit.Test;

/**
 * Shows that level 1 can be won. A look-ahead player avoids every cell where it
 * could be caught within a few turns (the random ghost is treated as worst case)
 * and walks toward the nearest item. At least one of its games must be won.
 */
public class SolvabilityTest {
    private static final List<String> LAYOUT = Arrays.asList(
            "###############", "#P..o...#..o..#", "#.##.##.#.##.##",
            "#o#...#...#...#", "#.#.#.###.#.#.#", "#...#..G..#.#o#",
            "#.###.###.#.#.#", "#o....#*#...#.#", "#.##.##.##.##.#",
            "#..o..G...o...#", "###############");

    private Maze maze;

    private int distance(Position a, Position b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getCol() - b.getCol());
    }

    private Position chase(Position ghost, Position player) {
        Position best = ghost;
        int bestDistance = Integer.MAX_VALUE;
        for (Position o : maze.getWalkableNeighbors(ghost)) {
            int d = distance(o, player);
            if (d < bestDistance) { best = o; bestDistance = d; }
        }
        return best;
    }

    /** Can the player at p survive the given number of turns whatever the random ghosts do? */
    private boolean survives(Position p, Position[] ghosts, boolean[] chasing, int turns) {
        if (turns == 0) return true;
        for (Direction d : Direction.values()) {
            Position next = p.translate(d);
            if (!maze.isWalkable(next) || occupied(next, ghosts)) continue;
            if (everyReplySafe(next, ghosts, chasing, 0, new Position[ghosts.length], turns)) return true;
        }
        return false;
    }

    private boolean everyReplySafe(Position player, Position[] ghosts, boolean[] chasing,
                                   int i, Position[] moved, int turns) {
        if (i == ghosts.length) {
            return !occupied(player, moved) && survives(player, moved.clone(), chasing, turns - 1);
        }
        if (chasing[i]) {
            moved[i] = chase(ghosts[i], player);
            return everyReplySafe(player, ghosts, chasing, i + 1, moved, turns);
        }
        for (Position option : maze.getWalkableNeighbors(ghosts[i])) {
            moved[i] = option;
            if (!everyReplySafe(player, ghosts, chasing, i + 1, moved, turns)) return false;
        }
        return true;
    }

    private boolean occupied(Position p, Position[] cells) {
        for (Position c : cells) if (c.equals(p)) return true;
        return false;
    }

    private int distanceToNearestItem(Level level, Position start) {
        Map<Position, Integer> seen = new HashMap<>();
        ArrayDeque<Position> queue = new ArrayDeque<>();
        seen.put(start, 0);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position p = queue.poll();
            if (level.getItemAt(p) != null) return seen.get(p);
            for (Direction d : Direction.values()) {
                Position n = p.translate(d);
                if (maze.isWalkable(n) && !seen.containsKey(n)) {
                    seen.put(n, seen.get(p) + 1);
                    queue.add(n);
                }
            }
        }
        return Integer.MAX_VALUE / 20;
    }

    private GameState playOne() throws Exception {
        GameController gc = new GameController(LAYOUT);
        Level level = gc.getLevel();
        maze = level.getMaze();
        List<Ghost> ghosts = level.getGhosts();
        boolean[] chasing = new boolean[ghosts.size()];
        for (int i = 0; i < chasing.length; i++) {
            chasing[i] = i % 2 == 0; // the loader gives ghosts 1, 3, ... a chase strategy
        }
        for (int turn = 0; turn < 600 && gc.getState() == GameState.RUNNING; turn++) {
            Position p = level.getPlayer().getPosition();
            Position[] cells = new Position[ghosts.size()];
            for (int i = 0; i < cells.length; i++) cells[i] = ghosts.get(i).getPosition();
            Direction best = null;
            int bestScore = Integer.MAX_VALUE;
            for (Direction d : Direction.values()) {
                Position next = p.translate(d);
                if (!maze.isWalkable(next) || occupied(next, cells)) continue;
                if (!everyReplySafe(next, cells, chasing, 0, new Position[cells.length], 6)) continue;
                int score = distanceToNearestItem(level, next) * 10
                        - (level.getItemAt(next) != null ? 5 : 0);
                if (score < bestScore) { bestScore = score; best = d; }
            }
            if (best == null) {
                for (Direction d : Direction.values()) {
                    if (maze.isWalkable(p.translate(d))) { best = d; break; }
                }
            }
            gc.handleMove(best);
        }
        return gc.getState();
    }

    @Test
    public void levelOneCanBeWon() throws Exception {
        int wins = 0;
        for (int game = 0; game < 60 && wins == 0; game++) {
            if (playOne() == GameState.WON) wins++;
        }
        assertTrue("A look-ahead player should win at least once", wins >= 1);
    }
}
