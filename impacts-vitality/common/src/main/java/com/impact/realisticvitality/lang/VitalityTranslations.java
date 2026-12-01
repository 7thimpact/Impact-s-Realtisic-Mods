package com.impact.realisticvitality.lang;

import com.impact.lib.advancement.ImpactsAdvancementBuilder;
import com.impact.lib.registry.CreativeTabs;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.advancement.VitalityAdvancements;
import com.impact.realisticvitality.item.WeatherClothing;
import com.impact.realisticvitality.registry.VitalityDamageTypes;
import com.impact.realisticvitality.registry.VitalitySounds;
import com.impact.realisticvitality.temperature.ArmorLining;
import com.impact.realisticvitality.thirst.BottledWater;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Vitality's translation keys and their English text. Data generation writes {@link #ENGLISH} to en_us.json. */
public final class VitalityTranslations {
    /** Minecraft names a tab after its root; this key is for tools that list tabs by mod. */
    public static final String ADVANCEMENT_TAB = "advancements." + VitalityMod.MOD_ID + ".tab";

    public static final String PARCHED = "effect." + VitalityMod.MOD_ID + ".parched";
    public static final String CREATIVE_TAB = CreativeTabs.titleKey(VitalityMod.MOD_ID);
    private static final String ITEM_KEY_PREFIX = "item." + VitalityMod.MOD_ID + ".";
    private static final String BLOCK_KEY_PREFIX = "block." + VitalityMod.MOD_ID + ".";
    public static final String CONTAINER_EMPTY = "tooltip.impactsvitality.container.empty";
    public static final String CONTAINER_DRINKS = "tooltip.impactsvitality.container.drinks";
    public static final String CONTAINER_SOUP = "tooltip.impactsvitality.container.soup";
    public static final String CONTAINER_KEEPS_TEMPERATURE = "tooltip.impactsvitality.container.keeps_temperature";
    public static final String CONTAINER_REFILLS = "tooltip.impactsvitality.container.refills";
    public static final String PACK_WORN_ON_BACK = "tooltip.impactsvitality.hydration_pack.back";
    public static final String PACK_WORN_ON_CHEST = "tooltip.impactsvitality.hydration_pack.chest";
    public static final String SIP_PACK_KEY = "key.impactsvitality.sip_pack";
    public static final String KEY_CATEGORY = "key.categories.impactsvitality";
    public static final String TOO_HOT_TO_EAT = "message.impactsvitality.too_hot_to_eat";
    private static final String LINING_TOOLTIP_PREFIX = "tooltip.impactsvitality.lining.";
    private static final String WATER_TOOLTIP_PREFIX = "tooltip.impactsvitality.water.";
    public static final String CHARCOAL_FILTER_TOOLTIP = "tooltip.impactsvitality.charcoal_filter";
    public static final String STRAW_HAT_TOOLTIP = "tooltip.impactsvitality.straw_hat";
    public static final String THERMOMETER_TOOLTIP = "tooltip.impactsvitality.thermometer";
    public static final String THERMOMETER_CHARM_TOOLTIP = "tooltip.impactsvitality.thermometer_charm";
    public static final String THIRST_VALUE_TOOLTIP = "tooltip.impactsvitality.thirst_value";
    public static final String THIRST_AND_HYDRATION_TOOLTIP = "tooltip.impactsvitality.thirst_and_hydration";
    public static final String WARMS_TOOLTIP = "tooltip.impactsvitality.warms";
    public static final String COOLS_TOOLTIP = "tooltip.impactsvitality.cools";
    public static final String WARMTH_TOOLTIP = "tooltip.impactsvitality.warmth";
    public static final String COOLING_TOOLTIP = "tooltip.impactsvitality.cooling";
    public static final String BOTTLED_AIR_TOOLTIP = "tooltip.impactsvitality.bottled_air";
    public static final String FROZEN_SOLID = "message.impactsvitality.frozen_solid";
    public static final String HOW_TO_FILL_TITLE = "tooltip.impactsvitality.how_to.fill";
    public static final String HOW_TO_WORK_TITLE = "tooltip.impactsvitality.how_to.work";
    public static final String HOW_TO_TAKE_TITLE = "tooltip.impactsvitality.how_to.take";
    public static final String WATER_FILTER_FILL = "tooltip.impactsvitality.water_filter.fill";
    public static final String WATER_FILTER_WORK = "tooltip.impactsvitality.water_filter.work";
    public static final String WATER_FILTER_TAKE = "tooltip.impactsvitality.water_filter.take";
    public static final String COPPER_STILL_FILL = "tooltip.impactsvitality.copper_still.fill";
    public static final String COPPER_STILL_WORK = "tooltip.impactsvitality.copper_still.work";
    public static final String COPPER_STILL_TAKE = "tooltip.impactsvitality.copper_still.take";
    public static final String RAIN_BARREL_WORK = "tooltip.impactsvitality.rain_barrel.work";
    public static final String RAIN_BARREL_TAKE = "tooltip.impactsvitality.rain_barrel.take";
    private static final String SUBTITLE_PREFIX = "subtitles.impactsvitality.";
    private static final String JEI_INFO_PREFIX = "jei.impactsvitality.info.";
    private static final Map<BottledWater, String> WATER_TOOLTIPS = new EnumMap<>(Map.of(
            BottledWater.FILTHY, "Full of soot. Run it through a Water Filter before boiling",
            BottledWater.DIRTY, "Sooty. Run it through a Water Filter before boiling",
            BottledWater.UNCLEAN, "May make you Parched. Boil it to make it clean",
            BottledWater.DECENT, "Rainwater: almost safe. Boil it to make it clean",
            BottledWater.CLEAN, "Safe to drink",
            BottledWater.SALT, "Makes thirst worse. Boil it to make it clean",
            BottledWater.PURIFIED, "Distilled and safe to drink. Brews like a water bottle",
            BottledWater.COLD, "Turns into cold Pure Water"));
    private static final Map<String, String> SUBTITLES = Map.of(
            VitalitySounds.PANT, "Player pants",
            VitalitySounds.SHIVER, "Player shivers",
            VitalitySounds.COUGH, "Player coughs");
    /** JEI info pages, by page name. Each page is a translation key under jei.impactsvitality.info. */
    public static final Map<String, String> JEI_PAGES = Map.ofEntries(
            Map.entry("water", "Every bottle of water picks up its purity when it's filled. Water from oceans and beaches is salty; water anywhere else is unclean, unless it comes from a boiling pot. Smelt, smoke or campfire any water bottle to purify it."),
            Map.entry("sipping", "With an empty hand, sneak-use water to take a sip: 1 thirst of unclean water."),
            Map.entry("containers", "Use a container on water to fill it, use it to drink one drink, and sneak-use it to pour one over yourself and cool off. Put water bottles in a crafting grid with it to pour them in. Mixing waters makes it as bad as the worst."),
            Map.entry("wooden_cup", "Set a filled Wooden Cup on a campfire to purify its water."),
            Map.entry("insulated_flask", "Keeps Cold Water cold. Pour bowls of soup into it in a crafting grid to keep them warm."),
            Map.entry("tidebound_canteen", "Fills itself with purified water, faster in rain or water."),
            Map.entry("hydration_pack", "Wear it on your back (or in the chest slot) and press the Sip key to drink without holding it."),
            Map.entry("rain_barrel", "Collects a drink of clean water for every minute of rain falling on it, up to 16."),
            Map.entry("water_filter", "Pour in unclean or salt water and put a Charcoal Filter in it: it drips out purified water. Sneak-use with an empty hand to take the filter out."),
            Map.entry("copper_still", "With a heat source under it, purifies water from buckets and bottles, a bucket a minute. Hoppers feed it water and glass bottles from above and take the purified water from below."),
            Map.entry("charcoal_filter", "Fits a Respirator or Rebreather (in a crafting grid) and the Water Filter. Smoke and filtering wear it down."),
            Map.entry("cloth_mask", "Use it on water to dampen it: a damp mask halves smoke for 2 minutes."),
            Map.entry("respirator", "With a Charcoal Filter fitted, smoky air counts as good air. Wearing it lets an Air Tank supply you."),
            Map.entry("netherite_rebreather", "Smoke never affects you, and it needs no filter."),
            Map.entry("air_bladder", "Use it in good air to fill it, then in thin air to get back 4 bubbles. 3 uses per fill."),
            Map.entry("bottled_air", "Use a glass bottle in good air to bottle it. Breathe it in for 5 bubbles."),
            Map.entry("air_tank", "Carried anywhere (or on your back) with a Respirator on, it supplies air in thin air. It refills in good air."),
            Map.entry("air_compressor", "Use a tank on it, then any furnace fuel: it fills the tank in 5 seconds, even in thin air."),
            Map.entry("thermometer", "Carry it anywhere in your inventory to see the temperature under the gauge."),
            Map.entry("straw_hat", "Shade: in the sun it widens the hot side of your comfortable range."),
            Map.entry("sewing_table", "Sews a lining into armor: armor, then 3 wool, 4 rabbit hide or 3 leather, then string. Shears in the lining slot cut a lining out."),
            Map.entry("fur_clothing", "The Fur Hood, Coat, Trousers and Boots keep you much warmer than leather. The hood also fits a Curios head slot."),
            Map.entry("linen_clothing", "The Linen Wrap, Shirt, Trousers and Sandals keep you much cooler than chainmail. The wrap also fits a Curios head slot."),
            Map.entry("linings", "Sew a lining into any armor at a Sewing Table, or at an anvil (with Impact's Realistic Crafting, in a crafting grid with Twine and the Bone Needle instead): 3 wool for warmth, 4 rabbit hide for more warmth, or 3 leather to stay cool. The armor keeps its enchantments and damage."));
    public static final String MASK_DAMP = "tooltip.impactsvitality.mask.damp";
    public static final String MASK_DRY = "tooltip.impactsvitality.mask.dry";
    public static final String MASK_FILTER = "tooltip.impactsvitality.mask.filter";
    public static final String MASK_SCRUBS = "tooltip.impactsvitality.mask.scrubs";
    public static final String MASK_DIRTY = "tooltip.impactsvitality.mask.dirty";
    public static final String TANK_PRESSURE = "tooltip.impactsvitality.tank.pressure";
    public static final String HAND_PUMP_TITLE = "tooltip.impactsvitality.hand_air_pump.title";
    public static final String HAND_PUMP_HOW_TO = "tooltip.impactsvitality.hand_air_pump.how_to";
    public static final String BLADDER_NEEDS_PUMP = "message.impactsvitality.bladder_needs_pump";
    public static final String TANK_OVER_RATED = "tooltip.impactsvitality.tank.over_rated";
    public static final String MASK_NO_FILTER = "tooltip.impactsvitality.mask.no_filter";
    public static final String TANK_NEEDS_RESPIRATOR = "tooltip.impactsvitality.tank.needs_respirator";
    public static final String LOOSE_AIR_TANK_HINT = "tooltip.impactsvitality.loose_air_tank";
    public static final String BLADDER_USES = "tooltip.impactsvitality.air_bladder.uses";
    public static final String SEWING_TABLE_TITLE = "container.impactsvitality.sewing_table";
    public static final String SEWING_WARMTH = "container.impactsvitality.sewing_table.warmth";
    public static final String SEWING_COOLING = "container.impactsvitality.sewing_table.cooling";
    public static final String SEWING_HINT = "container.impactsvitality.sewing_table.hint";
    public static final String SEWING_IN_TITLE = "tooltip.impactsvitality.sewing_table.in_title";
    public static final String SEWING_IN_HOW_TO = "tooltip.impactsvitality.sewing_table.in";
    public static final String SEWING_OUT_TITLE = "tooltip.impactsvitality.sewing_table.out_title";
    public static final String SEWING_OUT_HOW_TO = "tooltip.impactsvitality.sewing_table.out";
    private static final Map<WeatherClothing, String> CLOTHING_NAMES = new EnumMap<>(Map.of(
            WeatherClothing.FUR_HOOD, "Fur Hood",
            WeatherClothing.FUR_COAT, "Fur Coat",
            WeatherClothing.FUR_TROUSERS, "Fur Trousers",
            WeatherClothing.FUR_BOOTS, "Fur Boots",
            WeatherClothing.LINEN_WRAP, "Linen Wrap",
            WeatherClothing.LINEN_SHIRT, "Linen Shirt",
            WeatherClothing.LINEN_TROUSERS, "Linen Trousers",
            WeatherClothing.SANDALS, "Sandals"));
    private static final Map<String, String> BREATHING_ITEM_NAMES = Map.of(
            "cloth_mask", "Cloth Mask",
            "respirator", "Respirator",
            "rebreather", "Rebreather",
            "netherite_rebreather", "Netherite Rebreather",
            "air_tank", "Air Tank",
            "shulker_air_tank", "Shulker Air Tank",
            "air_bladder", "Air Bladder",
            "bottled_air", "Bottled Air",
            "loose_air_tank", "Loose Air Tank");
    private static final Map<ArmorLining, String> LINING_NAMES = new EnumMap<>(Map.of(
            ArmorLining.WOOL, "Wool Lining: warmer",
            ArmorLining.FUR, "Fur Lining: much warmer",
            ArmorLining.LEATHER, "Leather Lining: cooler"));
    private static final Map<WaterContainer, String> CONTAINER_NAMES = new EnumMap<>(Map.of(
            WaterContainer.WOODEN_CUP, "Wooden Cup",
            WaterContainer.WATERSKIN, "Waterskin",
            WaterContainer.CANTEEN, "Canteen",
            WaterContainer.INSULATED_FLASK, "Insulated Flask",
            WaterContainer.TIDEBOUND_CANTEEN, "Tidebound Canteen",
            WaterContainer.HYDRATION_PACK, "Hydration Pack"));
    private static final Map<BottledWater, String> WATER_NAMES = new EnumMap<>(Map.of(
            BottledWater.FILTHY, "Filthy Water",
            BottledWater.DIRTY, "Dirty Water",
            BottledWater.UNCLEAN, "Unclean Water",
            BottledWater.DECENT, "Decent Water",
            BottledWater.CLEAN, "Clean Water",
            BottledWater.SALT, "Salt Water",
            BottledWater.PURIFIED, "Pure Water",
            BottledWater.COLD, "Cold Water"));
    private static final String DEATH_PREFIX = "death.attack.";
    private static final String WHILE_FIGHTING_SUFFIX = ".player";
    private static final Map<ResourceKey<DamageType>, String> DEATH_MESSAGES = Map.of(
            VitalityDamageTypes.DEHYDRATION, "%1$s died of thirst",
            VitalityDamageTypes.HEATSTROKE, "%1$s died of heatstroke",
            VitalityDamageTypes.THIN_AIR, "%1$s ran out of air on the mountaintop",
            VitalityDamageTypes.FUMES, "%1$s choked on lava fumes");
    private static final Map<ResourceKey<DamageType>, String> DEATH_WHILE_FIGHTING_MESSAGES = Map.of(
            VitalityDamageTypes.DEHYDRATION, "%1$s died of thirst while fighting %2$s",
            VitalityDamageTypes.HEATSTROKE, "%1$s died of heatstroke while fighting %2$s",
            VitalityDamageTypes.THIN_AIR, "%1$s ran out of air while fighting %2$s",
            VitalityDamageTypes.FUMES, "%1$s choked on lava fumes while fighting %2$s");

    private static final Map<ResourceLocation, String[]> ADVANCEMENT_TEXTS = Map.ofEntries(
            Map.entry(VitalityAdvancements.STAY_HYDRATED, new String[] {"Stay Hydrated", "Drink any water"}),
            Map.entry(VitalityAdvancements.SOMETHING_IN_THE_WATER, new String[] {"Something in the Water", "Get Parched from unclean water"}),
            Map.entry(VitalityAdvancements.WORTH_ITS_SALT, new String[] {"Worth Its Salt", "Drink salt water"}),
            Map.entry(VitalityAdvancements.CLEAN_LIVING, new String[] {"Clean Living", "Drink Purified Water"}),
            Map.entry(VitalityAdvancements.SKIN_IN_THE_GAME, new String[] {"Skin in the Game", "Craft a Waterskin"}),
            Map.entry(VitalityAdvancements.HALF_MEASURES, new String[] {"Half Measures", "Stop healing at the limit because hunger or thirst is low"}),
            Map.entry(VitalityAdvancements.WELL_WATERED, new String[] {"Well Watered", "Drink 500 times"}),
            Map.entry(VitalityAdvancements.COLD_FEET, new String[] {"Cold Feet", "Become Cold"}),
            Map.entry(VitalityAdvancements.ALBERT_AND_EINSTEIN, new String[] {"Albert and Einstein", "Catch on fire while Cold"}),
            Map.entry(VitalityAdvancements.BUNDLE_UP, new String[] {"Bundle Up", "Wear 4 armor pieces with Wool or Fur Linings"}),
            Map.entry(VitalityAdvancements.TAKING_THE_TEMPERATURE, new String[] {"Taking the Temperature", "Craft a Thermometer"}),
            Map.entry(VitalityAdvancements.DRY_SPELL, new String[] {"Dry Spell", "Try to eat something dry while Hot"}),
            Map.entry(VitalityAdvancements.SO_HOT, new String[] {"It's getting hot in here! (so hot!)", "Reach Overheating, the dangerous end of hot"}),
            Map.entry(VitalityAdvancements.HAT_TRICK, new String[] {"Hat Trick", "Wear a Straw Hat in a desert at noon"}),
            Map.entry(VitalityAdvancements.BREATHTAKING, new String[] {"Breathtaking", "Lose air to thin air on a mountain"}),
            Map.entry(VitalityAdvancements.IS_IT_WORTH_IT, new String[] {"Is it worth it?",
                    "Go down near bedrock with no air support: no mask, Air Tank, Bottled Air or breathing effect"}),
            Map.entry(VitalityAdvancements.UP_IN_SMOKE, new String[] {"Up in Smoke", "Lose air to lava fumes"}),
            Map.entry(VitalityAdvancements.MASKED_UP, new String[] {"Masked Up", "Wear a Respirator with a filter in the Nether"}),
            Map.entry(VitalityAdvancements.IT_FEELS_LIKE_NOTHING, new String[] {"It feels like… nothing", "Enter the End"}),
            Map.entry(VitalityAdvancements.INTO_THIN_AIR, new String[] {"Into Thin Air", "Use an Air Tank in the End"}),
            Map.entry(VitalityAdvancements.PEAK_CONDITION, new String[] {"Peak Condition",
                    "Stand above Y 300 with full thirst, full air and a Comfortable body temperature"}),
            Map.entry(VitalityAdvancements.IN_BALANCE, new String[] {"In Balance",
                    "Spend a whole day with thirst above 3 droplets, air never empty, and never Cold or Hot"}));

    public static final Map<String, String> ENGLISH = buildEnglish();

    private VitalityTranslations() {
    }

    public static String waterTooltip(BottledWater water) {
        return WATER_TOOLTIP_PREFIX + water.itemPath;
    }

    public static String subtitle(String soundPath) {
        return SUBTITLE_PREFIX + soundPath;
    }

    public static String jeiInfo(String page) {
        return JEI_INFO_PREFIX + page;
    }

    public static String liningTooltip(ArmorLining lining) {
        return LINING_TOOLTIP_PREFIX + lining.serializedName;
    }

    public static String itemName(BottledWater water) {
        return ITEM_KEY_PREFIX + water.itemPath;
    }

    private static Map<String, String> buildEnglish() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put(ADVANCEMENT_TAB, "Realistic Vitality");
        ADVANCEMENT_TEXTS.forEach((advancementId, titleAndDescription) -> {
            english.put(ImpactsAdvancementBuilder.titleKey(advancementId), titleAndDescription[0]);
            english.put(ImpactsAdvancementBuilder.descriptionKey(advancementId), titleAndDescription[1]);
        });
        english.put(PARCHED, "Parched");
        english.put(CREATIVE_TAB, "Impact's Realistic Vitality");
        WATER_NAMES.forEach((water, name) -> english.put(itemName(water), name));
        english.put(FROZEN_SOLID, "It's frozen solid. Let it thaw first");
        english.put(HOW_TO_FILL_TITLE, "Filling:");
        english.put(HOW_TO_WORK_TITLE, "How it works:");
        english.put(HOW_TO_TAKE_TITLE, "Taking water:");
        english.put(WATER_FILTER_FILL, "Right-click with water (a bottle, bucket or container) to pour it in, and with a Charcoal Filter to fit one.");
        english.put(WATER_FILTER_WORK, "Water drips through the charcoal one drink at a time. The filter catches soot: Dirty and Filthy water come out Unclean (boil it after), any other water Clean. Each drink wears the filter.");
        english.put(WATER_FILTER_TAKE, "Right-click with an empty bottle or container.");
        english.put(COPPER_STILL_FILL, "Right-click with water, or put it in the water slot. It needs a heat source below (fire, a campfire or lava).");
        english.put(COPPER_STILL_WORK, "Boils the water and catches the steam: any water, even salt or Filthy, comes out Pure.");
        english.put(COPPER_STILL_TAKE, "Right-click with an empty bottle or container, or put glass bottles in its bottle slot.");
        english.put(RAIN_BARREL_WORK, "Under open sky, rain fills it a drink at a time. Rainwater is Decent: almost safe, safer boiled.");
        english.put(RAIN_BARREL_TAKE, "Right-click with an empty bottle or container.");
        CONTAINER_NAMES.forEach((container, name) -> english.put(ITEM_KEY_PREFIX + container.itemPath, name));
        english.put(ITEM_KEY_PREFIX + "charcoal_filter", "Charcoal Filter");
        english.put(BLOCK_KEY_PREFIX + "rain_barrel", "Rain Barrel");
        english.put(BLOCK_KEY_PREFIX + "water_filter", "Water Filter");
        english.put(BLOCK_KEY_PREFIX + "copper_still", "Copper Still");
        english.put(BLOCK_KEY_PREFIX + "air_compressor", "Air Compressor");
        english.put(CONTAINER_EMPTY, "Empty (holds %s drinks)");
        english.put(CONTAINER_DRINKS, "%s/%s drinks of %s");
        english.put(CONTAINER_SOUP, "Soup");
        english.put(CONTAINER_KEEPS_TEMPERATURE, "Keeps Cold Water cold and soups warm");
        english.put(CONTAINER_REFILLS, "Refills itself with purified water, faster in rain or water");
        english.put(PACK_WORN_ON_BACK, "Wear it on your back and sip with %s");
        english.put(PACK_WORN_ON_CHEST, "Wear it in the chest slot and sip with %s");
        english.put(SIP_PACK_KEY, "Sip from Hydration Pack");
        english.put(KEY_CATEGORY, "Impact's Realistic Vitality");
        english.put(TOO_HOT_TO_EAT, "Too hot to eat anything dry.");
        LINING_NAMES.forEach((lining, text) -> english.put(liningTooltip(lining), text));
        WATER_TOOLTIPS.forEach((water, text) -> english.put(waterTooltip(water), text));
        english.put(CHARCOAL_FILTER_TOOLTIP, "Fits a Respirator, Rebreather or Water Filter");
        english.put(STRAW_HAT_TOOLTIP, "Shade: cooler in the sun");
        english.put(THERMOMETER_TOOLTIP, "Carry it to see the temperature");
        english.put(THERMOMETER_CHARM_TOOLTIP, "Works from a charm slot too");
        english.put(THIRST_VALUE_TOOLTIP, "%s Thirst");
        english.put(THIRST_AND_HYDRATION_TOOLTIP, "%s Thirst, %s Hydration");
        english.put(WARMS_TOOLTIP, "Warms you up (%s)");
        english.put(COOLS_TOOLTIP, "Cools you down (%s)");
        english.put(WARMTH_TOOLTIP, "%s Warmth");
        english.put(COOLING_TOOLTIP, "%s Cooling");
        english.put(BOTTLED_AIR_TOOLTIP, "Breathe it in for 5 bubbles");
        SUBTITLES.forEach((soundPath, text) -> english.put(subtitle(soundPath), text));
        JEI_PAGES.forEach((page, text) -> english.put(jeiInfo(page), text));
        english.put(ITEM_KEY_PREFIX + "straw_hat", "Straw Hat");
        BREATHING_ITEM_NAMES.forEach((path, name) -> english.put(ITEM_KEY_PREFIX + path, name));
        english.put(MASK_DAMP, "Damp: halves smoke for %s more seconds");
        english.put(MASK_DRY, "Dry: use it on water to dampen it");
        english.put(MASK_FILTER, "Charcoal Filter: %s seconds of smoke left");
        english.put(MASK_SCRUBS, "Scrubs smoke itself, wearing as it does");
        english.put(MASK_DIRTY, "Dirty: blocks less smoke. Dampen it with Decent water or better to clean it");
        english.put(TANK_PRESSURE, "%s / %s PSI");
        english.put(HAND_PUMP_TITLE, "Pumping:");
        english.put(HAND_PUMP_HOW_TO, "Hold an Air Bladder in your off hand and hold right-click with the pump, in good air. Each stroke fills it a little.");
        english.put(BLADDER_NEEDS_PUMP, "Pump it full with a Hand Air Pump");
        english.put(ITEM_KEY_PREFIX + "hand_air_pump", "Hand Air Pump");
        english.put(TANK_OVER_RATED, "Over its rating: it could burst");
        english.put(MASK_NO_FILTER, "No filter: put a Charcoal Filter in it in a crafting grid");
        english.put(TANK_NEEDS_RESPIRATOR, "Supplies thin air while you wear a Respirator or Rebreather");
        english.put(LOOSE_AIR_TANK_HINT, "Hold it and hammer it with a pebble or Iron Hammer in the other hand");
        english.put(BLADDER_USES, "%s of %s breaths: fill it in good air, use it in thin air");
        english.put(ITEM_KEY_PREFIX + "thermometer", "Thermometer");
        CLOTHING_NAMES.forEach((piece, name) -> english.put(ITEM_KEY_PREFIX + piece.itemPath, name));
        english.put(BLOCK_KEY_PREFIX + "sewing_table", "Sewing Table");
        english.put(SEWING_TABLE_TITLE, "Sewing Table");
        english.put(SEWING_WARMTH, "Warmth %s \u2192 %s");
        english.put(SEWING_COOLING, "Cooling %s \u2192 %s");
        english.put(SEWING_HINT, "Armor, lining and thread");
        english.put(SEWING_IN_TITLE, "Sewing a lining in:");
        english.put(SEWING_IN_HOW_TO, "Put armor in the first slot, 3 wool (warmer), 4 rabbit hide (much warmer) or 3 leather (cooler) in the second, and string in the third. The screen shows the warmth and cooling before and after.");
        english.put(SEWING_OUT_TITLE, "Cutting a lining out:");
        english.put(SEWING_OUT_HOW_TO, "Put lined armor in the first slot and shears in the second.");
        for (ResourceKey<DamageType> damageType : VitalityDamageTypes.ALL) {
            String deathKey = DEATH_PREFIX + VitalityDamageTypes.messageId(damageType);
            english.put(deathKey, DEATH_MESSAGES.get(damageType));
            english.put(deathKey + WHILE_FIGHTING_SUFFIX, DEATH_WHILE_FIGHTING_MESSAGES.get(damageType));
        }
        return Collections.unmodifiableMap(english);
    }
}
