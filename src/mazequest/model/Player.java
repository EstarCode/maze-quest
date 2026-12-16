package mazequest.model;

/** Player-controlled character. */
public class Player extends GameEntity {
    private int score;

    public Player(Position position) {
        super(position);
    }

    // Attempts to move player in specified direction if path is walkable.
    public boolean tryMove(Direction direction, Maze maze) {
        Position target = getPosition().translate(direction);
        return tryMoveTo(target, maze);
    }

    // Adds points to player score.
    public void addScore(int points) {
        if (points < 0) throw new IllegalArgumentException("Points cannot be negative: " + points);
        score += points;
    }

    public int getScore() { return score; }

    @Override
    public char getSymbol() { return 'P'; }
}
