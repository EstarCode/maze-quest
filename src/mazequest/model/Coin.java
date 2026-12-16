package mazequest.model;

/** A coin worth 10 points. */
public class Coin extends Item {
    private static final int VALUE = 10;

    public Coin(Position position) { super(position); }

    @Override
    protected void applyEffect(Player player) { player.addScore(VALUE); }

    @Override
    public char getSymbol() { return 'o'; }

    /** Returns the point value of a coin. */
    public static int getValue() { return VALUE; }
}
