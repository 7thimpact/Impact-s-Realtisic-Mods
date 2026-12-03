package com.impact.realisticinventory.cart;

import com.impact.realisticinventory.config.InventoryServerConfig;

/**
 * The carts: three wheelbarrows (wood, copper, iron), pushed in front of the player, and the Wagon, pulled behind a
 * saddled mob (or a player, slowly). The iron wheelbarrow keeps its old ID, {@code metal_wheelbarrow}, so old worlds keep theirs.
 */
public enum CartKind {
    WOODEN_WHEELBARROW("wooden_wheelbarrow", false),
    COPPER_WHEELBARROW("copper_wheelbarrow", false),
    METAL_WHEELBARROW("metal_wheelbarrow", false),
    WAGON("wagon", true);

    /** Every cart's inventory is allocated this big; the config picks how many rows of it show. */
    public static final int MAXIMUM_SLOTS = 54;
    public static final int SLOTS_PER_ROW = 9;
    private static final double WHEELBARROW_REACH = 1.4;
    private static final double PLAYER_WAGON_GAP = 2.2;
    private static final double MOUNT_WAGON_GAP = 3.0;

    public final String path;
    /** Pulled behind (the Wagon) rather than pushed in front (the wheelbarrows). */
    public final boolean isPulled;

    CartKind(String path, boolean isPulled) {
        this.path = path;
        this.isPulled = isPulled;
    }

    /** Only the Wagon has a deck for blocks ({@link WagonDeck}). */
    public boolean hasDeck() {
        return this == WAGON;
    }

    public int rows() {
        InventoryServerConfig.CartSettings settings = InventoryServerConfig.get().carts;
        return switch (this) {
            case WOODEN_WHEELBARROW -> settings.woodenWheelbarrowRows.get();
            case COPPER_WHEELBARROW -> settings.copperWheelbarrowRows.get();
            case METAL_WHEELBARROW -> settings.metalWheelbarrowRows.get();
            case WAGON -> settings.wagonRows.get();
        };
    }

    /** How much weight it takes to slow this cart's mover by the full {@code carts.slownessPerWeight} step: better wheels carry more. */
    public double strength() {
        InventoryServerConfig.CartSettings settings = InventoryServerConfig.get().carts;
        return switch (this) {
            case WOODEN_WHEELBARROW -> settings.woodenWheelbarrowStrength.get();
            case COPPER_WHEELBARROW -> settings.copperWheelbarrowStrength.get();
            case METAL_WHEELBARROW -> settings.metalWheelbarrowStrength.get();
            case WAGON -> settings.wagonStrength.get();
        };
    }

    /** How far from whoever moves it the cart rides: in front for a wheelbarrow, behind for the Wagon. */
    public double offset(boolean isMountPulling) {
        if (!isPulled) {
            return WHEELBARROW_REACH;
        }
        return isMountPulling ? -MOUNT_WAGON_GAP : -PLAYER_WAGON_GAP;
    }
}
