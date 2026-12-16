package mazequest.controller;

import java.util.List;
import java.util.Optional;
import mazequest.level.Level;
import mazequest.level.LevelLoadException;
import mazequest.level.LevelLoader;
import mazequest.model.Direction;
import mazequest.model.Ghost;
import mazequest.model.Item;
import mazequest.model.Position;

/** Applies the rules of the game. It knows nothing about the user interface. */
public class GameController {
    private final LevelLoader loader;
    private final List<String> layout;
    private final Long seed; // null for non-deterministic behavior
    private Level level;
    private GameState state;

    /**
     * Creates a game controller with random ghost behavior.
     * 
     * @param layout the level layout lines
     * @throws LevelLoadException if the layout is invalid
     */
    public GameController(List<String> layout) throws LevelLoadException {
        this(layout, null);
    }

    /**
     * Creates a game controller with deterministic ghost behavior for testing.
     * 
     * @param layout the level layout lines
     * @param seed the random seed for reproducible behavior, or null for random
     * @throws LevelLoadException if the layout is invalid
     */
    public GameController(List<String> layout, Long seed) throws LevelLoadException {
        this.loader = new LevelLoader();
        this.layout = layout;
        this.seed = seed;
        restart();
    }

    /** One turn: move the player, collect an item, move the ghosts,
     *  and check the end of the game. */
    public void handleMove(Direction direction) {
        if (state != GameState.RUNNING) return;
        if (!level.getPlayer().tryMove(direction, level.getMaze())) return;

        Optional<Item> item = level.getItemAt(level.getPlayer().getPosition());
        item.ifPresent(i -> i.collect(level.getPlayer()));

        if (isPlayerCaught()) { state = GameState.LOST; return; }
        moveGhosts();

        if (isPlayerCaught()) state = GameState.LOST;
        else if (isGameWon()) state = GameState.WON;
    }

    /** Reloads the level from the layout and returns to RUNNING. */
    public void restart() throws LevelLoadException {
        this.level = seed != null ? loader.load(layout, seed) : loader.load(layout);
        this.state = GameState.RUNNING;
    }

    public GameState getState() { return state; }

    /**
     * Returns the Level for rendering purposes.
     * Note: For querying game state, prefer the specific query methods below.
     */
    public Level getLevel() { return level; }

    // Query methods for encapsulated access to game state

    /** Returns the current player score. */
    public int getPlayerScore() {
        return level.getPlayer().getScore();
    }

    /** Returns the number of items remaining to be collected. */
    public int getRemainingItems() {
        return level.getRemainingItems();
    }

    /** Returns the player's current position. */
    public Position getPlayerPosition() {
        return level.getPlayer().getPosition();
    }

    /** Returns the maze dimensions (rows). */
    public int getMazeRows() {
        return level.getMaze().getRows();
    }

    /** Returns the maze dimensions (columns). */
    public int getMazeCols() {
        return level.getMaze().getCols();
    }

    private void moveGhosts() {
        for (Ghost ghost : level.getGhosts()) {
            ghost.move(level.getMaze(), level.getPlayer());
        }
    }

    private boolean isPlayerCaught() {
        for (Ghost ghost : level.getGhosts()) {
            if (ghost.getPosition().equals(level.getPlayer().getPosition())) {
                return true;
            }
        }
        return false;
    }

    private boolean isGameWon() { return level.getRemainingItems() == 0; }
}
