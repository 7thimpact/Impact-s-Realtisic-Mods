package com.impact.realisticinventory.config;

import com.impact.lib.config.ConfigFile;
import com.impact.lib.config.ConfigSpecBuilder;
import com.impact.lib.config.ConfigType;
import com.impact.lib.config.ConfigValue;
import com.impact.lib.config.ImpactsConfig;
import com.impact.realisticinventory.InventoryMod;

import java.util.ArrayList;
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

        public final ConfigValue<Integer> swapCooldownTicks;
        public final ConfigValue<Boolean> isAutoRefillOn;

        private HotbarSettings(ConfigSpecBuilder builder) {
            swapCooldownTicks = builder.defineInteger("swapCooldownTicks", 0, 0, MAXIMUM_SWAP_COOLDOWN_TICKS,
                    "Ticks after swapping hands before the new main-hand item can attack or be used.");
            isAutoRefillOn = builder.defineBoolean("autoRefill", true,
                    "When a hand's stack runs out (the last block placed, food eaten, a tool broken), the same item from the pockets, then a worn pack, takes its place.");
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
        private static final int DEFAULT_SATCHEL_SLOTS = 3;
        private static final int DEFAULT_BACKPACK_SLOTS = 9;
        private static final int DEFAULT_FRAME_PACK_SLOTS = 18;
        private static final int DEFAULT_EXPLORERS_PACK_SLOTS = 18;
        private static final int DEFAULT_EXPEDITION_PACK_SLOTS = 27;
        private static final int DEFAULT_NETHERITE_PACK_SLOTS = 36;
        private static final int MINIMUM_PACK_SLOTS = 1;
        private static final int MAXIMUM_PACK_SLOTS = 54;

        public final ConfigValue<Boolean> isShulkerAllowed;
        public final ConfigValue<List<String>> weights;
        public final ConfigValue<List<String>> slowness;
        public final ConfigValue<Integer> satchelSlots;
        public final ConfigValue<Integer> backpackSlots;
        public final ConfigValue<Integer> framePackSlots;
        public final ConfigValue<Integer> explorersPackSlots;
        public final ConfigValue<Integer> expeditionPackSlots;
        public final ConfigValue<Integer> netheritePackSlots;
        public final ConfigValue<List<String>> nestingBlacklist;

        private PackSettings(ConfigSpecBuilder builder) {
            isShulkerAllowed = builder.defineBoolean("allowShulkers", false, "Shulker boxes may go inside a pack.");
            weights = builder.defineStringList("weights",
                    List.of("satchel=0.5", "backpack=1.5", "frame_pack=0", "explorers_pack=3", "expedition_pack=4.5", "netherite_pack=6", "ender_pack=0"),
                    "What each pack weighs empty, as kind=weight. Roomier packs weigh more; the Frame Pack's frame carries its own weight, and the Ender Pack holds nothing itself.");
            slowness = builder.defineStringList("slowness", List.of("explorers_pack=0.05", "expedition_pack=0.08", "netherite_pack=0.1"),
                    "How much slower each worn pack makes walking on its own, as kind=share (0.1 = 10%). Kinds not listed don't slow you. Feathering lightens it.");
            satchelSlots = builder.defineInteger("satchelSlots", DEFAULT_SATCHEL_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS, "Slots in a Satchel.");
            backpackSlots = builder.defineInteger("backpackSlots", DEFAULT_BACKPACK_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS, "Slots in a Backpack.");
            framePackSlots = builder.defineInteger("framePackSlots", DEFAULT_FRAME_PACK_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS, "Slots in a Frame Pack.");
            explorersPackSlots = builder.defineInteger("explorersPackSlots", DEFAULT_EXPLORERS_PACK_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS,
                    "Slots in an Explorer's Pack.");
            expeditionPackSlots = builder.defineInteger("expeditionPackSlots", DEFAULT_EXPEDITION_PACK_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS,
                    "Slots in an Expedition Pack.");
            netheritePackSlots = builder.defineInteger("netheritePackSlots", DEFAULT_NETHERITE_PACK_SLOTS, MINIMUM_PACK_SLOTS, MAXIMUM_PACK_SLOTS,
                    "Slots in a Netherite Pack.");
            nestingBlacklist = builder.defineStringList("nestingBlacklist", List.of("#impactsinventory:packs"),
                    "Items that can't go inside a pack, as item IDs or #tags. Shulker boxes follow allowShulkers.");
        }
    }

    public static final class EncumbranceSettings {
        private static final double[] LEVEL_AT = {1.0, 1.25, 1.5, 2.0};
        private static final double[] SLOWNESS = {0.10, 0.25, 0.45, 0.70};
        private static final double[] JUMP_LOSS = {0.0, 0.15, 0.35, 1.0};
        private static final double[] FALL_DAMAGE_BONUS = {0.0, 0.0, 0.25, 0.5};
        private static final double[] EXTRA_EXHAUSTION = {0.01, 0.02, 0.04, 0.06};
        private static final boolean[] CAN_SPRINT = {true, false, false, false};
        private static final boolean[] CAN_SWIM_UP = {true, true, true, false};

        public final ConfigValue<Boolean> isEnabled;
        public final ConfigValue<Double> capacity;
        public final ConfigValue<Double> strengthBonus;
        public final ConfigValue<Boolean> isArmorCounted;
        public final ConfigValue<Double> packContentsReduction;
        public final List<LevelSettings> levels;

        private EncumbranceSettings(ConfigSpecBuilder builder) {
            isEnabled = builder.defineBoolean("enabled", true, "Carried weight can slow you down. Creative and spectator players are never encumbered.");
            capacity = builder.defineDouble("capacity", 25.0, 0.1, 100000.0, "Weight you carry without any Heavy Load.");
            strengthBonus = builder.defineDouble("strengthBonus", 5.0, 0.0, 100000.0, "Capacity each level of Strength adds.");
            isArmorCounted = builder.defineBoolean("armorCounts", false, "Worn armor counts toward the carried weight.");
            packContentsReduction = builder.defineDouble("packContentsReduction", 0.05, 0.0, 1.0,
                    "A pack carries its contents better: they weigh this much less (0.05 = 5%). Enchantments lighten them further.");
            List<LevelSettings> configured = new ArrayList<>();
            for (int level = 0; level < LEVEL_AT.length; level++) {
                builder.pushSection("level" + (level + 1), "Heavy Load level " + (level + 1) + ".");
                configured.add(new LevelSettings(builder, level));
                builder.popSection();
            }
            levels = List.copyOf(configured);
        }

        public static final class LevelSettings {
            public final ConfigValue<Double> at;
            public final ConfigValue<Double> slowness;
            public final ConfigValue<Double> jumpLoss;
            public final ConfigValue<Double> fallDamageBonus;
            public final ConfigValue<Double> extraExhaustionPerSecond;
            public final ConfigValue<Boolean> canSprint;
            public final ConfigValue<Boolean> canSwimUp;

            private LevelSettings(ConfigSpecBuilder builder, int level) {
                at = builder.defineDouble("at", LEVEL_AT[level], 0.0, 1000.0, "Starts when the carried weight passes this many times the capacity.");
                slowness = builder.defineDouble("slowness", SLOWNESS[level], 0.0, 1.0, "How much slower walking is (0.1 = 10%).");
                jumpLoss = builder.defineDouble("jumpLoss", JUMP_LOSS[level], 0.0, 1.0, "How much lower jumps are (1 = no jumping).");
                fallDamageBonus = builder.defineDouble("fallDamageBonus", FALL_DAMAGE_BONUS[level], 0.0, 100.0, "Extra fall damage (0.25 = 25% more).");
                extraExhaustionPerSecond = builder.defineDouble("extraExhaustionPerSecond", EXTRA_EXHAUSTION[level], 0.0, 4.0,
                        "Extra exhaustion every second, so hunger (and Vitality's thirst) drain faster.");
                canSprint = builder.defineBoolean("canSprint", CAN_SPRINT[level], "Whether you can still sprint.");
                canSwimUp = builder.defineBoolean("canSwimUp", CAN_SWIM_UP[level], "Whether you can still swim upward.");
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

        public final ConfigValue<Integer> woodenWheelbarrowRows;
        public final ConfigValue<Integer> metalWheelbarrowRows;
        public final ConfigValue<Integer> wagonRows;
        public final ConfigValue<Integer> playerPullSlowness;
        public final ConfigValue<Double> letGoDistance;

        private CartSettings(ConfigSpecBuilder builder) {
            woodenWheelbarrowRows = builder.defineInteger("woodenWheelbarrowRows", 1, 1, MAXIMUM_ROWS, "Rows of 9 slots in a Wooden Wheelbarrow.");
            metalWheelbarrowRows = builder.defineInteger("metalWheelbarrowRows", 2, 1, MAXIMUM_ROWS, "Rows of 9 slots in a Metal Wheelbarrow.");
            wagonRows = builder.defineInteger("wagonRows", 3, 1, MAXIMUM_ROWS, "Rows of 9 slots in a Wagon.");
            playerPullSlowness = builder.defineInteger("playerPullSlowness", 2, 0, 10,
                    "Levels of Slowness a player pulling a Wagon by hand gets (a horse in a Harness pulls it at full speed).");
            letGoDistance = builder.defineDouble("letGoDistance", 8.0, 2.0, 64.0, "A cart further than this from whoever pulls it is let go.");
        }
    }
}
