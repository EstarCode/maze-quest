package mazequest.level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import mazequest.model.Ghost;
import mazequest.model.Item;
import mazequest.model.Maze;
import mazequest.model.Player;
import mazequest.model.Position;

/** One playable level: a maze, a player, ghosts, and items. */
public class Level {
    private final Maze maze;
    private final Player player;
    private final List<Ghost> ghosts;
    private final List<Item> items;

    public Level(Maze maze, Player player, List<Ghost> ghosts, List<Item> items) {
        this.maze = Objects.requireNonNull(maze, "maze");
        this.player = Objects.requireNonNull(player, "player");
        this.ghosts = new ArrayList<>(Objects.requireNonNull(ghosts, "ghosts"));
        this.items = new ArrayList<>(Objects.requireNonNull(items, "items"));
    }

    /**
     * Returns the item at the given position that has not been collected yet.
     * 
     * @param position the position to check (must not be null)
     * @return an Optional containing the uncollected item, or empty if no item exists
     * @throws NullPointerException if position is null
     */
    public Optional<Item> getItemAt(Position position) {
        Objects.requireNonNull(position, "position");
        for (Item item : items) {
            if (!item.isCollected() && item.getPosition().equals(position)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    public int getRemainingItems() {
        int count = 0;
        for (Item item : items) {
            if (!item.isCollected()) count++;
        }
        return count;
    }

    public Maze getMaze() { return maze; }

    public Player getPlayer() { return player; }

    /** A read-only view: the list cannot be changed from outside. */
    public List<Ghost> getGhosts() { return Collections.unmodifiableList(ghosts); }

    public List<Item> getItems() { return Collections.unmodifiableList(items); }
}
