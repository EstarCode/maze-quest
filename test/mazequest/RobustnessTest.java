package mazequest;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import mazequest.controller.GameController;
import mazequest.controller.GameState;
import mazequest.level.Level;
import mazequest.model.Direction;
import mazequest.model.Ghost;
import mazequest.model.Item;
import mazequest.model.Position;
import org.junit.Test;

/** Plays many random games and checks rules that must hold after every move. */
public class RobustnessTest {
    private static final List<String> LAYOUT = Arrays.asList(
            "###############", "#P..o...#..o..#", "#.##.##.#.##.##",
            "#o#...#...#...#", "#.#.#.###.#.#.#", "#...#..G..#.#o#",
            "#.###.###.#.#.#", "#o....#*#...#.#", "#.##.##.##.##.#",
            "#..o..G...o...#", "###############");

    private static boolean caught(Level level) {
        for (Ghost g : level.getGhosts()) {
            if (g.getPosition().equals(level.getPlayer().getPosition())) return true;
        }
        return false;
    }

    @Test
    public void invariantsHoldInRandomGames() throws Exception {
        Random random = new Random(7);
        Direction[] dirs = Direction.values();
        for (int game = 0; game < 2000; game++) {
            GameController gc = new GameController(LAYOUT);
            Level level = gc.getLevel();
            int total = 0;
            for (Item i : level.getItems()) total += i.getSymbol() == 'o' ? 10 : 50;
            int lastScore = 0, lastRemaining = level.getRemainingItems();
            for (int turn = 0; turn < 300 && gc.getState() == GameState.RUNNING; turn++) {
                List<Position> before = new ArrayList<>();
                for (Ghost g : level.getGhosts()) before.add(g.getPosition());
                gc.handleMove(dirs[random.nextInt(4)]);

                assertTrue(level.getMaze().isWalkable(level.getPlayer().getPosition()));
                for (int k = 0; k < before.size(); k++) {
                    Position now = level.getGhosts().get(k).getPosition();
                    assertTrue(level.getMaze().isWalkable(now));
                    int step = Math.abs(now.getRow() - before.get(k).getRow())
                            + Math.abs(now.getCol() - before.get(k).getCol());
                    assertTrue("A ghost moved more than one cell", step <= 1);
                }
                assertTrue(level.getPlayer().getScore() >= lastScore);
                assertTrue(level.getRemainingItems() <= lastRemaining);
                lastScore = level.getPlayer().getScore();
                lastRemaining = level.getRemainingItems();
            }
            if (gc.getState() == GameState.LOST) assertTrue(caught(level));
            if (gc.getState() == GameState.WON) {
                assertEquals(0, level.getRemainingItems());
                assertEquals(total, level.getPlayer().getScore());
                assertFalse(caught(level));
            }
        }
    }

    @Test
    public void finishedGameIgnoresFurtherMoves() throws Exception {
        GameController gc = new GameController(Arrays.asList("#####", "#PoG#", "#####"));
        gc.handleMove(Direction.RIGHT);
        assertEquals(GameState.LOST, gc.getState());
        Position player = gc.getLevel().getPlayer().getPosition();
        gc.handleMove(Direction.LEFT);
        assertEquals(GameState.LOST, gc.getState());
        assertEquals(player, gc.getLevel().getPlayer().getPosition());
    }

    @Test
    public void captureHasPriorityOverWin() throws Exception {
        GameController gc = new GameController(Arrays.asList("#####", "#PoG#", "#####"));
        gc.handleMove(Direction.RIGHT);
        assertEquals(0, gc.getLevel().getRemainingItems());
        assertEquals(GameState.LOST, gc.getState());
    }
}
