package com.impact.realisticfood.ice;

import com.impact.realisticfood.registry.FoodItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

/** The two bowls ice cubes are frozen in: a vanilla wooden bowl and Food's Glass Bowl, each filled with water, then with ice. */
public enum IceBowl {
    WOODEN("bowl_of_water", "bowl_of_ice_cubes", () -> Items.BOWL),
    GLASS("glass_bowl_of_water", "glass_bowl_of_ice_cubes", FoodItems::glassBowl);

    public final String waterItemPath;
    public final String iceItemPath;
    private final Supplier<Item> emptyBowl;

    IceBowl(String waterItemPath, String iceItemPath, Supplier<Item> emptyBowl) {
        this.waterItemPath = waterItemPath;
        this.iceItemPath = iceItemPath;
        this.emptyBowl = emptyBowl;
    }

    public Item emptyBowl() {
        return emptyBowl.get();
    }

    public Item waterBowl() {
        return FoodItems.waterBowl(this);
    }

    public Item iceBowl() {
        return FoodItems.iceBowl(this);
    }
}
