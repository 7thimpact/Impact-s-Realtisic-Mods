package com.impact.realisticfood.config;

import com.impact.lib.config.ConfigFile;
import com.impact.lib.config.ConfigSpecBuilder;
import com.impact.lib.config.ConfigType;
import com.impact.lib.config.ConfigValue;
import com.impact.lib.config.ImpactsConfig;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.food.FixedFood;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Food's SERVER file: {@code <world>/serverconfig/impactslib/impactsfood-server.toml}. Every gameplay number in the
 * spec, with the spec's value as its default. Forge sends this file to clients, so food values match on both sides.
 */
public final class FoodServerConfig {
    private static final int MAXIMUM_TICKS = 72000;
    private static final int MAXIMUM_EAT_TICKS = 200;
    private static final int MAXIMUM_DURABILITY = 10000;
    private static final int MAXIMUM_HUNGER = 20;
    private static final double MAXIMUM_MULTIPLIER = 10.0;
    private static final double MAXIMUM_SATURATION = 2.0;

    private static volatile FoodServerConfig registered;

    public final KnifeSettings knives;
    public final CuttingSettings cutting;
    public final PieceSettings pieces;
    public final BoilingSettings boiling;
    public final SoupSettings soup;
    public final StoneBoilingSettings stoneBoiling;
    public final SpitSettings spit;
    public final RawFoodSettings rawFood;
    public final StyleSettings styles;
    public final CookingSlabSettings cookingSlabs;
    public final Map<FixedFood, FixedFoodSettings> fixedFoods;
    public final BurntFoodSettings burntFood;
    public final MushSettings mush;
    public final CounterSettings counters;
    public final SpoilingSettings spoiling;
    public final IceSettings ice;
    public final ConfigFile file;

    private FoodServerConfig(ConfigSpecBuilder builder) {
        builder.pushSection("knives", "Flint and Iron Knives.");
        knives = new KnifeSettings(builder);
        builder.popSection();
        builder.pushSection("cutting", "Cutting raw food with a knife.");
        cutting = new CuttingSettings(builder);
        builder.popSection();
        builder.pushSection("pieces", "Cuts, pieces, fillets and slices.");
        pieces = new PieceSettings(builder);
        builder.popSection();
        builder.pushSection("boiling", "Boiling water in cauldrons and campfire buckets.");
        boiling = new BoilingSettings(builder);
        builder.popSection();
        builder.pushSection("soup", "Soup batches.");
        soup = new SoupSettings(builder);
        builder.popSection();
        builder.pushSection("stoneBoiling", "Stone boiling with Hot Pebbles (only with Impact's Realistic Crafting).");
        stoneBoiling = new StoneBoilingSettings(builder);
        builder.popSection();
        builder.pushSection("spit", "Spit roasting on campfires.");
        spit = new SpitSettings(builder);
        builder.popSection();
        builder.pushSection("rawFood", "Eating dangerously raw or always unsafe food.");
        rawFood = new RawFoodSettings(builder);
        builder.popSection();
        builder.pushSection("cooking", "The cooking styles: food values relative to the base food, and cooking times.");
        styles = new StyleSettings(builder);
        builder.popSection();
        builder.pushSection("cookingSlabs", "Cooking Slabs: heated from below, they sear food and wear out.");
        cookingSlabs = new CookingSlabSettings(builder);
        builder.popSection();
        builder.pushSection("foods", "Food values of Food's own foods (pieces and styled foods follow other foods instead).");
        fixedFoods = defineFixedFoods(builder);
        builder.popSection();
        builder.pushSection("burntFood", "Burnt Food as fuel and compost (its food values are under foods.burntFood).");
        burntFood = new BurntFoodSettings(builder);
        builder.popSection();
        builder.pushSection("mush", "Mush as compost (its food values are under foods.mush).");
        mush = new MushSettings(builder);
        builder.popSection();
        builder.pushSection("counters", "Achievement counts.");
        counters = new CounterSettings(builder);
        builder.popSection();
        builder.pushSection("spoiling", "Food spoiling over time, faster when warm and not at all when frozen.");
        spoiling = new SpoilingSettings(builder);
        builder.popSection();
        builder.pushSection("ice", "Bowls of water freezing into ice cubes, and ice cubes melting.");
        ice = new IceSettings(builder);
        builder.popSection();
        file = builder.register();
    }

    public static FoodServerConfig register() {
        registered = new FoodServerConfig(ImpactsConfig.builder(FoodMod.MOD_ID, ConfigType.SERVER));
        return registered;
    }

    public static FoodServerConfig get() {
        if (registered == null) {
            throw new IllegalStateException("Food's server config is read before it was registered.");
        }
        return registered;
    }

    private static Map<FixedFood, FixedFoodSettings> defineFixedFoods(ConfigSpecBuilder builder) {
        Map<FixedFood, FixedFoodSettings> settings = new EnumMap<>(FixedFood.class);
        for (FixedFood food : FixedFood.values()) {
            settings.put(food, new FixedFoodSettings(builder, food));
        }
        return Collections.unmodifiableMap(settings);
    }

    public static final class FixedFoodSettings {
        public final ConfigValue<Integer> hunger;
        public final ConfigValue<Double> saturation;
        public final ConfigValue<Integer> eatTicks;
        /** Only for foods with an effect (Burnt Food's Nausea, Bone Broth's Regeneration). */
        public final Optional<ConfigValue<Double>> effectChance;
        public final Optional<ConfigValue<Integer>> effectTicks;

        private FixedFoodSettings(ConfigSpecBuilder builder, FixedFood food) {
            builder.pushSection(food.configKey(), food.displayName + ".");
            FixedFood.Defaults defaults = food.defaults;
            hunger = builder.defineInteger("hunger", defaults.hunger(), 0, MAXIMUM_HUNGER, "Hunger it restores.");
            saturation = builder.defineDouble("saturation", defaults.saturation(), 0.0, MAXIMUM_SATURATION, "Its saturation modifier.");
            eatTicks = builder.defineInteger("eatTicks", defaults.eatTicks(), 1, MAXIMUM_EAT_TICKS, "Ticks to eat it (vanilla food takes 32).");
            effectChance = defaults.effect().map(effect -> builder.defineDouble("effectChance", effect.defaultChance(), 0.0, 1.0,
                    "Chance that eating it gives its effect."));
            effectTicks = defaults.effect().map(effect -> builder.defineInteger("effectTicks", effect.defaultTicks(), 1, MAXIMUM_TICKS,
                    "Ticks the effect lasts."));
            builder.popSection();
        }
    }

    public static final class KnifeSettings {
        public final ConfigValue<Integer> flintDurability;
        public final ConfigValue<Integer> ironDurability;

        private KnifeSettings(ConfigSpecBuilder builder) {
            flintDurability = builder.defineInteger("flintDurability", 64, 1, MAXIMUM_DURABILITY, "Cuts a Flint Knife makes before it breaks.");
            ironDurability = builder.defineInteger("ironDurability", 250, 1, MAXIMUM_DURABILITY, "Cuts an Iron Knife makes before it breaks.");
        }
    }

    public static final class CuttingSettings {
        public final ConfigValue<Boolean> areByproductsOn;
        public final ConfigValue<List<String>> yieldOverrides;
        public final ConfigValue<List<String>> byproductChanceOverrides;

        private CuttingSettings(ConfigSpecBuilder builder) {
            areByproductsOn = builder.defineBoolean("byproducts", true, "Cutting can give bones, feathers, rabbit hide and bone meal.");
            yieldOverrides = builder.defineStringList("yieldOverrides", List.of(),
                    "Pieces one cut gives, as input=count. Unlisted inputs use the recipe's count (2). Example: [\"minecraft:beef=3\"].");
            byproductChanceOverrides = builder.defineStringList("byproductChanceOverrides", List.of(),
                    "Byproduct chance per input, as input=chance (0 to 1). Unlisted inputs use the recipe's chance. Example: [\"minecraft:beef=0.5\"].");
        }
    }

    public static final class PieceSettings {
        public final ConfigValue<Double> foodShare;
        public final ConfigValue<Integer> furnaceTicks;
        public final ConfigValue<Integer> smokerTicks;
        public final ConfigValue<Integer> campfireTicks;

        private PieceSettings(ConfigSpecBuilder builder) {
            foodShare = builder.defineDouble("foodShare", 0.5, 0.0, 1.0,
                    "A piece restores this share of the whole item's hunger (rounded down, at least 1). Cutting never gains food.");
            furnaceTicks = builder.defineInteger("furnaceTicks", 100, 1, MAXIMUM_TICKS, "Ticks a raw piece takes to cook in a furnace.");
            smokerTicks = builder.defineInteger("smokerTicks", 50, 1, MAXIMUM_TICKS, "Ticks a raw piece takes to cook in a smoker.");
            campfireTicks = builder.defineInteger("campfireTicks", 300, 1, MAXIMUM_TICKS, "Ticks a raw piece takes to cook on a campfire.");
        }
    }

    public static final class BoilingSettings {
        public final ConfigValue<Integer> heatUpTicks;
        public final ConfigValue<Integer> coolDownTicks;
        public final ConfigValue<Integer> evaporationTicks;
        public final ConfigValue<Integer> bucketBoils;
        public final ConfigValue<Integer> bucketHeatUpTicks;
        public final ConfigValue<Integer> bucketItemSlots;
        public final ConfigValue<Integer> cauldronItemSlots;
        public final ConfigValue<List<String>> boilTickOverrides;
        public final ConfigValue<Double> insideDamage;
        public final ConfigValue<Double> touchDamage;
        public final ConfigValue<Integer> touchIntervalTicks;

        private BoilingSettings(ConfigSpecBuilder builder) {
            heatUpTicks = builder.defineInteger("heatUpTicks", 200, 1, MAXIMUM_TICKS, "Ticks a water cauldron over a heat source takes to boil.");
            coolDownTicks = builder.defineInteger("coolDownTicks", 200, 0, MAXIMUM_TICKS, "Ticks a cauldron keeps boiling after its heat is taken away.");
            evaporationTicks = builder.defineInteger("evaporationTicks", 2400, 1, MAXIMUM_TICKS, "A boiling cauldron loses 1 water level this often.");
            bucketBoils = builder.defineInteger("bucketBoils", 8, 1, 1000, "Boils a water bucket on a campfire lasts.");
            bucketHeatUpTicks = builder.defineInteger("bucketHeatUpTicks", 100, 1, MAXIMUM_TICKS, "Ticks a campfire bucket takes to boil.");
            bucketItemSlots = builder.defineInteger("bucketItemSlots", 2, 1, 16, "Single items a campfire bucket boils at once.");
            cauldronItemSlots = builder.defineInteger("cauldronItemSlots", 8, 1, 64, "Single items a cauldron boils at once (soup ingredients have their own room).");
            boilTickOverrides = builder.defineStringList("boilTickOverrides", List.of(),
                    "Boil time per input, as input=ticks. Unlisted inputs use their recipe's boil_ticks. Example: [\"minecraft:egg=150\"].");
            insideDamage = builder.defineDouble("insideDamage", 1.0, 0.0, 100.0, "Burn damage to anything standing inside a boiling cauldron, dealt like fire.");
            touchDamage = builder.defineDouble("touchDamage", 0.5, 0.0, 100.0, "Damage to anything touching (standing against) a hot cauldron.");
            touchIntervalTicks = builder.defineInteger("touchIntervalTicks", 20, 1, MAXIMUM_TICKS, "How often touching a hot cauldron hurts.");
        }
    }

    public static final class SoupSettings {
        public final ConfigValue<Integer> cookTicks;
        public final ConfigValue<Integer> maxBowls;
        public final ConfigValue<Integer> bucketBowls;
        public final ConfigValue<Integer> servingsPerWaterLevel;
        public final ConfigValue<Integer> settleTicks;
        public final ConfigValue<Integer> cauldronIngredientSlots;
        public final ConfigValue<Integer> bucketIngredientSlots;

        private SoupSettings(ConfigSpecBuilder builder) {
            cookTicks = builder.defineInteger("cookTicks", 400, 1, MAXIMUM_TICKS,
                    "Ticks a soup batch cooks before it can be served, and ingredients wait before they turn into Watery Soup.");
            maxBowls = builder.defineInteger("maxBowls", 6, 1, 64, "Servings one cauldron batch makes at most.");
            bucketBowls = builder.defineInteger("bucketBowls", 2, 1, 64, "Servings one campfire bucket batch makes at most.");
            servingsPerWaterLevel = builder.defineInteger("servingsPerWaterLevel", 2, 1, 64, "Servings that use up 1 water level.");
            settleTicks = builder.defineInteger("settleTicks", 40, 1, MAXIMUM_TICKS,
                    "Ticks after the last ingredient goes in before the pot decides which soup it makes, so a bigger recipe can still be finished.");
            cauldronIngredientSlots = builder.defineInteger("cauldronIngredientSlots", 12, 1, 64, "Soup ingredients a cauldron holds (three sets of the biggest soup).");
            bucketIngredientSlots = builder.defineInteger("bucketIngredientSlots", 4, 1, 64, "Soup ingredients a campfire bucket holds (one set).");
        }
    }

    public static final class StoneBoilingSettings {
        public final ConfigValue<Integer> boilTicks;
        public final ConfigValue<Double> pebbleHeatFahrenheit;
        public final ConfigValue<Double> pebbleBoilsAboveFahrenheit;
        public final ConfigValue<Integer> heatTicks;
        public final ConfigValue<Integer> potBoils;

        private StoneBoilingSettings(ConfigSpecBuilder builder) {
            boilTicks = builder.defineInteger("boilTicks", 600, 1, MAXIMUM_TICKS, "Ticks one Hot Pebble keeps a stone-boiling pot boiling.");
            pebbleHeatFahrenheit = builder.defineDouble("pebbleHeatFahrenheit", 300.0, 0.0, 3000.0,
                    "°F a Hot Pebble comes off the campfire at. It cools toward its surroundings (Lib's temperature.itemCoolingSeconds).");
            pebbleBoilsAboveFahrenheit = builder.defineDouble("pebbleBoilsAboveFahrenheit", 212.0, 0.0, 3000.0,
                    "A Hot Pebble stays hot enough to boil water above this °F, then turns back into its pebble.");
            heatTicks = builder.defineInteger("heatTicks", 40, 1, MAXIMUM_TICKS, "Ticks of holding use on a lit campfire to heat a pebble into a Hot Pebble.");
            potBoils = builder.defineInteger("potBoils", 8, 1, 1000,
                    "Boils the water of a stone-boiling pot lasts (each item boiled on its own, or every 2 soup servings, uses one).");
        }
    }

    public static final class SpitSettings {
        public final ConfigValue<Integer> slots;
        public final ConfigValue<Double> speed;
        public final ConfigValue<Double> turnSpeed;
        public final ConfigValue<Integer> turnTicks;

        private SpitSettings(ConfigSpecBuilder builder) {
            slots = builder.defineInteger("slots", 6, 1, 16, "Items a spit holds, on top of the campfire's own 4.");
            speed = builder.defineDouble("speed", 1.25, 0.1, MAXIMUM_MULTIPLIER, "Spit items cook this many times faster than on the campfire.");
            turnSpeed = builder.defineDouble("turnSpeed", 1.5, 0.1, MAXIMUM_MULTIPLIER, "Cooking speeds up by this much more for a while after the spit is turned.");
            turnTicks = builder.defineInteger("turnTicks", 100, 1, MAXIMUM_TICKS, "Ticks a turn's speed-up lasts.");
        }
    }

    public static final class IceSettings {
        private static final int MAXIMUM_CUBES = 64;
        private static final int MAXIMUM_MELT_TICKS = 24000 * 30;
        private static final double MAXIMUM_DEGREES = 200.0;

        public final ConfigValue<Integer> cubesPerBowl;
        public final ConfigValue<Integer> meltTicks;
        public final ConfigValue<Double> meltReferenceFahrenheit;
        public final ConfigValue<Double> iceCubeFahrenheit;
        public final ConfigValue<Double> chilledAboveCoolant;

        private IceSettings(ConfigSpecBuilder builder) {
            cubesPerBowl = builder.defineInteger("cubesPerBowl", 4, 1, MAXIMUM_CUBES, "Ice cubes a Bowl of Ice Cubes empties into.");
            meltTicks = builder.defineInteger("meltTicks", 12000, 1, MAXIMUM_MELT_TICKS,
                    "Ticks ice cubes (and a bowl of ice) last at meltReferenceFahrenheit; warmer melts faster, Freezing not at all.");
            meltReferenceFahrenheit = builder.defineDouble("meltReferenceFahrenheit", 65.0, 33.0, MAXIMUM_DEGREES, "The °F meltTicks is measured at.");
            iceCubeFahrenheit = builder.defineDouble("iceCubeFahrenheit", 26.0, -MAXIMUM_DEGREES, MAXIMUM_DEGREES,
                    "An ice cube's °F when Lib's coolant list doesn't name it.");
            chilledAboveCoolant = builder.defineDouble("chilledAboveCoolant", 10.0, 0.0, MAXIMUM_DEGREES,
                    "Food chilled with an ice cube in a crafting grid comes out this many °F above the ice cube.");
        }
    }

    public static final class SpoilingSettings {
        private static final double MAXIMUM_DAYS = 3650.0;
        private static final double MAXIMUM_RATE = 100.0;

        public final ConfigValue<List<String>> shelfLives;
        public final ConfigValue<Double> defaultShelfLifeDays;
        public final ConfigValue<Double> freezingRate;
        public final ConfigValue<Double> coldRate;
        public final ConfigValue<Double> averageRate;
        public final ConfigValue<Double> warmRate;
        public final ConfigValue<Double> hotRate;
        public final ConfigValue<Double> staleBelow;
        public final ConfigValue<Double> spoilingBelow;
        public final ConfigValue<Double> staleSicknessChance;
        public final ConfigValue<Double> spoilingSicknessChance;
        public final ConfigValue<Integer> sicknessTicks;
        public final ConfigValue<Double> rottenFoodCompostChance;

        private SpoilingSettings(ConfigSpecBuilder builder) {
            shelfLives = builder.defineStringList("shelfLives", List.of(
                            "#impactsfood:dried_foods=30", "minecraft:dried_kelp=30",
                            "#impactsfood:raw_risky=2", "minecraft:chicken=2", "minecraft:tropical_fish=2", "minecraft:pufferfish=2",
                            "#impactsfood:meat_cuts=2", "#impactsfood:fish_fillets=2",
                            "minecraft:cooked_beef=4", "minecraft:cooked_porkchop=4", "minecraft:cooked_chicken=4", "minecraft:cooked_mutton=4",
                            "minecraft:cooked_rabbit=4", "minecraft:cooked_cod=4", "minecraft:cooked_salmon=4", "impactsfood:cooked_tropical_fish=4",
                            "#impactsfood:toasted_foods=6", "#impactsfood:boiled_foods=3", "#impactsfood:soups=3",
                            "minecraft:mushroom_stew=3", "minecraft:rabbit_stew=3", "minecraft:beetroot_soup=3", "minecraft:suspicious_stew=3",
                            "minecraft:bread=6", "minecraft:cookie=6", "minecraft:pumpkin_pie=4", "minecraft:baked_potato=4",
                            "minecraft:carrot=8", "minecraft:potato=8", "minecraft:beetroot=8", "minecraft:apple=8", "minecraft:melon_slice=8",
                            "minecraft:sweet_berries=8", "minecraft:glow_berries=8"),
                    "Shelf life in Minecraft days, as item=days or #tag=days (the first match wins; 0 never spoils).");
            defaultShelfLifeDays = builder.defineDouble("defaultShelfLifeDays", 5.0, 0.0, MAXIMUM_DAYS, "Shelf life of food not listed in shelfLives.");
            freezingRate = builder.defineDouble("freezingRate", 0.0, 0.0, MAXIMUM_RATE, "How fast Freezing food spoils (1 is the usual pace; 0 stops it).");
            coldRate = builder.defineDouble("coldRate", 0.5, 0.0, MAXIMUM_RATE, "How fast Cold food spoils.");
            averageRate = builder.defineDouble("averageRate", 1.0, 0.0, MAXIMUM_RATE, "How fast food at an average temperature spoils.");
            warmRate = builder.defineDouble("warmRate", 1.5, 0.0, MAXIMUM_RATE, "How fast Warm food spoils.");
            hotRate = builder.defineDouble("hotRate", 2.5, 0.0, MAXIMUM_RATE, "How fast Hot food spoils.");
            staleBelow = builder.defineDouble("staleBelow", 0.5, 0.0, 1.0, "Food is Stale once less than this share of its shelf life is left.");
            spoilingBelow = builder.defineDouble("spoilingBelow", 0.15, 0.0, 1.0, "Food is Spoiling once less than this share is left.");
            staleSicknessChance = builder.defineDouble("staleSicknessChance", 0.1, 0.0, 1.0, "Chance that eating Stale food gives Hunger.");
            spoilingSicknessChance = builder.defineDouble("spoilingSicknessChance", 0.4, 0.0, 1.0, "Chance that eating Spoiling food gives Hunger.");
            sicknessTicks = builder.defineInteger("sicknessTicks", 300, 1, MAXIMUM_TICKS, "Ticks of Hunger from stale or spoiling food.");
            rottenFoodCompostChance = builder.defineDouble("rottenFoodCompostChance", 0.65, 0.0, 1.0, "Chance Rotten Food raises a composter's level.");
        }
    }

    public static final class RawFoodSettings {
        public final ConfigValue<Double> chance;
        public final ConfigValue<Integer> durationTicks;
        public final ConfigValue<Integer> nauseaTicks;
        public final ConfigValue<Integer> randomEffectCount;
        public final ConfigValue<Integer> randomEffectTicks;
        public final ConfigValue<List<String>> overrides;

        private RawFoodSettings(ConfigSpecBuilder builder) {
            chance = builder.defineDouble("chance", 1.0, 0.0, 1.0,
                    "Chance that eating a dangerously raw or always unsafe food makes you sick.");
            durationTicks = builder.defineInteger("durationTicks", 300, 1, MAXIMUM_TICKS, "Ticks of Hunger it gives.");
            nauseaTicks = builder.defineInteger("nauseaTicks", 200, 1, MAXIMUM_TICKS, "Ticks of Nausea it gives.");
            randomEffectCount = builder.defineInteger("randomEffectCount", 2, 0, 3,
                    "How many of Poison, Weakness and Slowness it also gives, picked at random.");
            randomEffectTicks = builder.defineInteger("randomEffectTicks", 200, 1, MAXIMUM_TICKS, "Ticks of each random effect.");
            overrides = builder.defineStringList("overrides", List.of(),
                    "Chance per food, as item=chance. Example: [\"minecraft:beef=0.5\"].");
        }
    }

    public static final class CookingSlabSettings {
        public final ConfigValue<Integer> durability;
        public final ConfigValue<Integer> ironDurabilityMultiplier;
        public final ConfigValue<Integer> heatWearIntervalTicks;
        public final ConfigValue<Integer> cookWear;
        public final ConfigValue<Integer> searTicks;
        public final ConfigValue<Integer> rawCookTicks;
        public final ConfigValue<Integer> burnTicks;
        public final ConfigValue<Integer> stoneRepairPerBlock;
        public final ConfigValue<Integer> ironRepairPerIngot;
        public final ConfigValue<Double> contactDamage;
        public final ConfigValue<Double> explosionPower;
        public final ConfigValue<Boolean> plainSlabFood;

        private CookingSlabSettings(ConfigSpecBuilder builder) {
            durability = builder.defineInteger("durability", 1100, 1, MAXIMUM_DURABILITY,
                    "A stone Cooking Slab's durability: 600 seconds of heat and 25 cooks at the default wear.");
            ironDurabilityMultiplier = builder.defineInteger("ironDurabilityMultiplier", 3, 1, 100, "The Iron Cooking Slab's durability, times a stone one's.");
            heatWearIntervalTicks = builder.defineInteger("heatWearIntervalTicks", 20, 1, MAXIMUM_TICKS, "A heated slab loses 1 durability this often.");
            cookWear = builder.defineInteger("cookWear", 20, 0, MAXIMUM_DURABILITY, "Durability each finished cook takes.");
            searTicks = builder.defineInteger("searTicks", 200, 1, MAXIMUM_TICKS, "Ticks to sear cooked food.");
            rawCookTicks = builder.defineInteger("rawCookTicks", 300, 1, MAXIMUM_TICKS, "Ticks to cook raw food.");
            burnTicks = builder.defineInteger("burnTicks", 200, 1, MAXIMUM_TICKS, "Ticks to burn seared or dried food into Burnt Scraps.");
            stoneRepairPerBlock = builder.defineInteger("stoneRepairPerBlock", 1100, 1, MAXIMUM_DURABILITY,
                    "Durability one polished block gives back to a stone slab.");
            ironRepairPerIngot = builder.defineInteger("ironRepairPerIngot", 660, 1, MAXIMUM_DURABILITY,
                    "Durability one iron ingot gives back to the Iron Cooking Slab.");
            contactDamage = builder.defineDouble("contactDamage", 1.0, 0.0, 100.0, "Burn damage to anything standing on a hot slab.");
            explosionPower = builder.defineDouble("explosionPower", 2.0, 0.0, 10.0,
                    "How strong a worn-out slab's explosion is. It never breaks blocks (a creeper is 3).");
            plainSlabFood = builder.defineBoolean("plainSlabFood", true,
                    "Food can be set on any plain bottom slab, where it doesn't cook; a campfire under it burns the food at once.");
        }
    }

    public static final class StyleSettings {
        public final StyleValues dried;
        public final StyleValues toasted;
        public final StyleValues boiled;
        public final StyleValues baked;
        public final StyleValues seared;
        public final ConfigValue<Double> boiledNegativeEffectChance;
        public final ConfigValue<Integer> dryTicks;
        public final ConfigValue<Integer> smokerDryTicks;
        public final ConfigValue<Integer> toastTicks;
        public final ConfigValue<Integer> rawFurnaceTicks;
        public final ConfigValue<Integer> rawSmokerTicks;
        public final ConfigValue<Integer> rawCampfireTicks;

        private StyleSettings(ConfigSpecBuilder builder) {
            dried = new StyleValues(builder, "dried", "Dried food (furnace, smoker).", 0, 0.75, 16);
            toasted = new StyleValues(builder, "toasted", "Roasted food (campfire, spit).", 1, 1.25, 32);
            boiled = new StyleValues(builder, "boiled", "Boiled food (cauldron, campfire bucket).", 0, 0.9, 24);
            baked = new StyleValues(builder, "baked", "Baked food (smoker).", 1, 1.1, 28);
            seared = new StyleValues(builder, "seared", "Seared food (Cooking Slab).", 1, 1.4, 32);
            boiledNegativeEffectChance = builder.defineDouble("boiledNegativeEffectChance", 0.5, 0.0, 1.0,
                    "Boiling multiplies the chance of a food's negative effects by this (0.5 halves it).");
            dryTicks = builder.defineInteger("dryTicks", 200, 1, MAXIMUM_TICKS,
                    "Ticks a furnace takes to dry cooked, roasted or baked food, or to burn dried food.");
            smokerDryTicks = builder.defineInteger("smokerDryTicks", 100, 1, MAXIMUM_TICKS, "Ticks a smoker takes to bake cooked food, dry roasted or baked food, or burn dried food.");
            toastTicks = builder.defineInteger("toastTicks", 300, 1, MAXIMUM_TICKS,
                    "Ticks a campfire takes to roast cooked food, dry roasted or baked food, or burn dried food.");
            rawFurnaceTicks = builder.defineInteger("rawFurnaceTicks", 200, 1, MAXIMUM_TICKS,
                    "Ticks a furnace takes to cook Food's new raw foods (tropical fish, rotten flesh).");
            rawSmokerTicks = builder.defineInteger("rawSmokerTicks", 100, 1, MAXIMUM_TICKS, "Ticks a smoker takes for the same.");
            rawCampfireTicks = builder.defineInteger("rawCampfireTicks", 600, 1, MAXIMUM_TICKS,
                    "Ticks a campfire takes for the same, and to fry an egg.");
        }
    }

    public static final class StyleValues {
        public final ConfigValue<Integer> hungerBonus;
        public final ConfigValue<Double> saturationMultiplier;
        public final ConfigValue<Integer> eatTicks;

        private StyleValues(ConfigSpecBuilder builder, String styleName, String comment, int defaultHungerBonus,
                double defaultSaturationMultiplier, int defaultEatTicks) {
            builder.pushSection(styleName, comment);
            hungerBonus = builder.defineInteger("hungerBonus", defaultHungerBonus, -MAXIMUM_HUNGER, MAXIMUM_HUNGER,
                    "Hunger restored on top of the base food's.");
            saturationMultiplier = builder.defineDouble("saturationMultiplier", defaultSaturationMultiplier, 0.0, MAXIMUM_MULTIPLIER,
                    "Saturation, times the base food's.");
            eatTicks = builder.defineInteger("eatTicks", defaultEatTicks, 1, MAXIMUM_EAT_TICKS, "Ticks to eat it (vanilla food takes 32).");
            builder.popSection();
        }
    }

    public static final class BurntFoodSettings {
        public final ConfigValue<Integer> burnTicks;
        public final ConfigValue<Double> compostChance;

        private BurntFoodSettings(ConfigSpecBuilder builder) {
            burnTicks = builder.defineInteger("burnTicks", 400, 0, MAXIMUM_TICKS, "Ticks Burnt Food burns as furnace fuel.");
            compostChance = builder.defineDouble("compostChance", 0.3, 0.0, 1.0, "Chance Burnt Food raises a composter's level.");
        }
    }

    public static final class MushSettings {
        public final ConfigValue<Double> compostChance;

        private MushSettings(ConfigSpecBuilder builder) {
            compostChance = builder.defineDouble("compostChance", 0.65, 0.0, 1.0, "Chance Mush raises a composter's level.");
        }
    }

    public static final class CounterSettings {
        public final ConfigValue<Integer> dayInAndDayOutEats;
        public final ConfigValue<Integer> tasteTesterFoods;
        public final ConfigValue<Integer> roundAndRoundTurns;
        public final ConfigValue<Integer> burntFoodsMade;
        public final ConfigValue<Integer> mushyGlobsMade;
        public final ConfigValue<Integer> slabExplosionsCaught;

        private CounterSettings(ConfigSpecBuilder builder) {
            dayInAndDayOutEats = builder.defineInteger("dayInAndDayOutEats", 100, 1, 100000,
                    "Times one boiled or toasted food must be eaten for Day in and Day out.");
            tasteTesterFoods = builder.defineInteger("tasteTesterFoods", 25, 1, 1000, "Different styled foods to eat for Taste Tester.");
            roundAndRoundTurns = builder.defineInteger("roundAndRoundTurns", 20, 1, 100000, "Spit turns for Round and Round.");
            burntFoodsMade = builder.defineInteger("burntFoodsMade", 100, 1, 100000, "Burnt Scraps to make for He could be me! He could be you!");
            mushyGlobsMade = builder.defineInteger("mushyGlobsMade", 100, 1, 100000, "Mushy Globs to make for Interesting Diet???");
            slabExplosionsCaught = builder.defineInteger("slabExplosionsCaught", 5, 1, 1000, "Cooking Slab explosions to be caught in for Hell's Kitchen.");
        }
    }
}
