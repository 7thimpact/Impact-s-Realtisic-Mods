package com.impact.realisticinventory.config;

import com.impact.lib.config.ConfigFile;
import com.impact.lib.config.ConfigSpecBuilder;
import com.impact.lib.config.ConfigType;
import com.impact.lib.config.ConfigValue;
import com.impact.lib.config.ImpactsConfig;
import com.impact.realisticinventory.InventoryMod;

import java.util.List;

/** Inventory's SERVER file: {@code <world>/serverconfig/impactslib/impactsinventory-server.toml}. Every gameplay number. */
public final class InventoryServerConfig {
    private static volatile InventoryServerConfig registered;

    /** creativeVanilla: creative mode keeps vanilla's hotbar and inventory. */
    public final ConfigValue<Boolean> isCreativeVanilla;
    public final HotbarSettings hotbar;
    public final PickupSettings pickup;
    public final PackSettings packs;
    public final EncumbranceSettings encumbrance;
    public final CartSettings carts;
    public final LockSettings locks;
    public final PackEnchantmentSettings packEnchantments;
    public final FirstJoinSettings firstJoin;
    public final ConfigFile file;

    private InventoryServerConfig(ConfigSpecBuilder builder) {
        isCreativeVanilla = builder.defineBoolean("creativeVanilla", true,
                "Creative mode keeps vanilla's 9-slot hotbar and full inventory.",
                "Switching back to survival moves items out of locked slots, as on first join.");
        builder.pushSection("hotbar", "The two-slot hotbar.");
        hotbar = new HotbarSettings(builder);
        builder.popSection();
        builder.pushSection("pickup", "Picking items up.");
        pickup = new PickupSettings(builder);
        builder.popSection();
        builder.pushSection("packs", "Satchels, backpacks and frame packs.");
        packs = new PackSettings(builder);
        builder.popSection();
        builder.pushSection("encumbrance", "Carrying weight, like Project Zomboid: everything carried and in worn packs weighs something (Lib works the weights out from",
                "recipes; set single items in impactslib-server.toml's weights.overrides). Past the capacity, Heavy Load levels 1 to 4 slow you down.");
        encumbrance = new EncumbranceSettings(builder);
        builder.popSection();
        builder.pushSection("packEnchantments", "The pack enchantments: Floating Bag, Pull Ups and Feathering.");
        packEnchantments = new PackEnchantmentSettings(builder);
        builder.popSection();
        builder.pushSection("carts", "Wheelbarrows and wagons.");
        carts = new CartSettings(builder);
        builder.popSection();
        builder.pushSection("locks", "Keyed Chests and the Iron Punch Cutter.");
        locks = new LockSettings(builder);
        builder.popSection();
        builder.pushSection("firstJoin", "Joining a world with items in now-locked slots.");
        firstJoin = new FirstJoinSettings(builder);
        builder.popSection();
        file = builder.register();
    }

    public static InventoryServerConfig register() {
        registered = new InventoryServerConfig(ImpactsConfig.builder(InventoryMod.MOD_ID, ConfigType.SERVER));
        return registered;
    }

    public static InventoryServerConfig get() {
        if (registered == null) {
            throw new IllegalStateException("Inventory's server config is read before it was registered.");
        }
        return registered;
    }

    public static final class HotbarSettings {
        private static final int MAXIMUM_SWAP_COOLDOWN_TICKS = 200;
        private static final int MAXIMUM_POCKET_SWAP_TICKS = 19;

        public final ConfigValue<Integer> swapCooldownTicks;
        public final ConfigValue<Boolean> isAutoRefillOn;
        public final ConfigValue<Integer> pocketSwapTicks;

        private HotbarSettings(ConfigSpecBuilder builder) {
            swapCooldownTicks = builder.defineInteger("swapCooldownTicks", 0, 0, MAXIMUM_SWAP_COOLDOWN_TICKS,
                    "Ticks after swapping hands before the new main-hand item can attack or be used.");
            isAutoRefillOn = builder.defineBoolean("autoRefill", true,
                    "When a hand's stack runs out (the last block placed, food eaten, a tool broken), the same item from the pockets, then a worn pack, takes its place.");
            pocketSwapTicks = builder.defineInteger("pocketSwapTicks", 8, 0, MAXIMUM_POCKET_SWAP_TICKS,
                    "Ticks a number-key swap takes: keys 1 to 4 swap the main hand with that pocket after the hand dips out of sight and back.");
        }
    }

    public static final class PickupSettings {
        private static final int DEFAULT_FULL_MESSAGE_INTERVAL_TICKS = 60;
        private static final int MINIMUM_FULL_MESSAGE_INTERVAL_TICKS = 1;
        private static final int MAXIMUM_FULL_MESSAGE_INTERVAL_TICKS = 6000;

        public final ConfigValue<Boolean> isIntoPack;
        public final ConfigValue<Boolean> isFullMessageShown;
        public final ConfigValue<Integer> fullMessageIntervalTicks;
        public final ConfigValue<List<String>> order;

        private PickupSettings(ConfigSpecBuilder builder) {
            isIntoPack = builder.defineBoolean("intoPack", true,
                    "Items that don't fit in the hands or pockets go into the worn pack.");
            isFullMessageShown = builder.defineBoolean("fullMessage", true,
                    "Show \"Pockets full\" in the action bar when an item can't be picked up.");
            fullMessageIntervalTicks = builder.defineInteger("fullMessageIntervalTicks", DEFAULT_FULL_MESSAGE_INTERVAL_TICKS,
                    MINIMUM_FULL_MESSAGE_INTERVAL_TICKS, MAXIMUM_FULL_MESSAGE_INTERVAL_TICKS,
                    "Ticks between two \"Pockets full\" messages.");
            order = builder.defineStringList("order", List.of("hands", "pockets", "pack"),
                    "Where picked-up items go, in order. Allowed: hands, pockets, pack.");
        }
    }

    public static final class PackSettings {
        private static final int DEFAULT_SLING_BAG_SLOTS = 3;
        private static final int DEFAULT_BACKPACK_SLOTS = 9;
        private static final int DEFAULT_DUFFLE_BAG_SLOTS = 18;
        private static final int DEFAULT_LARGE_BACKPACK_SLOTS = 27;
        private static final int DEFAULT_WOOL_SLOTS_LESS = 2;
        private static final int MINIMUM_PACK_SLOTS = 1;
        private static final int MAXIMUM_PACK_SLOTS = 54;

        public final ConfigValue<Boolean> isShulkerAllowed;
        public final ConfigValue<List<String>> weights;
        public final ConfigValue<List<String>> slowness;
        public final ConfigValue<Integer> slingBagSlots;
        public final ConfigValue<Integer> backpackSlots;
        public final ConfigValue<Integer> duffleBagSlots;
        public final ConfigValue<Integer> largeBackpackSlots;
        public final ConfigValue<Integer> woolSlotsLess;
        public final ConfigValue<List<String>> nestingBlacklist;

        private PackSettings(ConfigSpecBuilder builder) {
            isShulkerAllowed = builder.defineBoolean("allowShulkers", false, "Shulker boxes may go inside a bag.");
            weights = builder.defineStringList("weights",
                    List.of("sling_bag=0.5", "leather_backpack=1.5", "wool_backpack=1", "leather_duffle_bag=2.5", "wool_duffle_bag=1.75",
                            "large_backpack=4", "enderpack=0"),
                    "What each bag weighs empty, as kind=weight. Roomier bags weigh more, wool ones less than leather, and the Enderpack holds nothing itself.");
            slowness = builder.defineStringList("slowness", List.of("large_backpack=0.05"),
                    "How much slower each worn bag makes walking on its own, as kind=share (0.1 = 10%). Kinds not listed don't slow you. Feathering lightens it.");
            slingBagSlots = builder.defineInteger("slingBagSlots", DEFAULT_SLING_BAG_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS, "Slots in a Leather Sling Bag.");
            backpackSlots = builder.defineInteger("backpackSlots", DEFAULT_BACKPACK_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS, "Slots in a Leather Backpack.");
            duffleBagSlots = builder.defineInteger("duffleBagSlots", DEFAULT_DUFFLE_BAG_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS,
                    "Slots in a Leather Duffle Bag.");
            largeBackpackSlots = builder.defineInteger("largeBackpackSlots", DEFAULT_LARGE_BACKPACK_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS,
                    "Slots in a Large Backpack.");
            woolSlotsLess = builder.defineInteger("woolSlotsLess", DEFAULT_WOOL_SLOTS_LESS, 0, MAXIMUM_PACK_SLOTS - 1,
                    "How many fewer slots a wool bag has than its leather counterpart.");
            nestingBlacklist = builder.defineStringList("nestingBlacklist", List.of("#impactsinventory:packs"),
                    "Items that can't go inside a bag, as item IDs or #tags. Shulker boxes follow allowShulkers.");
        }
    }

    public static final class EncumbranceSettings {
        public final ConfigValue<Boolean> isEnabled;
        public final ConfigValue<Double> capacity;
        public final ConfigValue<Double> strengthBonus;
        public final ConfigValue<Boolean> isArmorCounted;
        public final ConfigValue<Boolean> isOtherWornCounted;
        public final ConfigValue<Double> packContentsReduction;
        public final ConfigValue<Double> elytraGravityPerExcessWeight;
        public final ConfigValue<List<String>> sealedContainerWeights;
        public final StateSettings encumbered;
        public final StateSettings overEncumbered;
        public final StateSettings deathlyEncumbered;
        public final DeathlyLoadSettings deathlyLoad;

        private EncumbranceSettings(ConfigSpecBuilder builder) {
            isEnabled = builder.defineBoolean("enabled", true, "Carried weight can slow you down. Creative and spectator players are never encumbered.");
            capacity = builder.defineDouble("capacity", 25.0, 0.1, 100000.0, "Your weight limit: what you carry without being encumbered.");
            strengthBonus = builder.defineDouble("strengthBonus", 5.0, 0.0, 100000.0, "Capacity each level of Strength adds.");
            isArmorCounted = builder.defineBoolean("armorCounts", false, "Worn armor counts toward the carried weight.");
            isOtherWornCounted = builder.defineBoolean("otherWornCounts", true,
                    "What's worn in other mods' Curios slots (a Tool Belt's belt and its tools, rings, charms) counts toward the carried weight.");
            packContentsReduction = builder.defineDouble("packContentsReduction", 0.05, 0.0, 1.0,
                    "A pack carries its contents better: they weigh this much less (0.05 = 5%). Enchantments lighten them further.");
            elytraGravityPerExcessWeight = builder.defineDouble("elytraGravityPerExcessWeight", 0.002, 0.0, 1.0,
                    "Gliding with an elytra past your weight limit, you sink this much faster each tick (blocks per tick) for each unit of weight past it.");
            sealedContainerWeights = builder.defineStringList("sealedContainerWeights",
                    List.of("sophisticatedbackpacks:backpack=4", "sophisticatedbackpacks:copper_backpack=6", "sophisticatedbackpacks:iron_backpack=8",
                            "sophisticatedbackpacks:gold_backpack=10", "sophisticatedbackpacks:diamond_backpack=14",
                            "sophisticatedbackpacks:netherite_backpack=18"),
                    "Other mods' containers that keep their contents outside the item, where they can't be weighed, as item_id=weight.",
                    "Each weighs this much on top of its own weight, full or empty. Containers that save their contents on the item",
                    "(bundles, shulker boxes, Traveler's Backpack, Tool Belt) are weighed with what's inside and need no entry.");
            encumbered = StateSettings.define(builder, "encumbered", "Encumbered: past your weight limit.",
                    new StateDefaults(1.0, 0.15, 1.0, 1.1, 1.2, true, true));
            overEncumbered = StateSettings.define(builder, "overEncumbered", "Over-encumbered: no swimming, low jumps.",
                    new StateDefaults(1.5, 0.35, 0.7, 1.5, 1.6, false, false));
            deathlyEncumbered = StateSettings.define(builder, "deathlyEncumbered", "Deathly-encumbered: barely moving, and it hurts.",
                    new StateDefaults(2.0, 0.6, 0.2, 2.0, 2.4, false, false));
            builder.pushSection("deathlyLoad", "What a deathly load does to your health.");
            deathlyLoad = new DeathlyLoadSettings(builder);
            builder.popSection();
        }

        /** One state's default numbers. */
        private record StateDefaults(double at, double slowness, double jumpHeightBlocks, double fallDamageMultiplier,
                                     double exhaustionMultiplier, boolean canSprint, boolean canSwim) {
        }

        public static final class StateSettings {
            public final ConfigValue<Double> at;
            public final ConfigValue<Double> slowness;
            public final ConfigValue<Double> jumpHeightBlocks;
            public final ConfigValue<Double> fallDamageMultiplier;
            public final ConfigValue<Double> exhaustionMultiplier;
            public final ConfigValue<Boolean> canSprint;
            public final ConfigValue<Boolean> canSwim;

            private StateSettings(ConfigSpecBuilder builder, StateDefaults defaults) {
                at = builder.defineDouble("at", defaults.at(), 0.0, 1000.0, "Starts when the carried weight passes this many times your weight limit.");
                slowness = builder.defineDouble("slowness", defaults.slowness(), 0.0, 1.0,
                        "How much slower walking, sprinting, swimming and climbing are (0.15 = 15%).");
                jumpHeightBlocks = builder.defineDouble("jumpHeightBlocks", defaults.jumpHeightBlocks(), 0.0, 1.25,
                        "How high you can jump, in blocks (a normal jump is about 1.25).");
                fallDamageMultiplier = builder.defineDouble("fallDamageMultiplier", defaults.fallDamageMultiplier(), 0.0, 100.0,
                        "Fall damage is multiplied by this.");
                exhaustionMultiplier = builder.defineDouble("exhaustionMultiplier", defaults.exhaustionMultiplier(), 0.0, 100.0,
                        "Hunger (and stamina or thirst, from mods that use exhaustion) drains this many times as fast.");
                canSprint = builder.defineBoolean("canSprint", defaults.canSprint(), "Whether you can still sprint.");
                canSwim = builder.defineBoolean("canSwim", defaults.canSwim(), "Whether you can still swim. Without it, you sink.");
            }

            private static StateSettings define(ConfigSpecBuilder builder, String section, String comment, StateDefaults defaults) {
                builder.pushSection(section, comment);
                StateSettings settings = new StateSettings(builder, defaults);
                builder.popSection();
                return settings;
            }
        }

        public static final class DeathlyLoadSettings {
            public final ConfigValue<Double> damagePerSecond;
            public final ConfigValue<Double> healthLeft;
            public final ConfigValue<Integer> foldSeconds;

            private DeathlyLoadSettings(ConfigSpecBuilder builder) {
                damagePerSecond = builder.defineDouble("damagePerSecond", 1.0, 0.0, 100.0,
                        "Health lost every second while deathly-encumbered (2 health is one heart). Like poison, it never kills on its own.");
                healthLeft = builder.defineDouble("healthLeft", 1.0, 0.5, 100.0, "The damage stops at this much health (1 = half a heart).");
                foldSeconds = builder.defineInteger("foldSeconds", 40, 1, 36000,
                        "After this many seconds deathly-encumbered, a player down to that last health folds under pressure and dies.");
            }
        }
    }

    public static final class PackEnchantmentSettings {
        public final ConfigValue<Double> floatingBagPerLevel;
        public final ConfigValue<Double> pullUpsPerLevel;
        public final ConfigValue<Double> featheringPerLevel;
        public final ConfigValue<Integer> floatingBagFloatsFrom;
        public final ConfigValue<Integer> floatSeconds;
        public final ConfigValue<Double> pullUpsLowFallSlowing;
        public final ConfigValue<Double> pullUpsLowFallDamageCut;
        public final ConfigValue<Double> pullUpsHighFallSlowing;
        public final ConfigValue<Double> pullUpsHighFallDamageCut;

        private PackEnchantmentSettings(ConfigSpecBuilder builder) {
            floatingBagPerLevel = builder.defineDouble("floatingBagPerLevel", 0.15, 0.0, 1.0, "Floating Bag: how much lighter the pack's contents are per level.");
            pullUpsPerLevel = builder.defineDouble("pullUpsPerLevel", 0.10, 0.0, 1.0, "Pull Ups: how much lighter the pack's contents are per level.");
            featheringPerLevel = builder.defineDouble("featheringPerLevel", 0.5, 0.0, 1.0,
                    "Feathering: how much lighter the pack itself is (and its own slowness) per level. Feathering II with Floating Bag V or Pull Ups V makes the pack weigh nothing at all.");
            floatingBagFloatsFrom = builder.defineInteger("floatingBagFloatsFrom", 3, 1, 5, "From this Floating Bag level, a dropped pack floats on water.");
            floatSeconds = builder.defineInteger("floatSeconds", 20, 0, 3600, "Seconds a dropped Floating Bag pack floats before it sinks (packs without it sink at once).");
            pullUpsLowFallSlowing = builder.defineDouble("pullUpsLowFallSlowing", 0.10, 0.0, 0.95, "Pull Ups I and II: how much slower you fall.");
            pullUpsLowFallDamageCut = builder.defineDouble("pullUpsLowFallDamageCut", 0.15, 0.0, 1.0, "Pull Ups I and II: how much less fall damage you take.");
            pullUpsHighFallSlowing = builder.defineDouble("pullUpsHighFallSlowing", 0.30, 0.0, 0.95, "Pull Ups III to V: how much slower you fall, unless sneaking.");
            pullUpsHighFallDamageCut = builder.defineDouble("pullUpsHighFallDamageCut", 0.40, 0.0, 1.0, "Pull Ups III to V: how much less fall damage you take.");
        }
    }

    public static final class FirstJoinSettings {
        public final ConfigValue<OverflowTarget> overflow;

        private FirstJoinSettings(ConfigSpecBuilder builder) {
            overflow = builder.defineEnum("overflow", OverflowTarget.CHEST,
                    "Where items go that fit neither the pockets nor a worn pack: a chest placed at the player's feet, or dropped.");
        }
    }

    /** Where overflow items go on first join and when leaving creative mode. */
    public enum OverflowTarget { CHEST, DROP }

    public static final class CartSettings {
        private static final int MAXIMUM_ROWS = 6;
        private static final double MAXIMUM_STRENGTH = 100000.0;

        public final ConfigValue<Integer> woodenWheelbarrowRows;
        public final ConfigValue<Integer> copperWheelbarrowRows;
        public final ConfigValue<Integer> metalWheelbarrowRows;
        public final ConfigValue<Integer> wagonRows;
        public final ConfigValue<Double> woodenWheelbarrowStrength;
        public final ConfigValue<Double> copperWheelbarrowStrength;
        public final ConfigValue<Double> metalWheelbarrowStrength;
        public final ConfigValue<Double> wagonStrength;
        public final ConfigValue<Double> slownessPerWeight;
        public final ConfigValue<Double> maximumSlowness;
        public final ConfigValue<Integer> playerPullSlowness;
        public final ConfigValue<Integer> hitsToBreak;
        public final ConfigValue<Double> letGoDistance;
        public final ConfigValue<Boolean> isDeckOn;

        private CartSettings(ConfigSpecBuilder builder) {
            woodenWheelbarrowRows = builder.defineInteger("woodenWheelbarrowRows", 1, 1, MAXIMUM_ROWS, "Rows of 9 slots in a Wooden Wheelbarrow.");
            copperWheelbarrowRows = builder.defineInteger("copperWheelbarrowRows", 2, 1, MAXIMUM_ROWS, "Rows of 9 slots in a Copper Wheelbarrow.");
            metalWheelbarrowRows = builder.defineInteger("metalWheelbarrowRows", 3, 1, MAXIMUM_ROWS, "Rows of 9 slots in an Iron Wheelbarrow.");
            wagonRows = builder.defineInteger("wagonRows", 6, 1, MAXIMUM_ROWS, "Rows of 9 slots in a Wagon.");
            woodenWheelbarrowStrength = builder.defineDouble("woodenWheelbarrowStrength", 10.0, 0.1, MAXIMUM_STRENGTH,
                    "Weight in a Wooden Wheelbarrow that slows its pusher by one slownessPerWeight step. Higher tiers move easier.");
            copperWheelbarrowStrength = builder.defineDouble("copperWheelbarrowStrength", 15.0, 0.1, MAXIMUM_STRENGTH,
                    "Weight in a Copper Wheelbarrow that slows its pusher by one slownessPerWeight step.");
            metalWheelbarrowStrength = builder.defineDouble("metalWheelbarrowStrength", 20.0, 0.1, MAXIMUM_STRENGTH,
                    "Weight in an Iron Wheelbarrow that slows its pusher by one slownessPerWeight step.");
            wagonStrength = builder.defineDouble("wagonStrength", 30.0, 0.1, MAXIMUM_STRENGTH,
                    "Weight in a Wagon that slows the mob pulling it by one slownessPerWeight step.");
            slownessPerWeight = builder.defineDouble("slownessPerWeight", 0.1, 0.0, 1.0,
                    "How much slower a cart's mover gets per strength's worth of weight inside (0.1 = 10%).");
            maximumSlowness = builder.defineDouble("maximumSlowness", 0.7, 0.0, 1.0, "The most a full cart slows whoever moves it.");
            playerPullSlowness = builder.defineInteger("playerPullSlowness", 2, 0, 10,
                    "Levels of Slowness (15% each) a player pulling a Wagon by hand gets on top of its weight; a saddled mob doesn't.");
            hitsToBreak = builder.defineInteger("hitsToBreak", 3, 1, 100, "Sneak-attacks it takes to break a cart back into its item.");
            letGoDistance = builder.defineDouble("letGoDistance", 8.0, 2.0, 64.0, "A cart further than this from whoever pulls it is let go.");
            isDeckOn = builder.defineBoolean("deckEnabled", true,
                    "Whether blocks can be put on a Wagon's 4x2 deck. Blocks already on a deck stay and still weigh their share.");
        }
    }

    public static final class LockSettings {
        private static final int MAXIMUM_IRON_COST = 64;
        private static final int MAXIMUM_LEVEL_COST = 100;

        public final ConfigValue<Integer> keyIronCost;
        public final ConfigValue<Integer> lockIronCost;
        public final ConfigValue<Integer> keyLevelCost;
        public final ConfigValue<Integer> lockLevelCost;
        public final ConfigValue<Double> breakTimeMultiplier;

        private LockSettings(ConfigSpecBuilder builder) {
            keyIronCost = builder.defineInteger("keyIronCost", 1, 1, MAXIMUM_IRON_COST, "Iron ingots the Iron Punch Cutter uses for a Key.");
            lockIronCost = builder.defineInteger("lockIronCost", 4, 1, MAXIMUM_IRON_COST, "Iron ingots the Iron Punch Cutter uses for a Lock (a 2x2 plate).");
            keyLevelCost = builder.defineInteger("keyLevelCost", 2, 0, MAXIMUM_LEVEL_COST,
                    "Experience levels the Iron Punch Cutter takes for a Key, like an enchanting table (creative players pay nothing).");
            lockLevelCost = builder.defineInteger("lockLevelCost", 8, 0, MAXIMUM_LEVEL_COST, "Experience levels the Iron Punch Cutter takes for a Lock.");
            breakTimeMultiplier = builder.defineDouble("breakTimeMultiplier", 2.5, 1.0, 100.0,
                    "A Keyed Chest takes this many times as long to break as a plain chest of its material (with its key, when locked).");
        }
    }
}
