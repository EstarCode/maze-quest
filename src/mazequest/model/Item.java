package mazequest.model;

/** Collectible item with configurable effect. */
public abstract class Item extends GameEntity {
    private boolean collected;

    protected Item(Position position) {
        super(position);
    }

    public final void collect(Player player) {
        if (collected) return;
        applyEffect(player);
        collected = true;
    }

    protected abstract void applyEffect(Player player);

    public boolean isCollected() { return collected; }
}
