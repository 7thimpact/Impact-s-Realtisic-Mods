package com.impact.realisticfood.lang;

import com.impact.lib.advancement.ImpactsAdvancementBuilder;
import com.impact.lib.registry.CreativeTabs;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.advancement.FoodAdvancements;
import com.impact.realisticfood.boiling.RecipeVessel;
import com.impact.realisticfood.food.BakingIngredient;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodPiece;
import com.impact.realisticfood.food.FoodStyle;
import com.impact.realisticfood.item.HotPebbleItem;
import com.impact.realisticfood.item.KnifeMaterial;
import com.impact.realisticfood.registry.FoodSounds;
import com.impact.realisticfood.spoiling.Freshness;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Food's translation keys and their English text. Data generation writes {@link #ENGLISH} to en_us.json. */
public final class FoodTranslations {
    public static final String CREATIVE_TAB = CreativeTabs.titleKey(FoodMod.MOD_ID);
    public static final String CAMPFIRE_BUCKET = "block." + FoodMod.MOD_ID + ".campfire_bucket";
    public static final String STONE_BOILING_POT = "block." + FoodMod.MOD_ID + ".stone_boiling_pot";
    public static final String JEI_BOILING = "jei.impactsfood.boiling";
    public static final String JEI_SOUP = "jei.impactsfood.soup";
    public static final String JEI_SPIT_ROASTING = "jei.impactsfood.spit_roasting";
    public static final String JEI_SECONDS = "jei.impactsfood.seconds";
    public static final String JEI_POT_AND_TIME = "jei.impactsfood.pot_and_time";
    public static final String JEI_SOUP_DETAILS = "jei.impactsfood.soup_details";
    public static final String JEI_SPIT_TIMES = "jei.impactsfood.spit_times";
    public static final String JEI_STYLES_INFO = "jei.impactsfood.info.styles";
    public static final String JEI_SPIT_INFO = "jei.impactsfood.info.spit";
    public static final String JEI_CAMPFIRE_BUCKET_INFO = "jei.impactsfood.info.campfire_bucket";
    public static final String JEI_STONE_BOILING_INFO = "jei.impactsfood.info.stone_boiling";
    public static final String KNIFE_TOOLTIP = "tooltip.impactsfood.knife";
    public static final String WATER_BOWL_TOOLTIP = "tooltip.impactsfood.water_bowl";
    public static final String HINT_TITLE = "tooltip.impactsfood.hint.title";
    public static final String HINT_WHEAT = "tooltip.impactsfood.hint.wheat";
    public static final String HINT_POTATO = "tooltip.impactsfood.hint.potato";
    public static final String HINT_SLICES = "tooltip.impactsfood.hint.slices";
    public static final String HINT_BEETROOT = "tooltip.impactsfood.hint.beetroot";
    public static final String HINT_MEAT_CUTS = "tooltip.impactsfood.hint.meat_cuts";
    public static final String HINT_MEAT_PIECES = "tooltip.impactsfood.hint.meat_pieces";
    public static final String HINT_RABBIT = "tooltip.impactsfood.hint.rabbit";
    public static final String HINT_FISH = "tooltip.impactsfood.hint.fish";
    public static final String HINT_EGG = "tooltip.impactsfood.hint.egg";
    public static final String HINT_BONE = "tooltip.impactsfood.hint.bone";
    public static final String HINT_MUSHROOM = "tooltip.impactsfood.hint.mushroom";
    public static final String HINT_BOWL_SOUP = "tooltip.impactsfood.hint.bowl_soup";
    public static final String HINT_STYLES = "tooltip.impactsfood.hint.styles";
    public static final String ICE_BOWL_TOOLTIP = "tooltip.impactsfood.ice_bowl";
    public static final String ICE_CUBES_TOOLTIP = "tooltip.impactsfood.ice_cubes";
    public static final String EMPTY_BOWL_TOOLTIP = "tooltip.impactsfood.empty_bowl";
    public static final String SPIT_TOOLTIP = "tooltip.impactsfood.spit";
    public static final String PIECE_TOOLTIP = "tooltip.impactsfood.piece";
    public static final String SPOILS_IN_TOOLTIP = "tooltip.impactsfood.spoils_in";
    private static final Map<Freshness, String> FRESHNESS_NAMES = new EnumMap<>(Map.of(Freshness.FRESH, "Fresh", Freshness.STALE, "Stale",
            Freshness.SPOILING, "Spoiling", Freshness.SPOILED, "Spoiled"));
    private static final String SUBTITLE_PREFIX = "subtitles.impactsfood.";
    private static final String JEI_VESSEL_PREFIX = "jei.impactsfood.vessel.";
    private static final String JEI_STYLE_INFO_PREFIX = "jei.impactsfood.info.style.";
    /** Minecraft names a tab after its root; this key is for tools that list tabs by mod. */
    public static final String ADVANCEMENT_TAB = "advancements." + FoodMod.MOD_ID + ".tab";
    private static final String ITEM_KEY_PREFIX = "item." + FoodMod.MOD_ID + ".";

    private static final Map<KnifeMaterial, String> KNIFE_NAMES = new EnumMap<>(Map.of(
            KnifeMaterial.FLINT, "Flint Knife",
            KnifeMaterial.IRON, "Iron Knife"));
    private static final Map<FoodPiece, String> PIECE_NAMES = new EnumMap<>(Map.ofEntries(
            Map.entry(FoodPiece.RAW_BEEF_CUT, "Raw Beef Cut"),
            Map.entry(FoodPiece.RAW_PORK_CUT, "Raw Pork Cut"),
            Map.entry(FoodPiece.RAW_MUTTON_CUT, "Raw Mutton Cut"),
            Map.entry(FoodPiece.RAW_CHICKEN_PIECE, "Raw Chicken Piece"),
            Map.entry(FoodPiece.RAW_RABBIT_PIECE, "Raw Rabbit Piece"),
            Map.entry(FoodPiece.RAW_COD_FILLET, "Raw Cod Fillet"),
            Map.entry(FoodPiece.RAW_SALMON_FILLET, "Raw Salmon Fillet"),
            Map.entry(FoodPiece.COOKED_BEEF_CUT, "Cooked Beef Cut"),
            Map.entry(FoodPiece.COOKED_PORK_CUT, "Cooked Pork Cut"),
            Map.entry(FoodPiece.COOKED_MUTTON_CUT, "Cooked Mutton Cut"),
            Map.entry(FoodPiece.COOKED_CHICKEN_PIECE, "Cooked Chicken Piece"),
            Map.entry(FoodPiece.COOKED_RABBIT_PIECE, "Cooked Rabbit Piece"),
            Map.entry(FoodPiece.COOKED_COD_FILLET, "Cooked Cod Fillet"),
            Map.entry(FoodPiece.COOKED_SALMON_FILLET, "Cooked Salmon Fillet"),
            Map.entry(FoodPiece.POTATO_SLICES, "Potato Slices"),
            Map.entry(FoodPiece.FRIED_POTATO_SLICES, "Fried Potato Slices"),
            Map.entry(FoodPiece.CARROT_SLICES, "Carrot Slices")));

    public static final Map<String, String> ENGLISH = Collections.unmodifiableMap(english());

    private FoodTranslations() {
    }

    /** The subtitle key of one of Food's sounds, by its sound event path. */
    public static String subtitle(String soundPath) {
        return SUBTITLE_PREFIX + soundPath;
    }

    public static String jeiVessel(RecipeVessel vessel) {
        return JEI_VESSEL_PREFIX + vessel.jsonName;
    }

    public static String jeiStyleInfo(FoodStyle style) {
        return JEI_STYLE_INFO_PREFIX + style.prefix;
    }

    public static String itemKey(String itemPath) {
        return ITEM_KEY_PREFIX + itemPath;
    }

    private static void addTooltipsAndSubtitles(Map<String, String> translations) {
        translations.put(KNIFE_TOOLTIP, "Cuts raw food in any crafting grid");
        translations.put(SPIT_TOOLTIP, "Use on a lit campfire");
        translations.put(HotPebbleItem.TOOLTIP_KEY, "Hot enough to boil water, for now: it cools as it sits, faster in snow or water");
        translations.put(PIECE_TOOLTIP, "Cooks in half the time");
        translations.put(SPOILS_IN_TOOLTIP, "Spoils in %s days, %s hours");
        Arrays.stream(Freshness.values()).forEach(freshness -> translations.put(freshness.translationKey(), FRESHNESS_NAMES.get(freshness)));
        translations.put(subtitle(FoodSounds.POT_SIMMER), "Pot simmers");
        translations.put(subtitle(FoodSounds.POT_SPLASH), "Food splashes into a pot");
        translations.put(subtitle(FoodSounds.SOUP_LADLE), "Soup is ladled");
        translations.put(subtitle(FoodSounds.SPIT_SIZZLE), "Spit sizzles");
    }

    private static void addJei(Map<String, String> translations) {
        translations.put(JEI_BOILING, "Boiling");
        translations.put(JEI_SOUP, "Soups");
        translations.put(JEI_SPIT_ROASTING, "Spit Roasting");
        translations.put(JEI_SECONDS, "%s s");
        translations.put(JEI_POT_AND_TIME, "%s, %s");
        translations.put(JEI_SOUP_DETAILS, "%s bowls a set, %s");
        translations.put(JEI_SPIT_TIMES, "%s on a spit, %s turned");
        translations.put(jeiVessel(RecipeVessel.CAULDRON), "Cauldron");
        translations.put(jeiVessel(RecipeVessel.BUCKET), "Bucket");
        translations.put(jeiVessel(RecipeVessel.ANY), "Cauldron or bucket");
        translations.put(JEI_STYLES_INFO, "Food cooks in order: raw, then cooked or boiled, then toasted. Once food is cooked, a campfire "
                + "toasts it, a furnace dries it, and boiling softens it. Toasted and dried food burns with more dry heat; boiled food "
                + "can only be boiled again, into Mush.");
        translations.put(jeiStyleInfo(FoodStyle.DRIED), "Dried food (furnace or smoker) restores the same hunger with less saturation, and is "
                + "eaten twice as fast.");
        translations.put(jeiStyleInfo(FoodStyle.TOASTED), "Toasted food (campfire or spit) restores 1 more hunger and more saturation.");
        translations.put(jeiStyleInfo(FoodStyle.BOILED), "Boiled food (cauldron or campfire bucket) restores the same hunger with a little "
                + "less saturation, and its harmful effects are less likely.");
        translations.put(JEI_SPIT_INFO, "Use a spit on a lit campfire to mount it. It holds 6 more items and cooks them faster. Use it with an "
                + "empty hand to turn it for a burst of speed, and sneak with an empty hand to take it down.");
        translations.put(JEI_CAMPFIRE_BUCKET_INFO, "Sneak and use a water bucket on the top of a lit campfire to set it down as a small pot. "
                + "Its water lasts 8 boils. Sneak with an empty hand to take it back.");
        translations.put(JEI_STONE_BOILING_INFO, "Hold use on a lit campfire with a pebble to heat it into a Hot Pebble, which cools back "
                + "once it's too cool to boil water (faster in snow or water). Sneak and use a Water-filled Wooden Bucket on the top of a block to set it down, then drop Hot Pebbles "
                + "in: each one boils the water for 30 seconds and costs the bucket 1 use. Sneak with an empty hand to take the bucket back.");
    }

    private static void addAdvancements(Map<String, String> translations) {
        addAdvancement(translations, FoodAdvancements.SHARP_THINKING, "Sharp Thinking", "Craft a knife");
        addAdvancement(translations, FoodAdvancements.CUT_IT_OUT, "Cut It Out", "Cut raw meat into cuts or pieces");
        addAdvancement(translations, FoodAdvancements.SOMETHING_FISHY, "Something Fishy", "Fillet a fish");
        addAdvancement(translations, FoodAdvancements.BONE_APPETIT, "Bone Appetit", "Get a bone, feather or bone meal from cutting");
        addAdvancement(translations, FoodAdvancements.RAW_DEAL, "Raw Deal", "Get Hunger from eating raw food");
        addAdvancement(translations, FoodAdvancements.HOT_WATER, "Hot Water", "Bring a cauldron to a boil");
        addAdvancement(translations, FoodAdvancements.HARD_BOILED, "Hard Boiled", "Boil an egg");
        addAdvancement(translations, FoodAdvancements.WHY_WAS_THIS_NECESSARY, "Why was this necessary?", "Get Boiled Bread");
        addAdvancement(translations, FoodAdvancements.MUSH_ADO_ABOUT_NOTHING, "Mush Ado About Nothing", "Make Mush");
        addAdvancement(translations, FoodAdvancements.CAMP_COOK, "Camp Cook", "Boil something in a bucket on a campfire");
        addAdvancement(translations, FoodAdvancements.STONE_SOUP, "Stone Soup", "Boil water with a Hot Pebble");
        addAdvancement(translations, FoodAdvancements.SOUPER, "Souper", "Ladle a bowl of soup");
        addAdvancement(translations, FoodAdvancements.WATERED_DOWN, "Watered Down", "Make Watery Soup");
        addAdvancement(translations, FoodAdvancements.MASTER_CHEF, "Master Chef", "Make every soup at least once");
        addAdvancement(translations, FoodAdvancements.TOAST_OF_THE_TOWN, "Toast of the Town", "Toast a cooked food on a campfire");
        addAdvancement(translations, FoodAdvancements.JERKY_MOVE, "Jerky Move", "Dry cooked meat into jerky in a furnace");
        addAdvancement(translations, FoodAdvancements.WELL_DONE, "Well Done", "Make Burnt Food");
        addAdvancement(translations, FoodAdvancements.THREE_WAYS, "Three Ways", "Own the toasted, dried and boiled versions of the same food");
        addAdvancement(translations, FoodAdvancements.DAY_IN_AND_DAY_OUT, "Day in and Day out", "Eat the same boiled or toasted food 100 times");
        addAdvancement(translations, FoodAdvancements.TASTE_TESTER, "Taste Tester", "Eat 25 different toasted, dried or boiled foods");
        addAdvancement(translations, FoodAdvancements.SPIT_TAKE, "Spit Take", "Mount a spit on a campfire");
        addAdvancement(translations, FoodAdvancements.ROUND_AND_ROUND, "Round and Round", "Turn a spit 20 times");
        addAdvancement(translations, FoodAdvancements.USE_YOUR_LOAF, "Use Your Loaf", "Bake bread from Loaf Dough");
        addAdvancement(translations, FoodAdvancements.DOUGH_RE_MI, "Dough Re Mi", "Make a Dough Bun, a Flatbread and a Dumpling");
        addAdvancement(translations, FoodAdvancements.RISE_AND_GRIND, "Rise and Grind", "Grind wheat into Flour");
        addAdvancement(translations, FoodAdvancements.WELL_FED, "Well Fed", "Earn every other Realistic Food achievement");
    }

    private static void addAdvancement(Map<String, String> translations, ResourceLocation advancementId, String title, String description) {
        translations.put(ImpactsAdvancementBuilder.titleKey(advancementId), title);
        translations.put(ImpactsAdvancementBuilder.descriptionKey(advancementId), description);
    }

    private static Map<String, String> english() {
        Map<String, String> translations = new LinkedHashMap<>();
        translations.put(CREATIVE_TAB, "Impact's Realistic Food");
        translations.put(CAMPFIRE_BUCKET, "Campfire Bucket");
        translations.put(STONE_BOILING_POT, "Stone-boiling Pot");
        translations.put(itemKey("hot_pebble"), "Hot Pebble");
        translations.put(itemKey("glass_bowl"), "Glass Bowl");
        translations.put(itemKey("ice_cubes"), "Ice Cubes");
        translations.put(itemKey("bowl_of_water"), "Bowl of Water");
        translations.put(itemKey("glass_bowl_of_water"), "Glass Bowl of Water");
        translations.put(itemKey("bowl_of_ice_cubes"), "Bowl of Ice Cubes");
        translations.put(itemKey("glass_bowl_of_ice_cubes"), "Glass Bowl of Ice Cubes");
        translations.put(HINT_TITLE, "What Food can make of it:");
        translations.put(HINT_WHEAT, "Grind it into Flour in a grinder bowl. Flour and a water bottle make Dough, which bakes into bread, buns or flatbread.");
        translations.put(HINT_POTATO, "Cut it into slices with a knife and fry them, or bake it whole.");
        translations.put(HINT_SLICES, "Cut it into slices with a knife.");
        translations.put(HINT_BEETROOT, "Three boil into Beetroot Soup in a pot of boiling water.");
        translations.put(HINT_MEAT_CUTS, "Cut it into cuts with a knife: they cook faster and go into Hearty Stew.");
        translations.put(HINT_MEAT_PIECES, "Cut it into pieces with a knife: they cook faster.");
        translations.put(HINT_RABBIT, "Cut it into pieces with a knife: a piece goes into Rabbit Stew.");
        translations.put(HINT_FISH, "Cut it into fillets with a knife: they cook faster and go into Fish Soup.");
        translations.put(HINT_EGG, "Fry it on a campfire, or boil it in a pot of boiling water.");
        translations.put(HINT_BONE, "Three boil into Bone Broth in a pot of boiling water.");
        translations.put(HINT_MUSHROOM, "A brown and a red mushroom boil into Mushroom Stew in a pot of boiling water.");
        translations.put(HINT_BOWL_SOUP, "Use it on a pot of finished soup to fill it.");
        translations.put(HINT_STYLES, "Once cooked, a furnace or smoker dries it, a campfire toasts it, and a pot of boiling water boils it.");
        translations.put(WATER_BOWL_TOOLTIP, "Freezes into ice cubes where it's Freezing: out in the cold, or in a chest with ice or snow");
        translations.put(ICE_BOWL_TOOLTIP, "Use it to tip out the ice cubes");
        translations.put(ICE_CUBES_TOOLTIP, "Keeps a container cold while it melts. In a crafting grid, one chills up to 8 of a food");
        translations.put(EMPTY_BOWL_TOOLTIP, "Dip it in water, or fill it with a water bottle in a crafting grid, to freeze ice cubes");
        translations.put(itemKey("spit"), "Spit");
        translations.put(ADVANCEMENT_TAB, "Realistic Food");
        addJei(translations);
        addTooltipsAndSubtitles(translations);
        addAdvancements(translations);
        KNIFE_NAMES.forEach((material, name) -> translations.put(itemKey(material.itemPath), name));
        PIECE_NAMES.forEach((piece, name) -> translations.put(itemKey(piece.path), name));
        Arrays.stream(BakingIngredient.values()).forEach(ingredient -> translations.put(itemKey(ingredient.itemPath), ingredient.displayName));
        Arrays.stream(FixedFood.values()).forEach(food -> translations.put(itemKey(food.itemPath), food.displayName));
        for (FoodBase base : FoodBase.values()) {
            for (FoodStyle style : FoodStyle.values()) {
                base.name(style).ifPresent(name -> translations.put(itemKey(style.itemPath(base)), name));
            }
        }
        return translations;
    }
}
