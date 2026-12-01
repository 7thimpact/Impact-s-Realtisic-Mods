package com.impact.realisticvitality.registry;

import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.VitalityMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Vitality's tags, and the other mods' tags it fills. */
public final class VitalityTags {
    /** Blocks that put soot in the water they touch (below and on the sides): water by them is Dirty, or Filthy among several. */
    public static final TagKey<Block> DIRTIES_WATER = TagKey.create(Registries.BLOCK, ResourceIds.of(VitalityMod.MOD_ID, "dirties_water"));
    /** Thin Air: headwear that protects in yellow air. */
    public static final TagKey<Item> BREATHING_EQUIPMENT = TagKey.create(Registries.ITEM, ResourceIds.of(VitalityMod.THIN_AIR_MOD_ID, "breathing_equipment"));
    /** Thin Air: headwear that protects in red air. */
    public static final TagKey<Item> HEAVY_BREATHING_EQUIPMENT = TagKey.create(Registries.ITEM,
            ResourceIds.of(VitalityMod.THIN_AIR_MOD_ID, "heavy_breathing_equipment"));

    private VitalityTags() {
    }
}
