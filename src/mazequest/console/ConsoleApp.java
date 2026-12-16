package mazequest.console;

import java.util.List;
import java.util.Scanner;
import mazequest.controller.GameController;
import mazequest.controller.GameState;
import mazequest.level.Level;
import mazequest.level.LevelLoadException;
import mazequest.level.LevelLoader;
import mazequest.model.Direction;
import mazequest.model.Ghost;
import mazequest.model.Item;
import mazequest.model.Maze;
import mazequest.model.Player;
import mazequest.model.Position;

/**
 * A text-only front end. It shows the same model through the same controller
 * as a graphical view would, which demonstrates that the game rules do not
 * depend on any user interface. Keys: w a s d to move, r to restart, q to quit.
 */
public class ConsoleApp {

    public static void main(String[] args) {
        String path = args.length > 0 ? args[0] : "resources/level1.txt";
        try {
            List<String> layout = new LevelLoader().readLayout(path);
            run(new GameController(layout), new Scanner(System.in));
        } catch (LevelLoadException e) {
            System.err.println("Cannot start the game: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(GameController game, Scanner in)
            throws LevelLoadException {
        while (true) {
            System.out.println(render(game.getLevel()));
            System.out.println("Score: " + game.getPlayerScore()
                    + "   Items left: " + game.getRemainingItems());
            if (game.getState() == GameState.WON) System.out.println("YOU WIN!");
            if (game.getState() == GameState.LOST) System.out.println("GAME OVER");
            System.out.print("Move (w/a/s/d), r = restart, q = quit: ");
            if (!in.hasNextLine()) return;
            String command = in.nextLine().trim().toLowerCase();
            switch (command) {
                case "w": game.handleMove(Direction.UP); break;
                case "s": game.handleMove(Direction.DOWN); break;
                case "a": game.handleMove(Direction.LEFT); break;
                case "d": game.handleMove(Direction.RIGHT); break;
                case "r": game.restart(); break;
                case "q": return;
                default: System.out.println("Unknown command.");
            }
        }
    }

    /** Draws the board: walls, items, ghosts, and the player on top. */
    static String render(Level level) {
        char[][] grid = initializeGrid(level.getMaze());
        drawItems(grid, level.getItems());
        drawGhosts(grid, level.getGhosts());
        drawPlayer(grid, level.getPlayer());
        return gridToString(grid);
    }

    /**
     * Creates a grid initialized with walls and paths.
     * 
     * @param maze the maze to render
     * @return a 2D character array with '#' for walls and '.' for paths
     */
    private static char[][] initializeGrid(Maze maze) {
        char[][] grid = new char[maze.getRows()][maze.getCols()];
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                grid[r][c] = maze.isWall(r, c) ? '#' : '.';
            }
        }
        return grid;
    }

    /**
     * Draws all uncollected items on the grid.
     * 
     * @param grid the grid to draw on
     * @param items the items to render
     */
    private static void drawItems(char[][] grid, List<Item> items) {
        for (Item item : items) {
            if (!item.isCollected()) {
                put(grid, item.getPosition(), item.getSymbol());
            }
        }
    }

    /**
     * Draws all ghosts on the grid.
     * 
     * @param grid the grid to draw on
     * @param ghosts the ghosts to render
     */
    private static void drawGhosts(char[][] grid, List<Ghost> ghosts) {
        for (Ghost ghost : ghosts) {
            put(grid, ghost.getPosition(), ghost.getSymbol());
        }
    }

    /**
     * Draws the player on the grid (drawn last so it appears on top).
     * 
     * @param grid the grid to draw on
     * @param player the player to render
     */
    private static void drawPlayer(char[][] grid, Player player) {
        put(grid, player.getPosition(), player.getSymbol());
    }

    /**
     * Converts a 2D character grid to a string representation.
     * 
     * @param grid the grid to convert
     * @return string with each row on a separate line
     */
    private static String gridToString(char[][] grid) {
        StringBuilder sb = new StringBuilder();
        for (char[] row : grid) {
            sb.append(new String(row)).append('\n');
        }
        return sb.toString();
    }

    /**
     * Places a character symbol at the specified position on the grid.
     * 
     * @param grid the grid to modify
     * @param position the position to place the symbol
     * @param symbol the character to place
     */
    private static void put(char[][] grid, Position position, char symbol) {
        grid[position.getRow()][position.getCol()] = symbol;
    }
}
