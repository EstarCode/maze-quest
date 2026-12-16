package mazequest.model;

/** Base class for entities that occupy maze cells. */
public abstract class GameEntity {
    private Position position;

    protected GameEntity(Position position) {
        this.position = position;
    }

    public Position getPosition() { return position; }

    protected void setPosition(Position position) { this.position = position; }

    // Attempts to move entity to target position if walkable.
    protected boolean tryMoveTo(Position target, Maze maze) {
        if (!maze.isWalkable(target)) return false;
        setPosition(target);
        return true;
    }

    public abstract char getSymbol();

    @Override
    public String toString() { return getSymbol() + " at " + position; }
}
