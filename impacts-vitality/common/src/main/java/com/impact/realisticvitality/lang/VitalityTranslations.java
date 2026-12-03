package com.impact.realisticvitality.lang;

import com.impact.lib.advancement.ImpactsAdvancementBuilder;
import com.impact.lib.registry.CreativeTabs;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.advancement.VitalityAdvancements;
import com.impact.realisticvitality.thirst.WaterContainer;
import com.impact.realisticvitality.thirst.WaterPurity;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Vitality's translation keys and their English text. Data generation writes {@link #ENGLISH} to en_us.json. */
public final class VitalityTranslations {
    /** Minecraft names a tab after its root; this key is for tools that list tabs by mod. */
    public static final String ADVANCEMENT_TAB = "advancements." + VitalityMod.MOD_ID + ".tab";
    public static final String CREATIVE_TAB = CreativeTabs.titleKey(VitalityMod.MOD_ID);
    private static final String ITEM_KEY_PREFIX = "item." + VitalityMod.MOD_ID + ".";
    private static final String BLOCK_KEY_PREFIX = "block." + VitalityMod.MOD_ID + ".";
    private static final String GRADE_KEY_PREFIX = "water." + VitalityMod.MOD_ID + ".";
    private static final String GRADE_WORD_KEY_PREFIX = "tooltip." + VitalityMod.MOD_ID + ".grade.";
    public static final String CONTAINER_EMPTY = "tooltip.impactsvitality.container.empty";
    public static final String CONTAINER_DRINKS = "tooltip.impactsvitality.container.drinks";
    public static final String CONTAINER_REFILLS = "tooltip.impactsvitality.container.refills";
    public static final String WATER_GRADE = "tooltip.impactsvitality.water.grade";
    public static final String PACK_WORN_ON_BACK = "tooltip.impactsvitality.hydration_pack.back";
    public static final String PACK_WORN_ON_CHEST = "tooltip.impactsvitality.hydration_pack.chest";
    public static final String SIP_PACK_KEY = "key.impactsvitality.sip_pack";
    public static final String KEY_CATEGORY = "key.categories.impactsvitality";
    public static final String STRAW_HAT_TOOLTIP = "tooltip.impactsvitality.straw_hat";
    public static final String BOTTLED_AIR_TOOLTIP = "tooltip.impactsvitality.bottled_air";
    public static final String PRESSURE_GAUGE_TOOLTIP = "tooltip.impactsvitality.pressure_gauge";
    public static final String HOW_TO_WORK_TITLE = "tooltip.impactsvitality.how_to.work";
    public static final String HOW_TO_TAKE_TITLE = "tooltip.impactsvitality.how_to.take";
    public static final String RAIN_BARREL_WORK = "tooltip.impactsvitality.rain_barrel.work";
    public static final String RAIN_BARREL_TAKE = "tooltip.impactsvitality.rain_barrel.take";
    public static final String TANK_PRESSURE = "tooltip.impactsvitality.tank.pressure";
    public static final String TANK_OVER_RATED = "tooltip.impactsvitality.tank.over_rated";
    public static final String TANK_NEEDS_RESPIRATOR = "tooltip.impactsvitality.tank.needs_respirator";
    public static final String HAND_PUMP_TITLE = "tooltip.impactsvitality.hand_air_pump.title";
    public static final String HAND_PUMP_HOW_TO = "tooltip.impactsvitality.hand_air_pump.how_to";
    public static final String LOOSE_AIR_TANK_HINT = "tooltip.impactsvitality.loose_air_tank";
    public static final String RETIRED_TOOLTIP = "tooltip.impactsvitality.retired";
    private static final String JEI_INFO_PREFIX = "jei.impactsvitality.info.";
    /** JEI info pages, by page name. Each page is a translation key under jei.impactsvitality.info. */
    public static final Map<String, String> JEI_PAGES = Map.ofEntries(
            Map.entry("water", "Water bottles carry Thirst Was Taken 2's purity. Water taken where dirt, sand or gravel runs into it is Filthy: worse than Dirty, and likelier to make you throw up. Rainwater is Decent: safe, but less quenching than Clean."),
            Map.entry("containers", "Use a container on water to fill it, use it to drink, and sneak-use it to pour one over yourself. Water bottles in a crafting grid with it pour in. Mixing waters makes it as bad as the worst."),
            Map.entry("wooden_cup", "Set a filled Wooden Cup on a campfire to purify it."),
            Map.entry("tidebound_canteen", "Fills itself with Pure water, faster in rain or water."),
            Map.entry("hydration_pack", "Wear it on your back or in the chest slot and press the Sip key to drink."),
            Map.entry("rain_barrel", "Collects a drink of Decent water for every minute of rain on it, up to 16."),
            Map.entry("cloth_mask", "Breathing equipment for Thin Air's thin air."),
            Map.entry("rebreather", "Heavy breathing equipment: works in any bad air. Takes an Air Tank's hose."),
            Map.entry("netherite_rebreather", "A Rebreather that lasts far longer and survives lava."),
            Map.entry("bottled_air", "Use a glass bottle in good air to bottle it. Breathe it in for a full breath."),
            Map.entry("air_tank", "With a Rebreather or Thin Air's Respirator on, it supplies air underwater and in bad air. Carry it anywhere or wear it on your back. It refills in good air."),
            Map.entry("hand_air_pump", "Hold an Air Tank in your off hand and hold right-click with the pump, in good air."),
            Map.entry("air_compressor", "Use a tank on it, then any furnace fuel. Fills it fast, even in bad air."),
            Map.entry("pressure_gauge", "Carry it, or wear it as a charm, to see your fullest tank's pressure by the hotbar."),
            Map.entry("straw_hat", "Keeps the sun off: a Cold Sweat heat insulator."));
    private static final Map<String, String> ITEM_NAMES = Map.ofEntries(
            Map.entry("straw_hat", "Straw Hat"),
            Map.entry("cloth_mask", "Cloth Mask"),
            Map.entry("rebreather", "Rebreather"),
            Map.entry("netherite_rebreather", "Netherite Rebreather"),
            Map.entry("air_tank", "Air Tank"),
            Map.entry("shulker_air_tank", "Shulker Air Tank"),
            Map.entry("bottled_air", "Bottled Air"),
            Map.entry("loose_air_tank", "Loose Air Tank"),
            Map.entry("hand_air_pump", "Hand Air Pump"),
            Map.entry("pressure_gauge", "Pressure Gauge"));
    private static final Map<String, String> RETIRED_NAMES = Map.ofEntries(
            Map.entry("filthy_water", "Filthy Water"),
            Map.entry("dirty_water", "Dirty Water"),
            Map.entry("unclean_water", "Unclean Water"),
            Map.entry("decent_water", "Decent Water"),
            Map.entry("clean_water", "Clean Water"),
            Map.entry("salt_water", "Salt Water"),
            Map.entry("purified_water", "Pure Water"),
            Map.entry("cold_water", "Cold Water"),
            Map.entry("waterskin", "Waterskin"),
            Map.entry("canteen", "Canteen"),
            Map.entry("insulated_flask", "Insulated Flask"),
            Map.entry("water_filter", "Water Filter"),
            Map.entry("copper_still", "Copper Still"),
            Map.entry("charcoal_filter", "Charcoal Filter"),
            Map.entry("respirator", "Respirator"),
            Map.entry("air_bladder", "Air Bladder"),
            Map.entry("thermometer", "Thermometer"),
            Map.entry("sewing_table", "Sewing Table"),
            Map.entry("fur_hood", "Fur Hood"),
            Map.entry("fur_coat", "Fur Coat"),
            Map.entry("fur_trousers", "Fur Trousers"),
            Map.entry("fur_boots", "Fur Boots"),
            Map.entry("linen_wrap", "Linen Wrap"),
            Map.entry("linen_shirt", "Linen Shirt"),
            Map.entry("linen_trousers", "Linen Trousers"),
            Map.entry("sandals", "Sandals"));
    private static final Map<WaterContainer, String> CONTAINER_NAMES = new EnumMap<>(Map.of(
            WaterContainer.WOODEN_CUP, "Wooden Cup",
            WaterContainer.TIDEBOUND_CANTEEN, "Tidebound Canteen",
            WaterContainer.HYDRATION_PACK, "Hydration Pack"));
    private static final Map<WaterPurity, String> GRADE_NAMES = new EnumMap<>(Map.of(
            WaterPurity.FILTHY, "Filthy Water",
            WaterPurity.DIRTY, "Dirty Water",
            WaterPurity.UNCLEAN, "Unclean Water",
            WaterPurity.DECENT, "Decent Water",
            WaterPurity.CLEAN, "Clean Water",
            WaterPurity.SALT, "Salt Water",
            WaterPurity.PURIFIED, "Pure Water"));
    private static final Map<ResourceLocation, String[]> ADVANCEMENT_TEXTS = Map.ofEntries(
            Map.entry(VitalityAdvancements.STAY_HYDRATED, new String[] {"Stay Hydrated", "Drink any water"}),
            Map.entry(VitalityAdvancements.SOMETHING_IN_THE_WATER, new String[] {"Something in the Water", "Throw up from dirty water"}),
            Map.entry(VitalityAdvancements.WORTH_ITS_SALT, new String[] {"Worth Its Salt", "Drink salt water"}),
            Map.entry(VitalityAdvancements.CLEAN_LIVING, new String[] {"Clean Living", "Drink Pure Water"}),
            Map.entry(VitalityAdvancements.SKIN_IN_THE_GAME, new String[] {"Skin in the Game", "Get a Hydration Pack"}),
            Map.entry(VitalityAdvancements.WELL_WATERED, new String[] {"Well Watered", "Drink 500 times"}),
            Map.entry(VitalityAdvancements.HAT_TRICK, new String[] {"Hat Trick", "Wear a Straw Hat in a desert at noon"}),
            Map.entry(VitalityAdvancements.BREATHTAKING, new String[] {"Breathtaking", "Breathe from an Air Tank"}),
            Map.entry(VitalityAdvancements.MASKED_UP, new String[] {"Masked Up", "Breathe from an Air Tank in the Nether"}),
            Map.entry(VitalityAdvancements.IT_FEELS_LIKE_NOTHING, new String[] {"It feels like… nothing", "Enter the End"}),
            Map.entry(VitalityAdvancements.INTO_THIN_AIR, new String[] {"Into Thin Air", "Breathe from an Air Tank in the End"}));

    public static final Map<String, String> ENGLISH = buildEnglish();

    private VitalityTranslations() {
    }

    public static String jeiInfo(String page) {
        return JEI_INFO_PREFIX + page;
    }

    public static String gradeName(WaterPurity grade) {
        return GRADE_KEY_PREFIX + grade.serializedName;
    }

    /** The grade's word alone ("Filthy"), for the quality line on water's tooltip. */
    public static String gradeWord(WaterPurity grade) {
        return GRADE_WORD_KEY_PREFIX + grade.serializedName;
    }

    private static Map<String, String> buildEnglish() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put(ADVANCEMENT_TAB, "Realistic Vitality");
        ADVANCEMENT_TEXTS.forEach((advancementId, titleAndDescription) -> {
            english.put(ImpactsAdvancementBuilder.titleKey(advancementId), titleAndDescription[0]);
            english.put(ImpactsAdvancementBuilder.descriptionKey(advancementId), titleAndDescription[1]);
        });
        english.put(CREATIVE_TAB, "Impact's Realistic Vitality");
        GRADE_NAMES.forEach((grade, name) -> english.put(gradeName(grade), name));
        GRADE_NAMES.forEach((grade, name) -> english.put(gradeWord(grade), name.replace(" Water", "")));
        CONTAINER_NAMES.forEach((container, name) -> english.put(ITEM_KEY_PREFIX + container.itemPath, name));
        ITEM_NAMES.forEach((path, name) -> english.put(ITEM_KEY_PREFIX + path, name));
        RETIRED_NAMES.forEach((path, name) -> english.put(ITEM_KEY_PREFIX + path, name));
        english.put(BLOCK_KEY_PREFIX + "rain_barrel", "Rain Barrel");
        english.put(BLOCK_KEY_PREFIX + "air_compressor", "Air Compressor");
        english.put(WATER_GRADE, "%s");
        english.put(HOW_TO_WORK_TITLE, "How it works:");
        english.put(HOW_TO_TAKE_TITLE, "Taking water:");
        english.put(RAIN_BARREL_WORK, "Rain fills it under open sky. Rainwater is Decent.");
        english.put(RAIN_BARREL_TAKE, "Right-click with an empty bottle or container.");
        english.put(CONTAINER_EMPTY, "Empty (holds %s drinks)");
        english.put(CONTAINER_DRINKS, "%s/%s drinks of %s");
        english.put(CONTAINER_REFILLS, "Refills itself, faster in rain or water");
        english.put(PACK_WORN_ON_BACK, "Wear it on your back and sip with %s");
        english.put(PACK_WORN_ON_CHEST, "Wear it in the chest slot and sip with %s");
        english.put(SIP_PACK_KEY, "Sip from Hydration Pack");
        english.put(KEY_CATEGORY, "Impact's Realistic Vitality");
        english.put(STRAW_HAT_TOOLTIP, "Keeps the sun off");
        english.put(BOTTLED_AIR_TOOLTIP, "A full breath");
        english.put(PRESSURE_GAUGE_TOOLTIP, "Shows your fullest tank's pressure");
        english.put(TANK_PRESSURE, "%s / %s PSI");
        english.put(TANK_OVER_RATED, "Over its rating: it could burst");
        english.put(TANK_NEEDS_RESPIRATOR, "Needs a Rebreather or Respirator on");
        english.put(HAND_PUMP_TITLE, "Pumping:");
        english.put(HAND_PUMP_HOW_TO, "Air Tank in the off hand, hold right-click, in good air.");
        english.put(LOOSE_AIR_TANK_HINT, "Hammer it with a pebble or Iron Hammer in the other hand");
        english.put(RETIRED_TOOLTIP, "No longer made: turns into its replacement when carried");
        JEI_PAGES.forEach((page, text) -> english.put(jeiInfo(page), text));
        return Collections.unmodifiableMap(english);
    }
}
