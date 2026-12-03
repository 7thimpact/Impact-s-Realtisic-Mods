package com.impact.realisticinventory.lock;

/** The Keyed Chests: a wooden one, and Netherite and Obsidian ones that shrug off explosions (the Netherite one also fire). */
public enum KeyedChestKind {
    WOODEN("keyed_chest", false, false),
    NETHERITE("netherite_keyed_chest", true, true),
    OBSIDIAN("obsidian_keyed_chest", true, false);

    public final String path;
    public final boolean isBlastProof;
    public final boolean isFireproof;

    KeyedChestKind(String path, boolean isBlastProof, boolean isFireproof) {
        this.path = path;
        this.isBlastProof = isBlastProof;
        this.isFireproof = isFireproof;
    }
}
