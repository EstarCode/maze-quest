package mazequest;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Random;
import mazequest.model.*;
import mazequest.strategy.*;
import org.junit.Test;

public class ModelTest {
    // 5 x 5 maze: wall border, open inside, one wall at (2,2)
    private Maze maze() {
        boolean[][] w = new boolean[5][5];
        for (int i = 0; i < 5; i++) { w[0][i] = w[4][i] = w[i][0] = w[i][4] = true; }
        w[2][2] = true;
        return new Maze(w);
    }

    @Test public void tc01_translateReturnsNewPosition() {
        Position p = new Position(2, 3);
        Position q = p.translate(Direction.UP);
        assertEquals(new Position(1, 3), q);
        assertEquals(new Position(2, 3), p);
    }

    @Test public void tc02_equalsAndHashCode() {
        assertEquals(new Position(1, 1), new Position(1, 1));
        assertEquals(new Position(1, 1).hashCode(), new Position(1, 1).hashCode());
        assertNotEquals(new Position(1, 1), new Position(1, 2));
    }

    @Test public void tc03_mazeRejectsWallsAndOutside() {
        Maze m = maze();
        assertFalse(m.isWalkable(new Position(0, 0)));
        assertFalse(m.isWalkable(new Position(2, 2)));
        assertFalse(m.isWalkable(new Position(-1, 1)));
        assertFalse(m.isWalkable(5, 5));
        assertTrue(m.isWalkable(1, 1));
    }

    @Test public void tc04_neighborsInOrderUpLeftDownRight() {
        List<Position> n = maze().getWalkableNeighbors(new Position(1, 2));
        assertEquals(2, n.size());
        assertEquals(new Position(1, 1), n.get(0)); // left (up is a wall)
        assertEquals(new Position(1, 3), n.get(1)); // right (down is the wall at 2,2)
    }

    @Test public void tc05_playerMovesToOpenCell() {
        Player p = new Player(new Position(1, 1));
        assertTrue(p.tryMove(Direction.RIGHT, maze()));
        assertEquals(new Position(1, 2), p.getPosition());
    }

    @Test public void tc06_playerBlockedByWall() {
        Player p = new Player(new Position(1, 1));
        assertFalse(p.tryMove(Direction.UP, maze()));
        assertEquals(new Position(1, 1), p.getPosition());
    }

    @Test(expected = IllegalArgumentException.class)
    public void tc07_negativePointsRejected() {
        new Player(new Position(1, 1)).addScore(-5);
    }

    @Test public void tc08_coinAndGemValues() {
        Player p = new Player(new Position(1, 1));
        new Coin(new Position(1, 1)).collect(p);
        assertEquals(10, p.getScore());
        new Gem(new Position(1, 1)).collect(p);
        assertEquals(60, p.getScore());
    }

    @Test public void tc09_itemCollectedOnlyOnce() {
        Player p = new Player(new Position(1, 1));
        Item coin = new Coin(new Position(1, 1));
        coin.collect(p);
        coin.collect(p);
        assertEquals(10, p.getScore());
        assertTrue(coin.isCollected());
    }

    @Test public void tc10_chaseMovesCloserToPlayer() {
        Maze m = maze();
        Ghost g = new Ghost(new Position(3, 3), new ChaseMovement());
        Player p = new Player(new Position(1, 1));
        g.move(m, p);
        assertEquals(new Position(2, 3), g.getPosition()); // up wins the tie with left
    }

    @Test public void tc11_chaseTieBreakOrderUpLeftDownRight() {
        // Player at (1,1); ghost at (3,3): up (2,3) and left (3,2) are both at distance 3.
        Maze m = maze();
        Position next = new ChaseMovement().nextPosition(new Ghost(new Position(3, 3), new ChaseMovement()), m, new Player(new Position(1, 1)));
        assertEquals(new Position(2, 3), next);
    }

    @Test public void tc12_randomMovesToWalkableNeighbor() {
        Maze m = maze();
        for (int seed = 0; seed < 50; seed++) {
            Ghost g = new Ghost(new Position(1, 1), new RandomMovement(new Random(seed)));
            g.move(m, new Player(new Position(3, 3)));
            assertTrue(m.isWalkable(g.getPosition()));
            assertNotEquals(new Position(1, 1), g.getPosition());
        }
    }

    @Test public void tc13_ghostStrategyCanBeReplaced() {
        Maze m = maze();
        Ghost g = new Ghost(new Position(3, 3), new ChaseMovement());
        g.setStrategy((ghost, mz, pl) -> ghost.getPosition()); // a strategy that never moves
        g.move(m, new Player(new Position(1, 1)));
        assertEquals(new Position(3, 3), g.getPosition());
    }

    @Test public void tc14_ghostNeverEntersWall() {
        Maze m = maze();
        Ghost g = new Ghost(new Position(1, 1), (ghost, mz, pl) -> new Position(0, 0));
        g.move(m, new Player(new Position(3, 3)));
        assertEquals(new Position(1, 1), g.getPosition());
    }
}
