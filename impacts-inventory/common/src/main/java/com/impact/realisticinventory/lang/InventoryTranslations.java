package com.impact.realisticinventory.lang;

import com.impact.lib.advancement.ImpactsAdvancementBuilder;
import com.impact.lib.registry.CreativeTabs;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.advancement.InventoryAdvancements;
import com.impact.realisticinventory.pack.PackEnchantments;
import com.impact.realisticinventory.pack.PackKind;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Inventory's translation keys and their English text. Data generation writes {@link #ENGLISH} to en_us.json. */
public final class InventoryTranslations {
    public static final String POCKETS_FULL = "message.impactsinventory.pockets_full";
    public static final String OPEN_PACK_KEY = "key.impactsinventory.open_pack";
    public static final String OPEN_CHEST_PACK_KEY = "key.impactsinventory.open_chest_pack";
    public static final String SORT_PACK_BUTTON = "button.impactsinventory.sort_pack";
    public static final String WORN_PACKS_TITLE = "container.impactsinventory.worn_packs";
    public static final String TOO_BIG_FOR_CHEST = "message.impactsinventory.too_big_for_chest";
    public static final String CHEST_PACK_HINT_TOOLTIP = "tooltip.impactsinventory.chest_pack_hint";
    public static final String SATCHEL = "item.impactsinventory.satchel";
    public static final String BACKPACK = "item.impactsinventory.backpack";
    public static final String FRAME_PACK = "item.impactsinventory.frame_pack";
    public static final String PLACED_PACK = "block.impactsinventory.placed_pack";
    public static final String SLOTS_USED_TOOLTIP = "tooltip.impactsinventory.slots_used";
    public static final String STACK_TOOLTIP = "tooltip.impactsinventory.stack";
    public static final String MORE_STACKS_TOOLTIP = "tooltip.impactsinventory.more_stacks";
    /** The translation key of a pack enchantment's name. */
    public static String enchantmentKey(PackEnchantments.Kind kind) {
        return "enchantment." + InventoryMod.MOD_ID + "." + kind.path();
    }

    public static final String PACK_SLOWNESS_TOOLTIP = "tooltip.impactsinventory.pack_slowness";
    public static final String WEIGHTLESS_PACK_TOOLTIP = "tooltip.impactsinventory.weightless_pack";
    public static final String WEIGHT_READOUT = "container.impactsinventory.weight";
    public static final String WEIGHT_LABEL = "container.impactsinventory.weight_label";
    public static final String HEAVY_LOAD = "hud.impactsinventory.heavy_load";
    public static final String FIREPROOF_TOOLTIP = "tooltip.impactsinventory.fireproof";
    public static final String ENDER_PACK_TOOLTIP = "tooltip.impactsinventory.ender_pack";
    public static final String PACK_HINT_TOOLTIP = "tooltip.impactsinventory.pack_hint";
    /** Minecraft names a tab after its root; this key is for tools that list tabs by mod. */
    public static final String ADVANCEMENT_TAB = "advancements.impactsinventory.tab";
    public static final String CREATIVE_TAB = CreativeTabs.titleKey(InventoryMod.MOD_ID);
    public static final String FIRST_JOIN = "message.impactsinventory.first_join";
    public static final String SLOTS_LOCKED = "message.impactsinventory.slots_locked";
    public static final String MOVED_TO_POCKETS = "message.impactsinventory.moved_to_pockets";
    public static final String MOVED_TO_PACK = "message.impactsinventory.moved_to_pack";
    public static final String MOVED_TO_CHEST = "message.impactsinventory.moved_to_chest";
    public static final String MOVED_TO_GROUND = "message.impactsinventory.moved_to_ground";

    public static final String JEI_PACKS_INFO = "jei.impactsinventory.info.packs";
    public static final String JEI_ENDER_PACK_INFO = "jei.impactsinventory.info.ender_pack";
    public static final String JEI_NETHERITE_PACK_INFO = "jei.impactsinventory.info.netherite_pack";
    public static final String JEI_FRAME_PACK_INFO = "jei.impactsinventory.info.frame_pack";

    public static final String CART_TOOLTIP = "tooltip.impactsinventory.cart";
    public static final String HARNESS_TOOLTIP = "tooltip.impactsinventory.harness";

    public static final Map<String, String> ENGLISH = englishText();

    private InventoryTranslations() {
    }

    public static String packName(PackKind kind) {
        return "item." + InventoryMod.MOD_ID + "." + kind.itemPath();
    }

    private static Map<String, String> englishText() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put(POCKETS_FULL, "Pockets full");
        english.put(OPEN_PACK_KEY, "Open Back Pack");
        english.put(OPEN_CHEST_PACK_KEY, "Open Chest Pack");
        english.put(WORN_PACKS_TITLE, "Packs");
        english.put(TOO_BIG_FOR_CHEST, "Only a Satchel or a Backpack fits on your chest");
        english.put(SORT_PACK_BUTTON, "Sort the pack");
        english.put(CREATIVE_TAB, "Impact's Realistic Inventory");
        english.put("item." + InventoryMod.MOD_ID + ".wooden_wheelbarrow", "Wooden Wheelbarrow");
        english.put("item." + InventoryMod.MOD_ID + ".metal_wheelbarrow", "Metal Wheelbarrow");
        english.put("item." + InventoryMod.MOD_ID + ".wagon", "Wagon");
        english.put("item." + InventoryMod.MOD_ID + ".harness", "Harness");
        english.put("entity." + InventoryMod.MOD_ID + ".wooden_wheelbarrow", "Wooden Wheelbarrow");
        english.put("entity." + InventoryMod.MOD_ID + ".metal_wheelbarrow", "Metal Wheelbarrow");
        english.put("entity." + InventoryMod.MOD_ID + ".wagon", "Wagon");
        english.put(CART_TOOLTIP, "Sneak-use with an empty hand to take hold of it");
        english.put(HARNESS_TOOLTIP, "Put it on a tamed horse to pull a Wagon");
        english.put(SATCHEL, "Satchel");
        english.put(BACKPACK, "Backpack");
        english.put(FRAME_PACK, "Frame Pack");
        english.put(packName(PackKind.EXPLORERS_PACK), "Explorer's Pack");
        english.put(packName(PackKind.EXPEDITION_PACK), "Expedition Pack");
        english.put(packName(PackKind.NETHERITE_PACK), "Netherite Pack");
        english.put(packName(PackKind.ENDER_PACK), "Ender Pack");
        english.put(PLACED_PACK, "Placed Pack");
        english.put(SLOTS_USED_TOOLTIP, "%s/%s slots used");
        english.put(STACK_TOOLTIP, "%s x%s");
        english.put(MORE_STACKS_TOOLTIP, "and %s more...");
        english.put(PACK_SLOWNESS_TOOLTIP, "Walking %s%% slower while worn");
        english.put(WEIGHTLESS_PACK_TOOLTIP, "Weighs nothing");
        english.put(enchantmentKey(PackEnchantments.Kind.FLOATING_BAG), "Floating Bag");
        english.put(enchantmentKey(PackEnchantments.Kind.FLOATING_BAG) + ".desc",
                "The pack's contents weigh less. From III, a dropped pack floats on water for a while.");
        english.put(enchantmentKey(PackEnchantments.Kind.PULL_UPS), "Pull Ups");
        english.put(enchantmentKey(PackEnchantments.Kind.PULL_UPS) + ".desc",
                "The pack's contents weigh a little less, and falls are slower and softer (more so from III, unless sneaking).");
        english.put(enchantmentKey(PackEnchantments.Kind.FEATHERING), "Feathering");
        english.put(enchantmentKey(PackEnchantments.Kind.FEATHERING) + ".desc",
                "The pack itself weighs less. Feathering II with Floating Bag V or Pull Ups V makes it weigh nothing.");
        english.put(WEIGHT_READOUT, "Weight %s / %s");
        english.put(WEIGHT_LABEL, "Weight");
        english.put(HEAVY_LOAD, "Heavy Load %s");
        english.put(FIREPROOF_TOOLTIP, "Survives fire and lava");
        english.put(ENDER_PACK_TOOLTIP, "Opens your Ender Chest");
        english.put(PACK_HINT_TOOLTIP, "Right-click to wear, sneak-right-click a block to set down");
        english.put(CHEST_PACK_HINT_TOOLTIP, "Sneak-right-click the air to wear on your chest");
        english.put(JEI_PACKS_INFO, "Packs carry more than your nine pockets. Right-click to wear one on your back, or sneak-right-click the air "
                + "to wear one on your chest: one of each. B opens the pack on your back and N the one on your chest, as do the buttons beside your "
                + "main hand in the inventory. Once your hands and pockets are full, what you pick up goes into your packs, and an emptied hand "
                + "refills from them. Sneak-right-click a block to set a pack down, and sneak-right-click it with an empty hand to take it back. "
                + "Each pack upgrades into the next and keeps its contents and dye.");
        english.put(JEI_ENDER_PACK_INFO, "Opens your Ender Chest wherever you are, worn or set down. It holds nothing itself, so pickups never go into it.");
        english.put(JEI_NETHERITE_PACK_INFO, "Survives fire and lava like netherite gear: dropped in lava when you die, it can still be fished out.");
        english.put(JEI_FRAME_PACK_INFO, "Its frame slows your walking while worn. The Explorer's Pack, its upgrade, doesn't.");
        english.put(FIRST_JOIN, "Impact's Realistic Inventory: you now carry two hands and nine pockets. The other inventory slots are locked.");
        english.put(SLOTS_LOCKED, "Survival mode: you carry two hands and nine pockets again.");
        english.put(MOVED_TO_POCKETS, "Items from the locked slots went into your pockets.");
        english.put(MOVED_TO_PACK, "Items from the locked slots went into your pockets and your worn pack.");
        english.put(MOVED_TO_CHEST, "Items that didn't fit in your pockets or pack went into a chest at %s.");
        english.put(MOVED_TO_GROUND, "Items that didn't fit in your pockets or pack were dropped at your feet.");
        english.put(ADVANCEMENT_TAB, "Realistic Inventory");
        addAdvancement(english, InventoryAdvancements.HANDS_FULL, "Hands Full", "Switch between your two hotbar slots");
        addAdvancement(english, InventoryAdvancements.QUICK_DRAW, "Quick Draw", "Hit a mob within a second of switching slots");
        addAdvancement(english, InventoryAdvancements.SWORD_AND_BOARD, "Sword and Board", "Block an attack with a shield in your off hand while holding a sword");
        addAdvancement(english, InventoryAdvancements.JUGGLER, "Juggler", "Switch slots 10 times in 5 seconds");
        addAdvancement(english, InventoryAdvancements.SECOND_NATURE, "Second Nature", "Switch slots 1,000 times");
        addAdvancement(english, InventoryAdvancements.POCKET_SPACE, "Pocket Space", "Fill all 9 pockets");
        addAdvancement(english, InventoryAdvancements.NO_ROOM_AT_ALL, "No Room at All", "Walk over an item with every slot full");
        addAdvancement(english, InventoryAdvancements.PACKING_LIGHT, "Packing Light", "Wear a Satchel");
        addAdvancement(english, InventoryAdvancements.PACK_MULE, "Pack Mule", "Wear a Backpack");
        addAdvancement(english, InventoryAdvancements.HEAVY_LIFTING, "Heavy Lifting", "Wear a Frame Pack");
        addAdvancement(english, InventoryAdvancements.LIGHT_ON_YOUR_FEET, "Light on Your Feet", "Wear an Explorer's Pack");
        addAdvancement(english, InventoryAdvancements.INTO_THE_WILD, "Into the Wild", "Wear an Expedition Pack");
        addAdvancement(english, InventoryAdvancements.FIREPROOF_LUGGAGE, "Fireproof Luggage", "Wear a Netherite Pack");
        addAdvancement(english, InventoryAdvancements.POCKET_DIMENSION, "Pocket Dimension", "Wear an Ender Pack");
        addAdvancement(english, InventoryAdvancements.HOME_AWAY_FROM_HOME, "Home Away From Home", "Set a pack down as a block");
        addAdvancement(english, InventoryAdvancements.TRAVEL_LIGHT, "Travel Light", "Enter the Nether with empty pockets and no pack");
        return Collections.unmodifiableMap(english);
    }

    private static void addAdvancement(Map<String, String> english, ResourceLocation advancementId, String title, String description) {
        english.put(ImpactsAdvancementBuilder.titleKey(advancementId), title);
        english.put(ImpactsAdvancementBuilder.descriptionKey(advancementId), description);
    }
}
