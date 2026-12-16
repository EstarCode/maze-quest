package mazequest.model;

/** Gem collectible worth 50 points. */
public class Gem extends Item {
    private static final int VALUE = 50;

    public Gem(Position position) { super(position); }

    @Override
    protected void applyEffect(Player player) { player.addScore(VALUE); }

    @Override
    public char getSymbol() { return '*'; }

    public static int getValue() { return VALUE; }
}
