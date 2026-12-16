package mazequest.model;

/** Immutable cell position using row and column coordinates. */
public final class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    // Returns new position moved one cell in given direction.
    public Position translate(Direction direction) {
        return new Position(row + direction.getRowDelta(), col + direction.getColDelta());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Position)) return false;
        Position p = (Position) other;
        return row == p.row && col == p.col;
    }

    @Override
    public int hashCode() { return 31 * row + col; }

    @Override
    public String toString() { return "(" + row + ", " + col + ")"; }
}
