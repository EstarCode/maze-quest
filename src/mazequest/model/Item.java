package mazequest.model;

/** Collectible item with configurable effect via Template Method pattern. */
public abstract class Item extends GameEntity {
    private boolean collected;

    protected Item(Position position) {
        super(position);
    }

    // Collects item and applies effect once; subsequent calls are ignored.
    public final void collect(Player player) {
        if (collected) return;
        applyEffect(player);
        collected = true;
    }

    // Template method hook for subclass-specific effects.
    protected abstract void applyEffect(Player player);

    public boolean isCollected() { return collected; }
}
