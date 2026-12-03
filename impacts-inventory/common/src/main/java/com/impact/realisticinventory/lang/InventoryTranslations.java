package com.impact.realisticinventory.lang;

import com.impact.lib.advancement.ImpactsAdvancementBuilder;
import com.impact.lib.registry.CreativeTabs;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.advancement.InventoryAdvancements;
import com.impact.realisticinventory.encumbrance.EncumbranceState;
import com.impact.realisticinventory.pack.PackEnchantments;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.RetiredPack;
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
    public static final String ENCUMBRANCE_READOUT = "hud.impactsinventory.encumbrance";
    public static final String FOLDED_UNDER_PRESSURE_DEATH = "death.attack.impactsinventory.folded_under_pressure";

    /** The translation key of an encumbrance state's name. */
    public static String stateName(EncumbranceState state) {
        return "encumbrance." + InventoryMod.MOD_ID + "." + state.serializedName();
    }

    public static final String DYEABLE_TOOLTIP = "tooltip.impactsinventory.dyeable";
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
    public static final String JEI_WOOL_BAGS_INFO = "jei.impactsinventory.info.wool_bags";
    public static final String JEI_LARGE_BACKPACK_INFO = "jei.impactsinventory.info.large_backpack";

    public static final String CART_TOOLTIP = "tooltip.impactsinventory.cart";
    public static final String WAGON_DECK_TOOLTIP = "tooltip.impactsinventory.wagon_deck";
    public static final String DECK_FULL = "message.impactsinventory.deck_full";
    public static final String DECK_HANDS_FULL = "message.impactsinventory.deck_hands_full";
    public static final String HARNESS_TOOLTIP = "tooltip.impactsinventory.harness";
    public static final String CUTS_TOOLTIP = "tooltip.impactsinventory.cuts";
    public static final String UNCUT_TOOLTIP = "tooltip.impactsinventory.uncut";
    public static final String LOCK_TOOLTIP = "tooltip.impactsinventory.lock";
    public static final String CHEST_LOCKED = "message.impactsinventory.chest_locked";
    public static final String LOCK_UNCUT = "message.impactsinventory.lock_uncut";
    public static final String PUNCH_CUTTER_TITLE = "container.impactsinventory.iron_punch_cutter";
    public static final String CUT_KEY_BUTTON = "button.impactsinventory.cut_key";
    public static final String CUT_LOCK_BUTTON = "button.impactsinventory.cut_lock";
    public static final String WHEELWRIGHT_TITLE = "container.impactsinventory.wheelwrights_bench";
    public static final String JEI_WHEELWRIGHT = "jei.impactsinventory.wheelwright";
    public static final String JEI_WHEELWRIGHT_INFO = "jei.impactsinventory.info.wheelwrights_bench";
    public static final String CART_BODY_TOOLTIP = "tooltip.impactsinventory.cart_body";
    public static final String CART_NEEDS_WHEELS = "message.impactsinventory.cart_needs_wheels";
    public static final String TOO_HEAVY_TO_SLEEP = "message.impactsinventory.too_heavy_to_sleep";
    public static final String NOT_ENOUGH_LEVELS = "message.impactsinventory.not_enough_levels";
    public static final String CUT_COST_TOOLTIP = "tooltip.impactsinventory.cut_cost";
    public static final String LINED_STORAGE_TOOLTIP = "tooltip.impactsinventory.lined_storage";
    public static final String KEYED_CHEST_TOOLTIP = "tooltip.impactsinventory.keyed_chest";

    public static final Map<String, String> ENGLISH = englishText();

    private InventoryTranslations() {
    }

    public static String packName(PackKind kind) {
        return "item." + InventoryMod.MOD_ID + "." + kind.itemPath();
    }

    public static String retiredName(RetiredPack retired) {
        return "item." + InventoryMod.MOD_ID + "." + retired.itemPath();
    }

    private static Map<String, String> englishText() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put(POCKETS_FULL, "Pockets full");
        english.put(OPEN_PACK_KEY, "Open Back Pack");
        english.put(OPEN_CHEST_PACK_KEY, "Open Chest Pack");
        english.put(WORN_PACKS_TITLE, "Packs");
        english.put(TOO_BIG_FOR_CHEST, "Only a Sling Bag or a Backpack fits on your chest");
        english.put(SORT_PACK_BUTTON, "Sort the pack");
        english.put(CREATIVE_TAB, "Impact's Realistic Inventory");
        english.put("item." + InventoryMod.MOD_ID + ".wooden_wheelbarrow", "Wooden Wheelbarrow");
        english.put("item." + InventoryMod.MOD_ID + ".copper_wheelbarrow", "Copper Wheelbarrow");
        english.put("item." + InventoryMod.MOD_ID + ".metal_wheelbarrow", "Iron Wheelbarrow");
        english.put("item." + InventoryMod.MOD_ID + ".wagon", "Wooden Wagon");
        english.put("item." + InventoryMod.MOD_ID + ".harness", "Old Harness");
        english.put("entity." + InventoryMod.MOD_ID + ".wooden_wheelbarrow", "Wooden Wheelbarrow");
        english.put("entity." + InventoryMod.MOD_ID + ".copper_wheelbarrow", "Copper Wheelbarrow");
        english.put("entity." + InventoryMod.MOD_ID + ".metal_wheelbarrow", "Iron Wheelbarrow");
        english.put("entity." + InventoryMod.MOD_ID + ".wagon", "Wooden Wagon");
        english.put(CART_TOOLTIP, "Right-click to walk with it, sneak-right-click to open it, hit it a few times to break it");
        english.put(CART_BODY_TOOLTIP, "Place it, then right-click it with %s %s to finish it");
        english.put(CART_NEEDS_WHEELS, "Fit %s more %s to finish it");
        for (CartKind kind : CartKind.values()) {
            String cartName = english.get("item." + InventoryMod.MOD_ID + "." + kind.path);
            english.put("item." + InventoryMod.MOD_ID + "." + kind.bodyPath(), cartName + " Body");
        }
        english.put(WAGON_DECK_TOOLTIP, "Its deck holds 8 blocks: carry one to it with Carry On and right-click to set it down; attack it with empty hands to lift one off");
        english.put(DECK_FULL, "The wagon's deck is full");
        english.put(DECK_HANDS_FULL, "Empty both hands to lift a block off the deck");
        english.put(HARNESS_TOOLTIP, "No longer needed: Wagons hitch to any saddled mob");
        english.put("block." + InventoryMod.MOD_ID + ".keyed_chest", "Keyed Chest");
        english.put("block." + InventoryMod.MOD_ID + ".stone_keyed_chest", "Stone Keyed Chest");
        english.put("block." + InventoryMod.MOD_ID + ".iron_keyed_chest", "Iron Keyed Chest");
        english.put("block." + InventoryMod.MOD_ID + ".netherite_keyed_chest", "Netherite Keyed Chest");
        english.put("block." + InventoryMod.MOD_ID + ".obsidian_keyed_chest", "Obsidian Keyed Chest");
        english.put("block." + InventoryMod.MOD_ID + ".stone_chest", "Stone Chest");
        english.put("block." + InventoryMod.MOD_ID + ".iron_chest", "Iron Chest");
        english.put("block." + InventoryMod.MOD_ID + ".obsidian_chest", "Obsidian Chest");
        english.put("block." + InventoryMod.MOD_ID + ".netherite_chest", "Netherite Chest");
        english.put("block." + InventoryMod.MOD_ID + ".leather_lined_chest", "Leather-Lined Chest");
        english.put("block." + InventoryMod.MOD_ID + ".leather_lined_barrel", "Leather-Lined Barrel");
        english.put(LINED_STORAGE_TOOLTIP, "54 slots, for food and drink only");
        english.put(KEYED_CHEST_TOOLTIP, "Fit a cut Lock to it; then only its Key opens or breaks it");
        english.put(TOO_HEAVY_TO_SLEEP, "You can't sleep with this much weight on you");
        english.put(NOT_ENOUGH_LEVELS, "Cutting this takes %s levels");
        english.put(CUT_COST_TOOLTIP, "%s iron and %s levels");
        english.put("block." + InventoryMod.MOD_ID + ".iron_punch_cutter", "Iron Punch Cutter");
        english.put("item." + InventoryMod.MOD_ID + ".key", "Key");
        english.put("item." + InventoryMod.MOD_ID + ".lock", "Lock");
        english.put(CUTS_TOOLTIP, "Cut %s");
        english.put(UNCUT_TOOLTIP, "Not cut yet");
        english.put(LOCK_TOOLTIP, "Use on a Keyed Chest to lock it to the Key cut the same way");
        english.put(CHEST_LOCKED, "It's locked. You need its key in your hand.");
        english.put(LOCK_UNCUT, "Cut this lock at an Iron Punch Cutter first");
        english.put(PUNCH_CUTTER_TITLE, "Iron Punch Cutter");
        english.put(CUT_KEY_BUTTON, "Key");
        english.put(CUT_LOCK_BUTTON, "Lock");
        english.put("block." + InventoryMod.MOD_ID + ".wheelwrights_bench", "Wheelwright's Bench");
        english.put(WHEELWRIGHT_TITLE, "Wheelwright's Bench");
        english.put("item." + InventoryMod.MOD_ID + ".wooden_wheel", "Wooden Cart Wheel");
        english.put("item." + InventoryMod.MOD_ID + ".copper_rimmed_wheel", "Copper-Rimmed Cart Wheel");
        english.put("item." + InventoryMod.MOD_ID + ".iron_rimmed_wheel", "Iron-Rimmed Cart Wheel");
        english.put(JEI_WHEELWRIGHT, "Wheelwright's Bench");
        english.put(JEI_WHEELWRIGHT_INFO, "Cart wheels and the bodies of wheelbarrows and the Wagon are built here, on a 3x3 grid like a crafting table's. "
                + "Place a body, then right-click it with its wheels to finish it.");
        english.put(packName(PackKind.SLING_BAG), "Leather Sling Bag");
        english.put(packName(PackKind.LEATHER_BACKPACK), "Leather Backpack");
        english.put(packName(PackKind.WOOL_BACKPACK), "Wool Backpack");
        english.put(packName(PackKind.LEATHER_DUFFLE_BAG), "Leather Duffle Bag");
        english.put(packName(PackKind.WOOL_DUFFLE_BAG), "Wool Duffle Bag");
        english.put(packName(PackKind.LARGE_BACKPACK), "Large Backpack");
        english.put(packName(PackKind.ENDERPACK), "Enderpack");
        english.put(retiredName(RetiredPack.SATCHEL), "Old Satchel");
        english.put(retiredName(RetiredPack.BACKPACK), "Old Backpack");
        english.put(retiredName(RetiredPack.FRAME_PACK), "Old Frame Pack");
        english.put(retiredName(RetiredPack.EXPLORERS_PACK), "Old Explorer's Pack");
        english.put(retiredName(RetiredPack.EXPEDITION_PACK), "Old Expedition Pack");
        english.put(retiredName(RetiredPack.NETHERITE_PACK), "Old Netherite Pack");
        english.put(retiredName(RetiredPack.ENDER_PACK), "Old Ender Pack");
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
        english.put(ENCUMBRANCE_READOUT, "%s %s / %s");
        english.put(stateName(EncumbranceState.NONE), "Not encumbered");
        english.put(stateName(EncumbranceState.ENCUMBERED), "Encumbered");
        english.put(stateName(EncumbranceState.OVER_ENCUMBERED), "Over-encumbered");
        english.put(stateName(EncumbranceState.DEATHLY_ENCUMBERED), "Deathly-encumbered");
        english.put(FOLDED_UNDER_PRESSURE_DEATH, "%1$s folded under pressure");
        english.put(DYEABLE_TOOLTIP, "Takes dye");
        english.put(ENDER_PACK_TOOLTIP, "Opens your Ender Chest");
        english.put(PACK_HINT_TOOLTIP, "Right-click to wear, sneak-right-click a block to set down");
        english.put(CHEST_PACK_HINT_TOOLTIP, "Sneak-right-click the air to wear on your chest");
        english.put(JEI_PACKS_INFO, "Bags carry more than your four pockets. Right-click to wear one on your back, or sneak-right-click the air "
                + "to wear a sling bag or backpack on your chest: one of each. B opens the bag on your back and N the one on your chest. "
                + "Once your hands and pockets are full, what you pick up goes into your bags, and an emptied hand refills from them. "
                + "Sneak-right-click a block to set a bag down, and sneak-right-click it with an empty hand to take it back. "
                + "Each bag upgrades into the next and keeps its contents.");
        english.put(JEI_ENDER_PACK_INFO, "Opens your Ender Chest wherever you are, worn or set down. It holds nothing itself, so pickups never go into it.");
        english.put(JEI_WOOL_BAGS_INFO, "Wool bags take any dye and weigh less than leather ones, but hold 2 less.");
        english.put(JEI_LARGE_BACKPACK_INFO, "The roomiest bag. It slows your walking a little while worn.");
        english.put(FIRST_JOIN, "Impact's Realistic Inventory: you now carry two hands and four pockets. The other inventory slots are locked.");
        english.put(SLOTS_LOCKED, "Survival mode: you carry two hands and four pockets again.");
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
        addAdvancement(english, InventoryAdvancements.POCKET_SPACE, "Pocket Space", "Fill all 4 pockets");
        addAdvancement(english, InventoryAdvancements.NO_ROOM_AT_ALL, "No Room at All", "Walk over an item with every slot full");
        addAdvancement(english, InventoryAdvancements.PACKING_LIGHT, "Packing Light", "Wear a Leather Sling Bag");
        addAdvancement(english, InventoryAdvancements.PACK_MULE, "Pack Mule", "Wear a backpack");
        addAdvancement(english, InventoryAdvancements.HEAVY_LIFTING, "Heavy Lifting", "Wear a duffle bag");
        addAdvancement(english, InventoryAdvancements.INTO_THE_WILD, "Into the Wild", "Wear a Large Backpack");
        addAdvancement(english, InventoryAdvancements.POCKET_DIMENSION, "Pocket Dimension", "Wear an Enderpack");
        addAdvancement(english, InventoryAdvancements.HOME_AWAY_FROM_HOME, "Home Away From Home", "Set a pack down as a block");
        addAdvancement(english, InventoryAdvancements.TRAVEL_LIGHT, "Travel Light", "Enter the Nether with empty pockets and no pack");
        addAdvancement(english, InventoryAdvancements.AND_SO_IT_BEGINS, "And so it begins", "Become encumbered for the first time");
        addAdvancement(english, InventoryAdvancements.COMIN_ROUND_THE_MOUNTAIN, "She be comin' round ye mountain", "Walk 100 blocks encumbered");
        addAdvancement(english, InventoryAdvancements.IT_IS_NECESSARY, "It's not possible. No. It's necessary.", "Walk 1000 blocks over-encumbered");
        addAdvancement(english, InventoryAdvancements.ITS_TOO_MUCH, "Wait, no. It's too much. It's too much! No!",
                "You're carrying too much! Put something down! ANYTHING!");
        addAdvancement(english, InventoryAdvancements.NEWTONS_THIRD_LAW, "Newton's third law. You've got to leave something behind.",
                "Drop valuable items while deathly-encumbered");
        addAdvancement(english, InventoryAdvancements.WE_BROUGHT_OURSELVES, "No, they didn’t bring us here at all. We brought ourselves.",
                "Become deathly-encumbered while at bedrock level");
        addAdvancement(english, InventoryAdvancements.CAPTAIN_GOES_DOWN, "A captain goes down with his stuff!",
                "Sink while swimming due to being over-encumbered");
        addAdvancement(english, InventoryAdvancements.PLEASE_SPEED, "Please Speed I need this",
                "Become over-encumbered with valuable items in your inventory or backpacks at cave level");
        addAdvancement(english, InventoryAdvancements.GRAVITY_KNOWS_YOUR_NAME, "Gravity knows your name", "Survive a fall on half a heart while encumbered");
        addAdvancement(english, InventoryAdvancements.YOULL_BREAK_IT, "You'll break it you know", "Try to sleep while encumbered");
        return Collections.unmodifiableMap(english);
    }

    private static void addAdvancement(Map<String, String> english, ResourceLocation advancementId, String title, String description) {
        english.put(ImpactsAdvancementBuilder.titleKey(advancementId), title);
        english.put(ImpactsAdvancementBuilder.descriptionKey(advancementId), description);
    }
}
