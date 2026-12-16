package mazequest;

import java.util.*;
import mazequest.controller.*;
import mazequest.level.*;
import mazequest.model.*;

/** Plays level 1 many times with a simple bot to see that the game can be won and lost. */
public class Simulation {
    public static void main(String[] a) throws Exception {
        LevelLoader loader = new LevelLoader();
        List<String> layout = loader.readLayout("resources/level1.txt");
        int games = 1000, wins = 0, losses = 0, unfinished = 0; long winTurns = 0, loseTurns = 0;
        for (int g = 0; g < games; g++) {
            GameController c = new GameController(layout);
            int turns = 0;
            while (c.getState() == GameState.RUNNING && turns < 400) {
                c.handleMove(nextMove(c.getLevel()));
                turns++;
            }
            if (c.getState() == GameState.WON) { wins++; winTurns += turns; }
            else if (c.getState() == GameState.LOST) { losses++; loseTurns += turns; }
            else unfinished++;
        }
        System.out.println("games=" + games + " wins=" + wins + " losses=" + losses + " unfinished=" + unfinished);
        System.out.println("avgTurnsToWin=" + (wins == 0 ? 0 : winTurns / (double) wins));
        System.out.println("avgTurnsToLose=" + (losses == 0 ? 0 : loseTurns / (double) losses));
    }

    // BFS to the nearest uncollected item, avoiding cells next to a ghost when possible.
    static Direction nextMove(Level lv) {
        Maze m = lv.getMaze(); Position start = lv.getPlayer().getPosition();
        Set<Position> danger = new HashSet<>();
        for (Ghost gh : lv.getGhosts()) { danger.add(gh.getPosition()); danger.addAll(m.getWalkableNeighbors(gh.getPosition())); }
        for (boolean avoid : new boolean[]{true, false}) {
            Map<Position, Direction> first = new HashMap<>(); Deque<Position> q = new ArrayDeque<>(); Set<Position> seen = new HashSet<>();
            q.add(start); seen.add(start);
            while (!q.isEmpty()) {
                Position p = q.poll();
                if (!p.equals(start) && lv.getItemAt(p) != null) return first.get(p);
                for (Direction d : Direction.values()) {
                    Position n = p.translate(d);
                    if (!m.isWalkable(n) || seen.contains(n) || (avoid && danger.contains(n))) continue;
                    seen.add(n); first.put(n, p.equals(start) ? d : first.get(p)); q.add(n);
                }
            }
        }
        return Direction.UP;
    }
}
