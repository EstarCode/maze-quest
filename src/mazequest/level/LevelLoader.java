package mazequest.level;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import mazequest.model.Coin;
import mazequest.model.Gem;
import mazequest.model.Ghost;
import mazequest.model.Item;
import mazequest.model.Maze;
import mazequest.model.MovementStrategy;
import mazequest.model.Player;
import mazequest.model.Position;
import mazequest.strategy.ChaseMovement;
import mazequest.strategy.RandomMovement;

/** Reads a text layout, validates it, and builds a Level. */
public class LevelLoader {
    /** For legacy 'G' ghost format: even-indexed ghosts chase, odd-indexed ghosts move randomly. */
    private static final int CHASE_GHOST_MODULO = 2;

    public List<String> readLayout(String path) throws LevelLoadException {
        try {
            return Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new LevelLoadException(
                    "The layout file could not be read: " + path, e);
        }
    }

    /**
     * Loads a level from the given layout with random ghost behavior.
     * 
     * @param layout the level layout lines
     * @return the loaded level
     * @throws LevelLoadException if the layout is invalid
     */
    public Level load(List<String> layout) throws LevelLoadException {
        return load(layout, null);
    }

    /**
     * Loads a level from the given layout with deterministic or random ghost behavior.
     * 
     * @param layout the level layout lines
     * @param seed the random seed for reproducible behavior, or null for random
     * @return the loaded level
     * @throws LevelLoadException if the layout is invalid
     */
    public Level load(List<String> layout, Long seed) throws LevelLoadException {
        validate(layout);
        int rows = layout.size();
        int cols = layout.get(0).length();
        boolean[][] walls = new boolean[rows][cols];
        Player player = null;
        List<Ghost> ghosts = new ArrayList<>();
        List<Item> items = new ArrayList<>();
        Random random = seed != null ? new Random(seed) : new Random();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position p = new Position(r, c);
                char ch = layout.get(r).charAt(c);
                switch (ch) {
                    case '#': 
                        walls[r][c] = true; 
                        break;
                    case 'P': 
                        player = new Player(p); 
                        break;
                    case 'C':
                        ghosts.add(new Ghost(p, new ChaseMovement()));
                        break;
                    case 'R':
                        ghosts.add(new Ghost(p, new RandomMovement(random)));
                        break;
                    case 'G':
                        // Legacy format: alternate between chase and random
                        MovementStrategy strategy = (ghosts.size() % CHASE_GHOST_MODULO == 0)
                                ? new ChaseMovement() : new RandomMovement(random);
                        ghosts.add(new Ghost(p, strategy));
                        break;
                    case 'o': 
                        items.add(new Coin(p)); 
                        break;
                    case '*': 
                        items.add(new Gem(p)); 
                        break;
                    default: 
                        break; // '.' is an open path
                }
            }
        }
        return new Level(new Maze(walls), player, ghosts, items);
    }

    private void validate(List<String> layout) throws LevelLoadException {
        if (layout == null || layout.isEmpty()) {
            throw new LevelLoadException("The layout is empty.");
        }
        int cols = layout.get(0).length();
        int players = 0, ghosts = 0, items = 0;
        for (int r = 0; r < layout.size(); r++) {
            String line = layout.get(r);
            if (line.length() != cols) {
                throw new LevelLoadException("Row " + (r + 1)
                        + " has a different length from row 1.");
            }
            for (int c = 0; c < cols; c++) {
                char ch = line.charAt(c);
                String where = "row " + (r + 1) + ", column " + (c + 1);
                if ("#.PCRGo*".indexOf(ch) < 0) {
                    throw new LevelLoadException(
                            "Unknown character '" + ch + "' at " + where + ".");
                }
                boolean border = r == 0 || r == layout.size() - 1
                        || c == 0 || c == cols - 1;
                if (border && ch != '#') {
                    throw new LevelLoadException(
                            "The outer boundary must be made of walls ("
                            + where + ").");
                }
                if (ch == 'P') players++;
                if (ch == 'G' || ch == 'C' || ch == 'R') ghosts++;
                if (ch == 'o' || ch == '*') items++;
            }
        }
        if (players != 1) {
            throw new LevelLoadException("The layout must contain exactly one "
                    + "player start (P), but has " + players + ".");
        }
        if (ghosts < 1) {
            throw new LevelLoadException(
                    "The layout must contain at least one ghost (G, C, or R).");
        }
        if (items < 1) {
            throw new LevelLoadException(
                    "The layout must contain at least one item (o or *).");
        }
    }
}
