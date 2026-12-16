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

/** Text-based UI: w/a/s/d to move, r to restart, q to quit. */
public class ConsoleApp {

    public static void main(String[] args) {
        String path = args.length > 0 ? args[0] : "resources/level1.txt";
        try {
            List<String> layout = new LevelLoader().readLayout(path);
            run(new GameController(layout), new Scanner(System.in));
        } catch (LevelLoadException e) {
            System.err.println("Cannot start: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(GameController game, Scanner in) throws LevelLoadException {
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

    static String render(Level level) {
        char[][] grid = initializeGrid(level.getMaze());
        drawItems(grid, level.getItems());
        drawGhosts(grid, level.getGhosts());
        drawPlayer(grid, level.getPlayer());
        return gridToString(grid);
    }

    private static char[][] initializeGrid(Maze maze) {
        char[][] grid = new char[maze.getRows()][maze.getCols()];
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                grid[r][c] = maze.isWall(r, c) ? '#' : '.';
            }
        }
        return grid;
    }

    private static void drawItems(char[][] grid, List<Item> items) {
        for (Item item : items) {
            if (!item.isCollected()) {
                put(grid, item.getPosition(), item.getSymbol());
            }
        }
    }

    private static void drawGhosts(char[][] grid, List<Ghost> ghosts) {
        for (Ghost ghost : ghosts) {
            put(grid, ghost.getPosition(), ghost.getSymbol());
        }
    }

    private static void drawPlayer(char[][] grid, Player player) {
        put(grid, player.getPosition(), player.getSymbol());
    }

    private static String gridToString(char[][] grid) {
        StringBuilder sb = new StringBuilder();
        for (char[] row : grid) {
            sb.append(new String(row)).append('\n');
        }
        return sb.toString();
    }

    private static void put(char[][] grid, Position position, char symbol) {
        grid[position.getRow()][position.getCol()] = symbol;
    }
}
