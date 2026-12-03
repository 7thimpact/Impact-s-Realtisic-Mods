package com.impact.lib.config;

import com.impact.lib.ImpactsLib;

import java.util.List;

/**
 * Lib's own SERVER file: {@code <world>/serverconfig/impactslib/impactslib-server.toml}. The fuel and grinder
 * systems that read it arrive with Impact's Realistic Food (ROADMAP step 3).
 */
public final class LibServerConfig {
    private static volatile LibServerConfig registered;

    /** fuel.*: per-item burn time overrides shared by every Impact mod. */
    public final FuelSettings fuel;
    /** grinder.*: Lib's grinder bowls and grinding sticks. */
    public final GrinderSettings grinder;
    /** temperature.*: item and container temperatures shared by every Impact mod. */
    public final TemperatureSettings temperature;
    /** weights.*: item weights, worked out from recipes, for Inventory's encumbrance. */
    public final WeightSettings weights;
    /** gloves.*: what working without gloves costs. */
    public final GloveSettings gloves;
    public final ConfigFile file;

    private LibServerConfig(ConfigSpecBuilder builder) {
        builder.pushSection("fuel", "Burn times shared by every Impact mod.");
        fuel = new FuelSettings(builder);
        builder.popSection();
        builder.pushSection("grinder", "Lib's grinder bowls and grinding sticks.");
        grinder = new GrinderSettings(builder);
        builder.popSection();
        builder.pushSection("temperature", "Temperatures of items and containers, shared by every Impact mod. All in °F.");
        temperature = new TemperatureSettings(builder);
        builder.popSection();
        builder.pushSection("weights", "Item weights. Crafted items weigh what their ingredients weigh, so only raw items need numbers.");
        weights = new WeightSettings(builder);
        builder.popSection();
        builder.pushSection("gloves", "Working without gloves. Only while another Impact mod is installed: Lib alone adds no gameplay.");
        gloves = new GloveSettings(builder);
        builder.popSection();
        file = builder.register();
    }

    /** Builds and registers the file. Called once, during Lib's mod construction. */
    public static LibServerConfig register() {
        registered = new LibServerConfig(ImpactsConfig.builder(ImpactsLib.MOD_ID, ConfigType.SERVER));
        return registered;
    }

    public static LibServerConfig get() {
        if (registered == null) {
            throw new IllegalStateException("Impact's Lib server config is read before Lib registered it.");
        }
        return registered;
    }

    public static final class FuelSettings {
        public final ConfigValue<List<String>> overrides;

        private FuelSettings(ConfigSpecBuilder builder) {
            overrides = builder.defineStringList("overrides", List.of(),
                    "Burn time overrides, as item=ticks. Example: [\"impactscrafting:wood_scraps=100\"]. 200 ticks smelt one item.");
        }
    }

    public static final class GrinderSettings {
        private static final int DEFAULT_WOODEN_DURABILITY = 64;
        private static final int DEFAULT_STONE_DURABILITY = 256;
        private static final int MINIMUM_DURABILITY = 1;
        private static final int MAXIMUM_DURABILITY = 10000;
        private static final int DEFAULT_WOODEN_STICK_GRIND_TICKS = 30;
        private static final int DEFAULT_STONE_STICK_GRIND_TICKS = 20;
        private static final int MINIMUM_GRIND_TICKS = 1;
        private static final int MAXIMUM_GRIND_TICKS = 1200;
        private static final int DEFAULT_BOWL_CAPACITY = 16;
        private static final int MINIMUM_BOWL_CAPACITY = 1;
        private static final int MAXIMUM_BOWL_CAPACITY = 64;

        public final ConfigValue<Integer> woodenDurability;
        public final ConfigValue<Integer> stoneDurability;
        public final ConfigValue<Integer> woodenStickGrindTicks;
        public final ConfigValue<Integer> stoneStickGrindTicks;
        public final ConfigValue<Integer> bowlCapacity;
        public final ConfigValue<Double> shatterDamage;

        private GrinderSettings(ConfigSpecBuilder builder) {
            woodenDurability = builder.defineInteger("woodenDurability", DEFAULT_WOODEN_DURABILITY,
                    MINIMUM_DURABILITY, MAXIMUM_DURABILITY, "Items a wooden grinder bowl or grinding stick grinds before it breaks.");
            stoneDurability = builder.defineInteger("stoneDurability", DEFAULT_STONE_DURABILITY,
                    MINIMUM_DURABILITY, MAXIMUM_DURABILITY, "Items a stone grinder bowl or grinding stick grinds before it breaks.");
            woodenStickGrindTicks = builder.defineInteger("woodenStickGrindTicks", DEFAULT_WOODEN_STICK_GRIND_TICKS,
                    MINIMUM_GRIND_TICKS, MAXIMUM_GRIND_TICKS, "Ticks to grind one item with a wooden grinding stick.");
            stoneStickGrindTicks = builder.defineInteger("stoneStickGrindTicks", DEFAULT_STONE_STICK_GRIND_TICKS,
                    MINIMUM_GRIND_TICKS, MAXIMUM_GRIND_TICKS, "Ticks to grind one item with a stone grinding stick.");
            bowlCapacity = builder.defineInteger("bowlCapacity", DEFAULT_BOWL_CAPACITY, MINIMUM_BOWL_CAPACITY, MAXIMUM_BOWL_CAPACITY,
                    "Items a grinder bowl holds in all (up to 2 kinds, for mixing dyes).");
            shatterDamage = builder.defineDouble("shatterDamage", 3.0, 0.0, 100.0,
                    "Damage of grinding against a glass bowl (#impactslib:fragile_bowls) in the off hand, which shatters it.");
        }
    }

    public static final class TemperatureSettings {
        private static final double MAXIMUM_DEGREES = 1000.0;
        private static final double MAXIMUM_SECONDS = 86400.0;

        public final ConfigValue<Double> freezingBelow;
        public final ConfigValue<Double> coldBelow;
        public final ConfigValue<Double> warmAbove;
        public final ConfigValue<Double> hotAbove;
        public final ConfigValue<Double> itemCoolingSeconds;
        public final ConfigValue<Double> waterSpeedup;
        public final ConfigValue<Double> settleWithin;
        public final ConfigValue<Double> biomeBase;
        public final ConfigValue<Double> biomeScale;
        public final ConfigValue<Integer> coolingAboveY;
        public final ConfigValue<Double> blocksPerDegreeAbove;
        public final ConfigValue<Double> waterTemperature;
        public final ConfigValue<Double> heatSourceWarmth;
        public final ConfigValue<Double> coldSourceChill;
        public final ConfigValue<List<String>> coolants;

        private TemperatureSettings(ConfigSpecBuilder builder) {
            freezingBelow = builder.defineDouble("freezingBelow", 32.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES, "Items and containers below this read Freezing.");
            coldBelow = builder.defineDouble("coldBelow", 50.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES, "Below this (and not Freezing) they read Cold.");
            warmAbove = builder.defineDouble("warmAbove", 80.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES, "Above this (and not Hot) they read Warm. Between Cold and Warm is Average.");
            hotAbove = builder.defineDouble("hotAbove", 110.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES, "Above this they read Hot.");
            itemCoolingSeconds = builder.defineDouble("itemCoolingSeconds", 240.0, 1.0, MAXIMUM_SECONDS,
                    "Seconds for an item to close about two thirds of the gap to its surroundings. The bigger the gap, the faster it changes, so hot items cool fastest in the cold.");
            waterSpeedup = builder.defineDouble("waterSpeedup", 5.0, 1.0, 100.0, "How many times faster an item on the ground changes temperature in water.");
            settleWithin = builder.defineDouble("settleWithin", 1.0, 0.0, MAXIMUM_DEGREES,
                    "Once an item is this close to its surroundings it takes their temperature and loses its own.");
            biomeBase = builder.defineDouble("biomeBase", 30.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES,
                    "Without Vitality, the surroundings are biomeBase + biomeScale x the biome's vanilla temperature (Vitality's own model replaces this).");
            biomeScale = builder.defineDouble("biomeScale", 40.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES, "See biomeBase. Plains (0.8) is 62°F, desert (2.0) 110°F.");
            coolingAboveY = builder.defineInteger("coolingAboveY", 100, -4096, 4096, "Without Vitality: above this height it gets colder.");
            blocksPerDegreeAbove = builder.defineDouble("blocksPerDegreeAbove", 3.0, 0.1, MAXIMUM_DEGREES, "Blocks of height per 1°F colder above coolingAboveY.");
            waterTemperature = builder.defineDouble("waterTemperature", 55.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES,
                    "Temperature of water an item lies in (35°F where it's cold enough to snow).");
            heatSourceWarmth = builder.defineDouble("heatSourceWarmth", 30.0, 0.0, MAXIMUM_DEGREES,
                    "Without Vitality: °F a lit heat source (#impactslib:heat_sources) right next to a spot adds, less with distance up to 3 blocks.");
            coldSourceChill = builder.defineDouble("coldSourceChill", 10.0, 0.0, MAXIMUM_DEGREES,
                    "Without Vitality: °F a cold block (#impactslib:cold_sources) right next to a spot takes away, less with distance.");
            coolants = builder.defineStringList("coolants",
                    List.of("minecraft:ice=28", "minecraft:packed_ice=20", "minecraft:blue_ice=5", "minecraft:snow_block=30", "minecraft:snowball=31",
                            "impactsfood:ice_cubes=26"),
                    "Items that chill the container they're in, as item=°F: the container is never warmer than its coldest coolant.");
        }
    }

    public static final class WeightSettings {
        private static final double MAXIMUM_WEIGHT = 10000.0;
        /**
         * Metal ingots and the raw ore they smelt from (gold is about twice as dense as iron or copper). Nuggets weigh a
         * ninth of the ingot and blocks nine ingots by their recipes. Ingots are set rather than nuggets because smelting
         * an ore block would otherwise give a lighter ingot.
         */
        private static final List<String> BASE_FORM_WEIGHTS = List.of(
                "minecraft:iron_ingot=0.108", "minecraft:raw_iron=0.108",
                "minecraft:gold_ingot=0.216", "minecraft:raw_gold=0.216",
                "minecraft:copper_ingot=0.108", "minecraft:raw_copper=0.108");

        public final ConfigValue<Double> blockStackWeight;
        public final ConfigValue<Double> itemStackWeight;
        public final ConfigValue<List<String>> overrides;

        private WeightSettings(ConfigSpecBuilder builder) {
            blockStackWeight = builder.defineDouble("blockStackWeight", 3.0, 0.0, MAXIMUM_WEIGHT,
                    "What a full stack of a raw block (one no recipe makes: dirt, logs, stone) weighs. One block weighs this divided by its stack size.");
            itemStackWeight = builder.defineDouble("itemStackWeight", 1.0, 0.0, MAXIMUM_WEIGHT,
                    "What a full stack of a raw item (raw ores, mob drops, crops) weighs. An item that stacks to 1 weighs all of it.");
            overrides = builder.defineStringList("overrides", BASE_FORM_WEIGHTS,
                    "Weights of single items, as item=weight. Everything crafted from an overridden item follows it.",
                    "The defaults weigh metal ingots, and raw ore as much as the ingot it smelts into: a nugget is a ninth of an",
                    "ingot and a block nine ingots.");
        }
    }

    public static final class GloveSettings {
        public final ConfigValue<Boolean> isEnabled;
        public final ConfigValue<Integer> woodBlocksPerSplinter;
        public final ConfigValue<Double> splinterDamage;
        public final ConfigValue<Double> roughToolSplinterChance;
        public final ConfigValue<Double> thornDamage;
        public final ConfigValue<Integer> leatherGlovesDurability;
        public final ConfigValue<Integer> workGlovesDurability;
        public final ConfigValue<Double> hotItemBurnDamage;
        public final ConfigValue<Integer> hotItemBurnIntervalTicks;
        public final ConfigValue<Boolean> isOffHandRefusingHotItems;
        public final ConfigValue<Double> glovedHurtChance;
        public final ConfigValue<Boolean> isGloveHasteOn;

        private GloveSettings(ConfigSpecBuilder builder) {
            isEnabled = builder.defineBoolean("enabled", true, "Bare hands get hurt by the work below.");
            woodBlocksPerSplinter = builder.defineInteger("woodBlocksPerSplinter", 4, 1, 1000,
                    "Wood blocks (#impactslib:splintering_blocks) broken with an empty hand per splinter.");
            splinterDamage = builder.defineDouble("splinterDamage", 1.0, 0.0, 100.0, "Damage of a splinter (1 is half a heart).");
            roughToolSplinterChance = builder.defineDouble("roughToolSplinterChance", 0.1, 0.0, 1.0,
                    "Chance of a splinter per blow of a hold-to-use action (hammering, grinding, knapping) with a rough tool (#impactslib:rough_tools) in either hand.");
            thornDamage = builder.defineDouble("thornDamage", 1.0, 0.0, 100.0,
                    "Damage of breaking or picking from a thorny block (#impactslib:thorny_blocks: cactus, sweet berry bushes) by hand.");
            leatherGlovesDurability = builder.defineInteger("leatherGlovesDurability", 200, 1, 100000, "Uses Leather Gloves last (one per splinter or thorn they meet).");
            workGlovesDurability = builder.defineInteger("workGlovesDurability", 500, 1, 100000, "Uses Work Gloves last.");
            hotItemBurnDamage = builder.defineDouble("hotItemBurnDamage", 1.0, 0.0, 100.0,
                    "Damage of holding a Hot item without tongs (#impactslib:tongs) in the other hand. Gloves don't help.");
            hotItemBurnIntervalTicks = builder.defineInteger("hotItemBurnIntervalTicks", 10, 1, 72000,
                    "Ticks between burns from a Hot item. 10 is the pace of standing in fire.");
            isOffHandRefusingHotItems = builder.defineBoolean("offHandRefusesHotItems", true,
                    "The off hand can't hold a Hot item, even with tongs: it goes into the inventory (or drops when that's full).");
            glovedHurtChance = builder.defineDouble("glovedHurtChance", 0.5, 0.0, 1.0,
                    "Chance a splinter or thorn still hurts through worn gloves (0.5 = half as often as bare-handed).");
            isGloveHasteOn = builder.defineBoolean("gloveHaste", true, "Worn Work Gloves give Haste I (Leather Gloves don't).");
        }
    }
}
