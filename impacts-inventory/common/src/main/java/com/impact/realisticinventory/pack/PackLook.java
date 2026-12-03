package com.impact.realisticinventory.pack;

/**
 * How a pack is drawn: its worn and placed model, and the textures it shares with the other packs of that look
 * ({@code textures/item/<look>.png} and {@code textures/entity/pack/<look>.png}, each with an {@code _overlay}).
 */
public enum PackLook {
    /** A small bag on a strap. */
    SATCHEL("satchel"),
    BACKPACK("backpack"),
    FRAME_PACK("frame_pack"),
    /** A long roll on light posts. */
    EXPLORERS_PACK("explorers_pack"),
    /** Deep, with three pockets and a bedroll. */
    EXPEDITION_PACK("expedition_pack"),
    NETHERITE_PACK("netherite_pack"),
    /** A backpack under a shulker-shell lid. */
    ENDER_PACK("ender_pack");

    private final String textureName;

    PackLook(String textureName) {
        this.textureName = textureName;
    }

    public String textureName() {
        return textureName;
    }
}
