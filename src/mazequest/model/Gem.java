package mazequest.model;

/** A gem worth 50 points. */
public class Gem extends Item {
    private static final int VALUE = 50;

    public Gem(Position position) { super(position); }

    @Override
    protected void applyEffect(Player player) { player.addScore(VALUE); }

    @Override
    public char getSymbol() { return '*'; }

    /** Returns the point value of a gem. */
    public static int getValue() { return VALUE; }
}
