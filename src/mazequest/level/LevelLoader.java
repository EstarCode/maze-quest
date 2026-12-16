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

/** Parses text layouts and builds Level instances. */
public class LevelLoader {
    private static final int CHASE_GHOST_MODULO = 2;

    public List<String> readLayout(String path) throws LevelLoadException {
        try {
            return Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new LevelLoadException("Cannot read layout: " + path, e);
        }
    }

    public Level load(List<String> layout) throws LevelLoadException {
        return load(layout, null);
    }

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
                    case '#': walls[r][c] = true; break;
                    case 'P': player = new Player(p); break;
                    case 'C': ghosts.add(new Ghost(p, new ChaseMovement())); break;
                    case 'R': ghosts.add(new Ghost(p, new RandomMovement(random))); break;
                    case 'G':
                        MovementStrategy strategy = (ghosts.size() % CHASE_GHOST_MODULO == 0)
                                ? new ChaseMovement() : new RandomMovement(random);
                        ghosts.add(new Ghost(p, strategy));
                        break;
                    case 'o': items.add(new Coin(p)); break;
                    case '*': items.add(new Gem(p)); break;
                }
            }
        }
        return new Level(new Maze(walls), player, ghosts, items);
    }

    private void validate(List<String> layout) throws LevelLoadException {
        if (layout == null || layout.isEmpty()) {
            throw new LevelLoadException("Layout is empty.");
        }
        int cols = layout.get(0).length();
        int players = 0, ghosts = 0, items = 0;
        for (int r = 0; r < layout.size(); r++) {
            String line = layout.get(r);
            if (line.length() != cols) {
                throw new LevelLoadException("Row " + (r + 1) + " length mismatch.");
            }
            for (int c = 0; c < cols; c++) {
                char ch = line.charAt(c);
                String where = "row " + (r + 1) + ", col " + (c + 1);
                if ("#.PCRGo*".indexOf(ch) < 0) {
                    throw new LevelLoadException("Unknown char '" + ch + "' at " + where);
                }
                boolean border = r == 0 || r == layout.size() - 1 || c == 0 || c == cols - 1;
                if (border && ch != '#') {
                    throw new LevelLoadException("Boundary must be walls (" + where + ")");
                }
                if (ch == 'P') players++;
                if (ch == 'G' || ch == 'C' || ch == 'R') ghosts++;
                if (ch == 'o' || ch == '*') items++;
            }
        }
        if (players != 1) {
            throw new LevelLoadException("Must have exactly one player (P), found " + players);
        }
        if (ghosts < 1) {
            throw new LevelLoadException("Must have at least one ghost (G/C/R)");
        }
        if (items < 1) {
            throw new LevelLoadException("Must have at least one item (o/*)");
        }
    }
}
