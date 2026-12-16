package mazequest;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import mazequest.controller.*;
import mazequest.level.*;
import mazequest.model.*;
import org.junit.Test;

public class LevelAndGameTest {
    private List<String> layout(String... rows) { return Arrays.asList(rows); }

    private LevelLoadException loadError(List<String> l) {
        try { new LevelLoader().load(l); } catch (LevelLoadException e) { return e; }
        fail("Expected a LevelLoadException"); return null;
    }

    // ---- level loading ----
    @Test public void tc15_loadsValidLayout() throws Exception {
        Level lv = new LevelLoader().load(layout("#####", "#PoG#", "#####"));
        assertEquals(1, lv.getGhosts().size());
        assertEquals(1, lv.getRemainingItems());
        assertEquals(new Position(1, 1), lv.getPlayer().getPosition());
    }

    @Test public void tc16_rejectsRowsOfDifferentLength() {
        assertTrue(loadError(layout("#####", "#PoG", "#####")).getMessage().contains("Row 2"));
    }

    @Test public void tc17_rejectsMissingPlayer() {
        assertTrue(loadError(layout("#####", "#.oG#", "#####")).getMessage().contains("player"));
    }

    @Test public void tc18_rejectsTwoPlayers() {
        assertTrue(loadError(layout("######", "#PPoG#", "######")).getMessage().contains("exactly one"));
    }

    @Test public void tc19_rejectsNoGhostAndNoItem() {
        assertTrue(loadError(layout("#####", "#Po.#", "#####")).getMessage().contains("ghost"));
        assertTrue(loadError(layout("#####", "#P.G#", "#####")).getMessage().contains("item"));
    }

    @Test public void tc20_rejectsUnknownCharacterAndOpenBoundary() {
        assertTrue(loadError(layout("#####", "#PoX#", "#####")).getMessage().contains("Unknown character"));
        assertTrue(loadError(layout("#####", "PoG.#", "#####")).getMessage().contains("boundary"));
    }

    @Test public void tc21_missingFileThrowsException() {
        try { new LevelLoader().readLayout("no_such_file.txt"); fail(); }
        catch (LevelLoadException e) { assertTrue(e.getMessage().contains("could not be read")); }
    }

    @Test public void tc22_level1FileIsValid() throws Exception {
        LevelLoader loader = new LevelLoader();
        Level lv = loader.load(loader.readLayout("resources/level1.txt"));
        assertEquals(11, lv.getMaze().getRows());
        assertEquals(15, lv.getMaze().getCols());
        assertEquals(2, lv.getGhosts().size());
        assertEquals(8, lv.getRemainingItems());
    }

    // ---- game rules (system level, through the controller) ----
    @Test public void tc23_blockedMoveDoesNotMoveGhosts() throws Exception {
        GameController g = new GameController(layout("########", "#P...Go#", "########"));
        Position before = g.getLevel().getGhosts().get(0).getPosition();
        g.handleMove(Direction.UP); // wall
        assertEquals(before, g.getLevel().getGhosts().get(0).getPosition());
        assertEquals(GameState.RUNNING, g.getState());
    }

    @Test public void tc24_validMoveMovesGhost() throws Exception {
        GameController g = new GameController(layout("########", "#P...Go#", "########"));
        g.handleMove(Direction.RIGHT);
        assertEquals(new Position(1, 4), g.getLevel().getGhosts().get(0).getPosition()); // chased one cell left
    }

    @Test public void tc25_collectingUpdatesScoreAndItemsLeft() throws Exception {
        GameController g = new GameController(layout("#########", "#Po.*..G#", "#########"));
        g.handleMove(Direction.RIGHT);
        assertEquals(10, g.getLevel().getPlayer().getScore());
        assertEquals(1, g.getLevel().getRemainingItems());
    }

    @Test public void tc26_winWhenAllItemsCollected() throws Exception {
        GameController g = new GameController(layout("##########", "#Po.....G#", "##########"));
        g.handleMove(Direction.RIGHT);
        assertEquals(GameState.WON, g.getState());
        assertEquals(10, g.getLevel().getPlayer().getScore());
    }

    @Test public void tc27_loseWhenGhostReachesPlayer() throws Exception {
        GameController g = new GameController(layout("#######", "#P.G.o#", "#######"));
        g.handleMove(Direction.RIGHT); // the player steps next to the ghost; the ghost then moves onto the player
        assertEquals(GameState.LOST, g.getState());
        assertEquals(1, g.getLevel().getRemainingItems());
    }

    @Test public void tc28_captureHasPriorityOverWin() throws Exception {
        // The player collects the last item and the ghost reaches the same cell in the same turn.
        GameController g = new GameController(layout("######", "#PoG.#", "######"));
        g.handleMove(Direction.RIGHT);
        assertEquals(0, g.getLevel().getRemainingItems());
        assertEquals(GameState.LOST, g.getState());
    }

    @Test public void tc29_movementIgnoredAfterGameEnds() throws Exception {
        GameController g = new GameController(layout("##########", "#Po.....G#", "##########"));
        g.handleMove(Direction.RIGHT);
        Position p = g.getLevel().getPlayer().getPosition();
        g.handleMove(Direction.RIGHT);
        assertEquals(p, g.getLevel().getPlayer().getPosition());
        assertEquals(GameState.WON, g.getState());
    }

    @Test public void tc30_restartResetsEverything() throws Exception {
        GameController g = new GameController(layout("######", "#PoG.#", "######"));
        g.handleMove(Direction.RIGHT);
        assertEquals(GameState.LOST, g.getState());
        g.restart();
        assertEquals(GameState.RUNNING, g.getState());
        assertEquals(0, g.getLevel().getPlayer().getScore());
        assertEquals(1, g.getLevel().getRemainingItems());
        assertEquals(new Position(1, 1), g.getLevel().getPlayer().getPosition());
    }

    @Test public void tc31_scriptedRunCollectsAllItemsAndWins() throws Exception {
        // The ghost is sealed in a closed cell, so it cannot disturb the scripted route.
        GameController g = new GameController(layout(
                "#########", "#Po.o.*.#", "#########", "#G#######", "#########"));
        for (int i = 0; i < 5; i++) g.handleMove(Direction.RIGHT);
        assertEquals(70, g.getLevel().getPlayer().getScore());
        assertEquals(0, g.getLevel().getRemainingItems());
        assertEquals(GameState.WON, g.getState());
    }

    // ---- robustness and invariants ----
    @Test public void tc32_levelListsCannotBeChangedFromOutside() throws Exception {
        Level lv = new LevelLoader().load(layout("#####", "#PoG#", "#####"));
        try { lv.getGhosts().clear(); fail(); } catch (UnsupportedOperationException expected) { }
        try { lv.getItems().add(new Coin(new Position(1, 1))); fail(); } catch (UnsupportedOperationException expected) { }
        assertEquals(1, lv.getRemainingItems());
    }

    @Test public void tc33_mazeRejectsEmptyOrUnevenArrays() {
        try { new Maze(new boolean[0][0]); fail(); } catch (IllegalArgumentException expected) { }
        try { new Maze(new boolean[][] {{false, false}, {false}}); fail(); } catch (IllegalArgumentException expected) { }
    }

    @Test public void tc34_ghostRejectsNullStrategy() {
        try { new Ghost(new Position(1, 1), null); fail(); } catch (NullPointerException expected) { }
        Ghost g = new Ghost(new Position(1, 1), new mazequest.strategy.ChaseMovement());
        try { g.setStrategy(null); fail(); } catch (NullPointerException expected) { }
    }

    @Test public void tc35_rulesHoldDuringRandomPlay() throws Exception {
        // 300 games on level 1 with random key presses; after every turn the rules must still hold.
        LevelLoader loader = new LevelLoader();
        List<String> l1 = loader.readLayout("resources/level1.txt");
        java.util.Random random = new java.util.Random(12345);
        Direction[] dirs = Direction.values();
        for (int game = 0; game < 300; game++) {
            GameController c = new GameController(l1);
            int previousScore = 0, previousItems = c.getLevel().getRemainingItems();
            for (int turn = 0; turn < 200 && c.getState() == GameState.RUNNING; turn++) {
                c.handleMove(dirs[random.nextInt(4)]);
                Level lv = c.getLevel();
                assertTrue(lv.getMaze().isWalkable(lv.getPlayer().getPosition()));
                for (Ghost gh : lv.getGhosts()) assertTrue(lv.getMaze().isWalkable(gh.getPosition()));
                assertTrue(lv.getPlayer().getScore() >= previousScore);
                assertTrue(lv.getRemainingItems() <= previousItems);
                previousScore = lv.getPlayer().getScore(); previousItems = lv.getRemainingItems();
            }
            Level lv = c.getLevel();
            int collectedValue = 0;
            for (Item it : lv.getItems()) if (it.isCollected()) collectedValue += it.getSymbol() == '*' ? 50 : 10;
            assertEquals(collectedValue, lv.getPlayer().getScore()); // score equals the value of the collected items
            if (c.getState() == GameState.WON) assertEquals(0, lv.getRemainingItems());
        }
    }

    @Test public void tc36_repeatedRestartGivesTheSameStart() throws Exception {
        GameController g = new GameController(new LevelLoader().readLayout("resources/level1.txt"));
        for (int i = 0; i < 20; i++) {
            g.handleMove(Direction.values()[i % 4]);
            g.restart();
            assertEquals(GameState.RUNNING, g.getState());
            assertEquals(new Position(1, 1), g.getLevel().getPlayer().getPosition());
            assertEquals(0, g.getLevel().getPlayer().getScore());
            assertEquals(8, g.getLevel().getRemainingItems());
        }
    }
}
