package mazequest.model;

/** The player-controlled character. */
public class Player extends GameEntity {
    private int score;

    public Player(Position position) {
        super(position);
    }

    /**
     * Attempts to move one cell in the given direction if the target is walkable.
     * 
     * @param direction the direction to move (must not be null)
     * @param maze the maze to check walkability (must not be null)
     * @return true if the player moved, false if the target is blocked
     * @throws NullPointerException if direction or maze is null
     */
    public boolean tryMove(Direction direction, Maze maze) {
        Position target = getPosition().translate(direction);
        return tryMoveTo(target, maze);
    }

    /**
     * Adds points to the player's score.
     * 
     * @param points the points to add (must be non-negative)
     * @throws IllegalArgumentException if points is negative
     */
    public void addScore(int points) {
        if (points < 0) throw new IllegalArgumentException("Points cannot be negative: " + points);
        score += points;
    }

    public int getScore() { return score; }

    @Override
    public char getSymbol() { return 'P'; }
}
