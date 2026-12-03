package com.impact.realisticinventory.lock;

import com.impact.realisticinventory.chest.ChestMaterial;

/**
 * The Keyed Chests: one of each chest material. The wooden one is a vanilla chest with a lock; the others are the
 * plain material chests ({@link com.impact.realisticinventory.chest.Chests}) with a lock. Obsidian and Netherite ones
 * shrug off explosions, and the Netherite one also fire.
 */
public enum KeyedChestKind {
    WOODEN("keyed_chest", ChestMaterial.WOOD),
    STONE("stone_keyed_chest", ChestMaterial.STONE),
    IRON("iron_keyed_chest", ChestMaterial.IRON),
    NETHERITE("netherite_keyed_chest", ChestMaterial.NETHERITE),
    OBSIDIAN("obsidian_keyed_chest", ChestMaterial.OBSIDIAN);

    public final String path;
    public final ChestMaterial material;

    KeyedChestKind(String path, ChestMaterial material) {
        this.path = path;
        this.material = material;
    }

    /** The chest texture's name: {@code keyed} for the wooden one, {@code <material>_keyed} for the rest. */
    public String textureName() {
        return material == ChestMaterial.WOOD ? "keyed" : material.path + "_keyed";
    }
}
