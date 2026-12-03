package com.impact.realisticfood.registry;

import com.impact.lib.ResourceIds;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.food.FoodStyle;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Food's item tags (spec, "Tags"). */
public final class FoodTags {
    public static final TagKey<Item> KNIVES = itemTag("knives");
    /** Raw meat cuts and pieces, so a soup can ask for "any cut". */
    public static final TagKey<Item> MEAT_CUTS = itemTag("meat_cuts");
    /** Raw fish fillets, so a soup can ask for "any fillet". */
    public static final TagKey<Item> FISH_FILLETS = itemTag("fish_fillets");

    public static final TagKey<Item> DRIED_FOODS = itemTag("dried_foods");
    public static final TagKey<Item> TOASTED_FOODS = itemTag("toasted_foods");
    public static final TagKey<Item> BOILED_FOODS = itemTag("boiled_foods");
    public static final TagKey<Item> BAKED_FOODS = itemTag("baked_foods");
    public static final TagKey<Item> SEARED_FOODS = itemTag("seared_foods");
    /** Every roasted, baked, seared, dried and boiled food. */
    public static final TagKey<Item> STYLED_FOODS = itemTag("styled_foods");
    /** Styled foods plus Food's other finished foods (eggs, doughs' results, Burnt Food, Mush), for the overcooking rules and achievements. */
    public static final TagKey<Item> FINISHED_FOODS = itemTag("finished_foods");

    /** Raw meat and fish, with their raw pieces: they spoil fastest. */
    public static final TagKey<Item> RAW_RISKY = itemTag("raw_risky");
    /** Raw food that makes you sick until it's cooked: raw meat and its pieces, plus everything always unsafe. Pack makers can add or remove foods. */
    public static final TagKey<Item> DANGEROUSLY_RAW = itemTag("dangerously_raw");
    /** Food that makes you sick however it's cooked: pufferfish, poisonous potatoes, rotten flesh and spider eyes, raw or cooked. */
    public static final TagKey<Item> ALWAYS_UNSAFE = itemTag("always_unsafe");
    /** Every bowl soup and stew Food adds (not vanilla's, which Vitality gives its own values). Vitality reads it. */
    public static final TagKey<Item> SOUPS = itemTag("soups");
    /** Bowls a ready soup can be ladled into: vanilla's bowl, and any a pack adds. */
    public static final TagKey<Item> BOWLS = itemTag("bowls");
    /** Items that spoil besides every edible item (empty by default). */
    public static final TagKey<Item> SPOILS = itemTag("spoils");
    /** Edible items that never spoil: honey, golden food, and what's already rotten. */
    public static final TagKey<Item> NEVER_SPOILS = itemTag("never_spoils");
    /** Meat and fish, which spoil into Rotten Flesh. */
    public static final TagKey<Item> SPOILS_TO_ROTTEN_FLESH = itemTag("spoils_to_rotten_flesh");
    /** Soups and stews in a bowl, which spoil into a Spoiled Stew (eating it gives the bowl back). */
    public static final TagKey<Item> SPOILS_IN_BOWL = itemTag("spoils_in_bowl");
    /** Ice that melts away over time: ice cubes and bowls of ice cubes. */
    public static final TagKey<Item> MELTS = itemTag("melts");

    /** Blocks that heat a Cooking Slab set on top of them: lava, fire and campfires (only while lit). */
    public static final TagKey<Block> COOKING_SLAB_HEAT_SOURCES = TagKey.create(Registries.BLOCK, ResourceIds.of(FoodMod.MOD_ID, "cooking_slab_heat_sources"));

    private FoodTags() {
    }

    public static TagKey<Item> styledFoods(FoodStyle style) {
        return switch (style) {
            case DRIED -> DRIED_FOODS;
            case TOASTED -> TOASTED_FOODS;
            case BOILED -> BOILED_FOODS;
            case BAKED -> BAKED_FOODS;
            case SEARED -> SEARED_FOODS;
        };
    }

    private static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, ResourceIds.of(FoodMod.MOD_ID, path));
    }
}
