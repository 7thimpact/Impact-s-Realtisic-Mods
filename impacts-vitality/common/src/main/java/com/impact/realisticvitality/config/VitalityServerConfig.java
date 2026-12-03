package com.impact.realisticvitality.config;

import com.impact.lib.config.ConfigFile;
import com.impact.lib.config.ConfigSpecBuilder;
import com.impact.lib.config.ConfigType;
import com.impact.lib.config.ConfigValue;
import com.impact.lib.config.ImpactsConfig;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.thirst.WaterContainer;
import com.impact.realisticvitality.thirst.WaterPurity;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Vitality's SERVER file: {@code <world>/serverconfig/impactslib/impactsvitality-server.toml}, synced to clients. Every
 * gameplay number in the spec, with the spec's value as its default. Each need's numbers arrive with that need.
 */
public final class VitalityServerConfig {
    private static final int MAXIMUM_TICKS = 72000;
    private static final int MAXIMUM_DRINKS = 1000;
    private static volatile VitalityServerConfig registered;

    public final PuritySettings purity;
    public final ContainerSettings containers;
    public final WaterBlockSettings waterBlocks;
    public final BreathingSettings breathing;
    public final CounterSettings counters;
    public final GestureSettings gestures;
    public final ConfigValue<Boolean> isCreativeExempt;
    public final ConfigFile file;

    private VitalityServerConfig(ConfigSpecBuilder builder) {
        builder.pushSection("purity", "Vitality's water grades on top of Thirst Was Taken 2's purity, and what drinking them does.");
        purity = new PuritySettings(builder);
        builder.popSection();
        builder.pushSection("containers", "Vitality's drink containers: how many drinks each holds and how the Tidebound Canteen refills.");
        containers = new ContainerSettings(builder);
        builder.popSection();
        builder.pushSection("waterBlocks", "The Rain Barrel and buckets.");
        waterBlocks = new WaterBlockSettings(builder);
        builder.popSection();
        builder.pushSection("breathing", "Air tanks, the Air Compressor, the Hand Air Pump and Bottled Air, on top of Thin Air.");
        breathing = new BreathingSettings(builder);
        builder.popSection();
        builder.pushSection("counters", "How long the counting achievements take.");
        counters = new CounterSettings(builder);
        builder.popSection();
        builder.pushSection("gestures", "The condition gestures other players see.");
        gestures = new GestureSettings(builder);
        builder.popSection();
        builder.pushSection("players", "Who Vitality applies to. Spectators are always left alone.");
        isCreativeExempt = builder.defineBoolean("exemptCreative", true, "Creative-mode players get no water-grade effects and show no condition motions.");
        builder.popSection();
        file = builder.register();
    }

    public static VitalityServerConfig register() {
        registered = new VitalityServerConfig(ImpactsConfig.builder(VitalityMod.MOD_ID, ConfigType.SERVER));
        return registered;
    }

    public static VitalityServerConfig get() {
        if (registered == null) {
            throw new IllegalStateException("Vitality's server config is read before it was registered.");
        }
        return registered;
    }

    public static final class PuritySettings {
        public final ConfigValue<List<String>> saltWaterBiomes;
        public final ConfigValue<WaterPurity> rainWater;
        public final ConfigValue<Integer> dirtyFrom;
        public final ConfigValue<Integer> filthyFrom;
        public final ConfigValue<Double> decentQuenchedFactor;
        public final ConfigValue<List<String>> sicknessChances;
        public final ConfigValue<Integer> sicknessTicks;
        public final ConfigValue<List<String>> vomitChances;
        public final ConfigValue<Double> vomitExhaustion;
        public final ConfigValue<Integer> vomitHunger;
        public final ConfigValue<Integer> vomitNauseaTicks;

        private PuritySettings(ConfigSpecBuilder builder) {
            rainWater = builder.defineEnum("rainWater", WaterPurity.DECENT, "What Rain Barrel water is (PURIFIED, CLEAN, DECENT, UNCLEAN...).");
            dirtyFrom = builder.defineInteger("dirtyFrom", 1, 1, 5,
                    "Water for Vitality's containers touching this many blocks in #impactsvitality:dirties_water (dirt, sand, gravel, mud, clay...; below and on the four sides) is Dirty.");
            filthyFrom = builder.defineInteger("filthyFrom", 3, 1, 5,
                    "Touching this many, it's Filthy. Thirst Was Taken 2's dirty water taken there is Filthy too.");
            decentQuenchedFactor = builder.defineDouble("decentQuenchedFactor", 0.75, 0.0, 1.0,
                    "Decent (rain) water quenches this share of what Clean water does.");
            sicknessChances = builder.defineStringList("sicknessChances", List.of("decent=0.05", "unclean=0.2", "dirty=0.4", "filthy=0.6"),
                    "Chance a drink from Vitality's own containers gives Hunger (food poisoning), as purity=chance. Thirst Was Taken 2's bottles use its own sickness.");
            sicknessTicks = builder.defineInteger("sicknessTicks", 600, 0, MAXIMUM_TICKS, "Ticks of Hunger from unsafe water.");
            vomitChances = builder.defineStringList("vomitChances", List.of("dirty=0.1", "filthy=0.35"),
                    "Chance each water makes you throw up, from any container, as purity=chance.");
            vomitExhaustion = builder.defineDouble("vomitExhaustion", 16.0, 0.0, 400.0,
                    "Thirst exhaustion throwing up adds (Thirst Was Taken 2 takes a thirst point per 4).");
            vomitHunger = builder.defineInteger("vomitHunger", 4, 0, 20, "Hunger points throwing up costs.");
            vomitNauseaTicks = builder.defineInteger("vomitNauseaTicks", 140, 0, MAXIMUM_TICKS, "Ticks of Nausea after throwing up.");
            saltWaterBiomes = builder.defineStringList("saltWaterBiomes", List.of("#minecraft:is_ocean", "#minecraft:is_beach"),
                    "Biomes (or #biome tags) where water for Vitality's containers is salty.");
        }
    }

    public static final class ContainerSettings {
        public final Map<WaterContainer, ConfigValue<Integer>> capacities;
        public final ConfigValue<Integer> cupPurifyingTicks;
        public final ConfigValue<Integer> tideboundRefillTicks;
        public final ConfigValue<Integer> tideboundWetRefillTicks;
        public final ConfigValue<Integer> woodenBucketDrinks;

        private ContainerSettings(ConfigSpecBuilder builder) {
            Map<WaterContainer, ConfigValue<Integer>> containerCapacities = new EnumMap<>(WaterContainer.class);
            for (WaterContainer container : WaterContainer.values()) {
                containerCapacities.put(container, builder.defineInteger(container.gear.configKey + "Drinks", container.defaultCapacity, 1, MAXIMUM_DRINKS,
                        "Drinks the " + container.itemPath + " holds."));
            }
            capacities = Collections.unmodifiableMap(containerCapacities);
            cupPurifyingTicks = builder.defineInteger("cupPurifyingTicks", 300, 1, MAXIMUM_TICKS, "Ticks a filled Wooden Cup takes to purify on a campfire.");
            tideboundRefillTicks = builder.defineInteger("tideboundRefillTicks", 400, 1, MAXIMUM_TICKS,
                    "Ticks between the Tidebound Canteen's refills (1 drink of purified water).");
            tideboundWetRefillTicks = builder.defineInteger("tideboundWetRefillTicks", 100, 1, MAXIMUM_TICKS,
                    "Ticks between its refills while it's in rain or water.");
            woodenBucketDrinks = builder.defineInteger("woodenBucketDrinks", 4, 1, MAXIMUM_DRINKS,
                    "Drinks in Crafting's Water-filled Wooden Bucket before it's empty.");
        }
    }

    public static final class WaterBlockSettings {
        public final ConfigValue<Integer> bucketDrinks;
        public final ConfigValue<Integer> rainBarrelTicksPerDrink;
        public final ConfigValue<Integer> rainBarrelDrinks;

        private WaterBlockSettings(ConfigSpecBuilder builder) {
            bucketDrinks = builder.defineInteger("bucketDrinks", 4, 1, MAXIMUM_DRINKS, "Drinks in a bucket of water poured into a Rain Barrel.");
            rainBarrelTicksPerDrink = builder.defineInteger("rainBarrelTicksPerDrink", 1200, 1, MAXIMUM_TICKS,
                    "Ticks of rain under open sky for the Rain Barrel to collect 1 drink.");
            rainBarrelDrinks = builder.defineInteger("rainBarrelDrinks", 16, 1, MAXIMUM_DRINKS, "Drinks a Rain Barrel holds.");
        }
    }

    public static final class BreathingSettings {
        private static final int MAXIMUM_TANK_TICKS = 1_728_000;

        public final ConfigValue<Integer> bottledAirBubbles;
        public final ConfigValue<Double> idleBreathing;
        public final ConfigValue<Double> walkingBreathing;
        public final ConfigValue<Double> hardBreathing;
        public final ConfigValue<Integer> airTankTicks;
        public final ConfigValue<Integer> shulkerAirTankTicks;
        public final ConfigValue<Integer> tankRefillTicks;
        public final ConfigValue<Integer> tankRefillDelayTicks;
        public final ConfigValue<Double> rebreatherTankMultiplier;
        public final ConfigValue<Integer> compressorRefillTicks;
        public final ConfigValue<Integer> airTankRatingPsi;
        public final ConfigValue<Integer> shulkerAirTankRatingPsi;
        public final ConfigValue<Double> tankMaximumOverfill;
        public final ConfigValue<Double> tankBurstChancePerSecond;
        public final ConfigValue<Double> tankBurstDamage;
        public final ConfigValue<Integer> handPumpTicks;

        private BreathingSettings(ConfigSpecBuilder builder) {
            bottledAirBubbles = builder.defineInteger("bottledAirBubbles", 10, 1, 10, "Bubbles a Bottled Air gives back, all of it in one breath (10 is a full bar).");
            idleBreathing = builder.defineDouble("idleBreathing", 0.5, 0.0, 10.0,
                    "How fast a player breathes from a tank standing still, against walking (1). Harder breathing empties tanks faster.");
            walkingBreathing = builder.defineDouble("walkingBreathing", 1.0, 0.0, 10.0, "How fast while walking.");
            hardBreathing = builder.defineDouble("hardBreathing", 2.0, 0.0, 10.0, "How fast while sprinting or swimming.");
            airTankTicks = builder.defineInteger("airTankTicks", 3600, 1, MAXIMUM_TANK_TICKS,
                    "Ticks an Air Tank at its rating supplies, breathing at a walking pace (3 minutes). Harder work uses it faster.");
            shulkerAirTankTicks = builder.defineInteger("shulkerAirTankTicks", 18000, 1, MAXIMUM_TANK_TICKS, "Ticks a Shulker Air Tank supplies (15 minutes).");
            tankRefillTicks = builder.defineInteger("tankRefillTicks", 7200, 1, MAXIMUM_TICKS,
                    "Ticks an empty tank takes to refill to its rating in good air (6 minutes, slower than it empties). Only a compressor pumps past the rating.");
            tankRefillDelayTicks = builder.defineInteger("tankRefillDelayTicks", 200, 0, MAXIMUM_TICKS,
                    "Ticks after the last breath from a tank before good air starts refilling it (10 seconds), so surfacing doesn't top it up at once.");
            rebreatherTankMultiplier = builder.defineDouble("rebreatherTankMultiplier", 2.0, 1.0, 100.0, "Air Tanks last this many times longer with a Rebreather on.");
            compressorRefillTicks = builder.defineInteger("compressorRefillTicks", 100, 1, MAXIMUM_TICKS,
                    "Ticks the Air Compressor takes to fill a tank to its rating (5 seconds). Left in, it keeps pumping past the rating.");
            airTankRatingPsi = builder.defineInteger("airTankRatingPsi", 3000, 1, 100000, "An Air Tank's rated pressure in PSI. A full tank lasts airTankTicks.");
            shulkerAirTankRatingPsi = builder.defineInteger("shulkerAirTankRatingPsi", 4500, 1, 100000, "A Shulker Air Tank's rated pressure in PSI.");
            tankMaximumOverfill = builder.defineDouble("tankMaximumOverfill", 1.2, 1.0, 10.0,
                    "How far past its rating a tank can be pumped (1.2 = 120%). Over the rating it leaks back down when not on a compressor.");
            tankBurstChancePerSecond = builder.defineDouble("tankBurstChancePerSecond", 0.02, 0.0, 1.0,
                    "Chance each second that a tank over its rating bursts while it's pumped or breathed from.");
            tankBurstDamage = builder.defineDouble("tankBurstDamage", 6.0, 0.0, 100.0, "Damage of a bursting tank to its wearer. The tank is left empty.");
            handPumpTicks = builder.defineInteger("handPumpTicks", 100, 1, MAXIMUM_TICKS, "Ticks of pumping the Hand Air Pump takes to fill an empty Air Tank in the off hand to its rating (5 seconds).");
        }
    }

    public static final class GestureSettings {
        public final ConfigValue<Integer> wipeBrowCooldownTicks;

        private GestureSettings(ConfigSpecBuilder builder) {
            wipeBrowCooldownTicks = builder.defineInteger("wipeBrowCooldownTicks", 1200, 0, MAXIMUM_TICKS,
                    "A player who becomes too hot wipes their brow once; ticks before they can do it again (1 minute).");
        }
    }

    public static final class CounterSettings {
        public final ConfigValue<Integer> wellWateredDrinks;

        private CounterSettings(ConfigSpecBuilder builder) {
            wellWateredDrinks = builder.defineInteger("wellWateredDrinks", 500, 1, 1_000_000, "Drinks for \"Well Watered\".");
        }
    }
}
