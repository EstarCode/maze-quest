package mazequest.model;

/** Common state and behavior of everything that stands on a cell of the maze. */
public abstract class GameEntity {
    private Position position;

    protected GameEntity(Position position) {
        this.position = position;
    }

    public Position getPosition() { return position; }

    protected void setPosition(Position position) { this.position = position; }

    /**
     * Attempts to move to the target position if it is walkable.
     * Returns true if the entity moved, false if the target is blocked.
     * 
     * @param target the target position (must not be null)
     * @param maze the maze to check walkability (must not be null)
     * @return true if movement succeeded, false otherwise
     * @throws NullPointerException if target or maze is null
     */
    protected boolean tryMoveTo(Position target, Maze maze) {
        if (!maze.isWalkable(target)) {
            return false;
        }
        setPosition(target);
        return true;
    }

    /** The character that represents this entity on the board. */
    public abstract char getSymbol();

    @Override
    public String toString() { return getSymbol() + " at " + position; }
}
