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

/** Game controller applying rules independent of UI. */
public class GameController {
    private final LevelLoader loader;
    private final List<String> layout;
    private final Long seed;
    private Level level;
    private GameState state;

    // Creates game controller with random ghost behavior.
    public GameController(List<String> layout) throws LevelLoadException {
        this(layout, null);
    }

    // Creates game controller with optional deterministic behavior via seed.
    public GameController(List<String> layout, Long seed) throws LevelLoadException {
        this.loader = new LevelLoader();
        this.layout = layout;
        this.seed = seed;
        this.level = seed != null ? loader.load(layout, seed) : loader.load(layout);
        this.state = GameState.RUNNING;
    }

    // Executes one turn: player move, item collection, ghost movement, state check.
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

    // Reloads level from original layout and resets to RUNNING state.
    public void restart() throws LevelLoadException {
        this.level = seed != null ? loader.load(layout, seed) : loader.load(layout);
        this.state = GameState.RUNNING;
    }

    public GameState getState() { return state; }
    public Level getLevel() { return level; }
    public int getPlayerScore() { return level.getPlayer().getScore(); }
    public int getRemainingItems() { return level.getRemainingItems(); }
    public Position getPlayerPosition() { return level.getPlayer().getPosition(); }
    public int getMazeRows() { return level.getMaze().getRows(); }
    public int getMazeCols() { return level.getMaze().getCols(); }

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
