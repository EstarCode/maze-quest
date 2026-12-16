package mazequest.model;

import java.util.ArrayList;
import java.util.List;

/** The grid of walls and open paths. It decides whether a cell can be entered. */
public class Maze {
    /** Order used when neighbors are listed and when distances are tied. */
    private static final Direction[] ORDER =
            {Direction.UP, Direction.LEFT, Direction.DOWN, Direction.RIGHT};

    private final int rows;
    private final int cols;
    private final boolean[][] walls;

    public Maze(boolean[][] walls) {
        if (walls == null || walls.length == 0 || walls[0].length == 0) {
            throw new IllegalArgumentException("The maze must have at least one cell.");
        }
        for (boolean[] row : walls) {
            if (row.length != walls[0].length) {
                throw new IllegalArgumentException("All rows of the maze must have the same length.");
            }
        }
        this.rows = walls.length;
        this.cols = walls[0].length;
        this.walls = new boolean[rows][cols];
        for (int r = 0; r < rows; r++) {
            this.walls[r] = walls[r].clone();
        }
    }

    public int getRows() { return rows; }

    public int getCols() { return cols; }

    public boolean isInside(Position position) {
        return position.getRow() >= 0 && position.getRow() < rows
                && position.getCol() >= 0 && position.getCol() < cols;
    }

    public boolean isWalkable(Position position) {
        return isInside(position) && !walls[position.getRow()][position.getCol()];
    }

    public boolean isWalkable(int row, int col) {
        return isWalkable(new Position(row, col));
    }

    public boolean isWall(int row, int col) {
        return !isWalkable(row, col);
    }

    /** Walkable neighbors in the order up, left, down, right. */
    public List<Position> getWalkableNeighbors(Position position) {
        List<Position> result = new ArrayList<>();
        for (Direction d : ORDER) {
            Position next = position.translate(d);
            if (isWalkable(next)) result.add(next);
        }
        return result;
    }
}
