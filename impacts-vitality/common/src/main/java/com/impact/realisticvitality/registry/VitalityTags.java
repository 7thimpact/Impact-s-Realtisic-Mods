package com.impact.realisticvitality.registry;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.VitalityMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Vitality's item tags, and the shared tags it fills. */
public final class VitalityTags {
    /** Costs thirst to eat, and can't be eaten while Hot. */
    public static final TagKey<Item> DRY_FOODS = item("dry_foods");
    /** Moist foods are never refused as dry, even when also tagged dry (boiled bread, every melon, the soggy cookie). */
    public static final TagKey<Item> MOIST_FOODS = item("moist_foods");
    /** Everything Vitality lets you drink: its water bottles, its containers and (with Crafting) the Water-filled Wooden Bucket. */
    public static final TagKey<Item> DRINKS = item("drinks");
    /** Bowl soups and stews: they hydrate and warm you. */
    public static final TagKey<Item> SOUPS = item("soups");
    /** Fruit and vegetables that give a little thirst. */
    public static final TagKey<Item> JUICY_FOODS = item("juicy_foods");
    /** Armor that keeps you warm: leather by default. */
    public static final TagKey<Item> WARM_ARMOR = item("warm_armor");
    /** Armor that breathes and cools: chainmail by default. */
    public static final TagKey<Item> COOLING_ARMOR = item("cooling_armor");
    /** Metal armor that makes both heat and cold worse: iron by default. */
    public static final TagKey<Item> CONDUCTIVE_ARMOR = item("conductive_armor");
    /** Armor made for the cold, warmer than leather: the fur set by default. */
    public static final TagKey<Item> VERY_WARM_ARMOR = item("very_warm_armor");
    /** Armor made for the heat, cooler than chainmail: the linen set by default. */
    public static final TagKey<Item> VERY_COOLING_ARMOR = item("very_cooling_armor");
    /** Thread the Sewing Table sews with: string, and Crafting's Twine as an optional entry. */
    public static final TagKey<Item> SEWING_THREAD = item("sewing_thread");
    /** Packs heavy enough to make exertion thirstier when worn on the back (Inventory's Frame Pack, as an optional entry). */
    public static final TagKey<Item> HEAVY_PACKS = item("heavy_packs");
    /** Blocks that put soot in the water they touch (below and on the sides): water by them is Dirty, or Filthy among several. */
    public static final TagKey<Block> DIRTIES_WATER = TagKey.create(Registries.BLOCK, ResourceIds.of(VitalityMod.MOD_ID, "dirties_water"));
    /** Lib's shared tag: anything that works as a water bottle in recipes. */
    public static final TagKey<Item> WATER_BOTTLES = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "water_bottles"));

    private VitalityTags() {
    }

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, ResourceIds.of(VitalityMod.MOD_ID, path));
    }
}
