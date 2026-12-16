package mazequest;

import java.util.*;
import mazequest.controller.*;
import mazequest.level.*;
import mazequest.model.*;

/** Prints the board as text so that states of a game can be shown in the report. */
public class BoardDump {
    static String board(GameController c) {
        Level lv = c.getLevel(); Maze m = lv.getMaze();
        char[][] g = new char[m.getRows()][m.getCols()];
        for (int r = 0; r < g.length; r++) for (int col = 0; col < g[0].length; col++) g[r][col] = m.isWall(r, col) ? '#' : '.';
        for (Item i : lv.getItems()) if (!i.isCollected()) g[i.getPosition().getRow()][i.getPosition().getCol()] = i.getSymbol();
        for (Ghost x : lv.getGhosts()) g[x.getPosition().getRow()][x.getPosition().getCol()] = 'G';
        g[lv.getPlayer().getPosition().getRow()][lv.getPlayer().getPosition().getCol()] = 'P';
        StringBuilder sb = new StringBuilder();
        for (char[] row : g) sb.append(new String(row)).append('\n');
        return sb.toString();
    }

    public static void main(String[] a) throws Exception {
        LevelLoader loader = new LevelLoader();
        GameController c1 = new GameController(loader.readLayout("resources/level1.txt"));
        System.out.println("LEVEL1 START score=" + c1.getLevel().getPlayer().getScore() + " items=" + c1.getLevel().getRemainingItems() + " state=" + c1.getState());
        System.out.print(board(c1));
        GameController c = new GameController(Arrays.asList("#########", "#Po.o.*.#", "#########", "#G#######", "#########"));
        for (int i = 0; i <= 5; i++) {
            if (i > 0) c.handleMove(Direction.RIGHT);
            System.out.println("SCRIPT move=" + i + " score=" + c.getLevel().getPlayer().getScore() + " items=" + c.getLevel().getRemainingItems() + " state=" + c.getState());
            System.out.print(board(c).split("\n")[1] + "\n");
        }
    }
}
