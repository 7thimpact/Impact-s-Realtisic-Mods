package com.impact.realisticcrafting.lang;

import com.impact.realisticcrafting.CraftingMod;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The next-step tooltip of every Crafting item but the loose ones (which say how to hammer them): what it goes on to
 * make. Keyed by hint name: the item's path, or a shared name
 * for families ({@code pebble}, {@code sheet}, {@code banner_cloth}, {@code wooden_tool_head}, {@code stone_tool_head}).
 */
public final class CraftingHints {
    public static final String NEXT_TITLE_KEY = "tooltip." + CraftingMod.MOD_ID + ".hint.next_title";
    static final Map<String, String> ENGLISH = buildEnglish();

    private CraftingHints() {
    }

    public static boolean has(String hintName) {
        return ENGLISH.containsKey(hintName);
    }

    public static String nextKey(String hintName) {
        return "tooltip." + CraftingMod.MOD_ID + ".next." + hintName;
    }

    private static Map<String, String> buildEnglish() {
        Map<String, String> hints = new LinkedHashMap<>();
        hints.put("pebble", "trim planks, hammer loose tools; 9 make their stone");
        hints.put("makeshift_table", "crafting with non-metal parts; place it and craft");
        hints.put("makeshift_stone_table", "iron, copper and redstone recipes");
        hints.put("trimmed_planks", "Trimmed Sticks, panels, frames, buckets, Chest Tops");
        hints.put("trimmed_stick", "tool handles, frames, Bow Staves, ladders, fences");
        hints.put("wooden_panel", "doors, trapdoors, signs, Boat Hulls, shields");
        hints.put("wooden_frame", "Bed Frames, bookshelves, workstations");
        hints.put("fence_post", "fences and fence gates");
        hints.put("boat_hull", "a loose boat with an Oar, then hammer it");
        hints.put("oar", "boats and rafts");
        hints.put("chest_top", "chests, barrels, beehives");
        hints.put("wooden_bucket", "scoop water, or (unused) chests, barrels and the Dye Vat");
        hints.put("wooden_water_bucket", "pour it, or fill a Dye Vat");
        hints.put("wood_scraps", "burns in a furnace, goes in a composter");
        hints.put("shaped_stone", "Stone Hinges, Stone Casings, stone tool heads");
        hints.put("stone_hinge", "chests, doors, trapdoors, gates, levers");
        hints.put("stone_casing", "furnaces, droppers, observers, pistons");
        hints.put("stone_base", "repeaters, comparators, stonecutters");
        hints.put("mortar", "brick blocks, flower pots, concrete powder");
        hints.put("wooden_tool_head", "set it on Trimmed Sticks for a loose tool");
        hints.put("stone_tool_head", "set it on Trimmed Sticks for a loose tool");
        hints.put("twine", "ladders, bows, leads, books, candles, sewing");
        hints.put("string_clump", "2 String Clumps make wool");
        hints.put("leather_strip", "item frames and books");
        hints.put("leather_panel", "leather armor and horse armor");
        hints.put("flint_arrowhead", "arrows and fletching tables");
        hints.put("bow_stave", "bows and crossbows");
        hints.put("bone_needle", "sewing: sheets, comforters, banners, books, leather");
        hints.put("flint_chisel", "cutting stone: slabs, stairs, walls, bricks");
        hints.put("iron_chisel", "cutting stone, and it lasts longer");
        hints.put("iron_saw", "wood cuts, glass panes, double trimming");
        hints.put("iron_hammer", "quick hammering, Iron Plates and Rivets");
        hints.put("iron_tweezers", "Redstone Mechanisms and the Crafting Table");
        hints.put("iron_plate", "buckets, minecarts, hinges, Piston Heads");
        hints.put("iron_rod", "rails, iron bars, Iron Wheels, lanterns");
        hints.put("iron_rivets", "Iron Hinges, chains, shields, mechanisms");
        hints.put("iron_hinge", "iron doors and iron trapdoors");
        hints.put("iron_wheel", "minecarts");
        hints.put("redstone_mechanism", "pistons, droppers, dispensers");
        hints.put("piston_head", "pistons");
        hints.put("paper_pulp", "3 Paper Pulp make paper");
        hints.put("unfired_bucket_mold", "fire it in a furnace");
        hints.put("bucket_mold", "3 iron ingots in the other hand, then use it");
        hints.put("filled_bucket_mold", "melt it in a furnace or blast furnace");
        hints.put("molten_bucket_mold", "cool it in water for a bucket and the mold");
        hints.put("dye_vat", "fill with water and dye, then dip items");
        hints.put("bed_frame", "place it, then lay a Comforter and a Sheet");
        hints.put("comforter", "the middle layer of a bed");
        hints.put("sheet", "the top layer of a bed; its color is the bed's");
        hints.put("banner_cloth", "a banner, on a Trimmed Stick");
        return hints;
    }
}
