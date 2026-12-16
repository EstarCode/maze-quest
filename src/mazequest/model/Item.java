package mazequest.model;

/** A collectible item. Subclasses define the effect of collecting it. */
public abstract class Item extends GameEntity {
    private boolean collected;

    protected Item(Position position) {
        super(position);
    }

    /** Applies the effect once and marks the item as collected. */
    public final void collect(Player player) {
        if (collected) return;
        applyEffect(player);
        collected = true;
    }

    protected abstract void applyEffect(Player player);

    public boolean isCollected() { return collected; }
}
