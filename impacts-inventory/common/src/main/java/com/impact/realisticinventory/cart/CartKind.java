package com.impact.realisticinventory.cart;

import com.impact.realisticinventory.config.InventoryServerConfig;

/**
 * The carts: two wheelbarrows, pushed in front of the player at walking pace, and the Wagon, pulled behind a player
 * (slowly) or a horse in a Harness (at full speed).
 */
public enum CartKind {
    WOODEN_WHEELBARROW("wooden_wheelbarrow", false),
    METAL_WHEELBARROW("metal_wheelbarrow", false),
    WAGON("wagon", true);

    /** Every cart's inventory is allocated this big; the config picks how many rows of it show. */
    public static final int MAXIMUM_SLOTS = 54;
    public static final int SLOTS_PER_ROW = 9;
    private static final double WHEELBARROW_REACH = 1.4;
    private static final double PLAYER_WAGON_GAP = 2.2;
    private static final double HORSE_WAGON_GAP = 3.0;

    public final String path;
    /** Pulled behind (the Wagon) rather than pushed in front (the wheelbarrows). */
    public final boolean isPulled;

    CartKind(String path, boolean isPulled) {
        this.path = path;
        this.isPulled = isPulled;
    }

    public int rows() {
        InventoryServerConfig.CartSettings settings = InventoryServerConfig.get().carts;
        return switch (this) {
            case WOODEN_WHEELBARROW -> settings.woodenWheelbarrowRows.get();
            case METAL_WHEELBARROW -> settings.metalWheelbarrowRows.get();
            case WAGON -> settings.wagonRows.get();
        };
    }

    /** How far from whoever moves it the cart rides: in front for a wheelbarrow, behind for the Wagon. */
    public double offset(boolean isHorsePulling) {
        if (!isPulled) {
            return WHEELBARROW_REACH;
        }
        return isHorsePulling ? -HORSE_WAGON_GAP : -PLAYER_WAGON_GAP;
    }
}
