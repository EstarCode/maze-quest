package mazequest.model;

/** An immutable cell position given by a row and a column. */
public final class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }

    public int getCol() { return col; }

    /** Returns a new Position one cell away in the given direction. */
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

    /**
     * Returns a hash code combining row and column.
     * Uses 31 as the multiplier (standard prime for hash functions).
     */
    @Override
    public int hashCode() { return 31 * row + col; }

    @Override
    public String toString() { return "(" + row + ", " + col + ")"; }
}
