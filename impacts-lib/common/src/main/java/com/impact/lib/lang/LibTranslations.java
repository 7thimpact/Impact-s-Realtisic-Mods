package com.impact.lib.lang;

import com.impact.lib.temperature.TemperatureWord;
import com.impact.lib.wood.WoodData;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lib's translation keys and their English text. Data generation writes {@link #ENGLISH} to en_us.json. */
public final class LibTranslations {
    public static final String WHY_AM_I_HERE_TITLE = "advancements.impactslib.why_am_i_here.title";
    public static final String WHY_AM_I_HERE_DESCRIPTION = "advancements.impactslib.why_am_i_here.description";

    public static final String UNKNOWN_MOD = "commands.impactslib.unknown_mod";
    public static final String DEBUG_FAMILY_SWITCH = "commands.impactslib.debug.family_switch";
    public static final String DEBUG_FAMILY_SWITCH_OFF = "commands.impactslib.debug.family_switch_off";
    public static final String DEBUG_STATUS = "commands.impactslib.debug.status";
    public static final String DEBUG_CHANGED = "commands.impactslib.debug.changed";
    public static final String DEBUG_CATEGORY_CHANGED = "commands.impactslib.debug.category_changed";
    public static final String DEBUG_UNKNOWN_CATEGORY = "commands.impactslib.debug.unknown_category";
    public static final String DEBUG_UNKNOWN_CATEGORY_ANY_MOD = "commands.impactslib.debug.unknown_category_any_mod";
    public static final String CONFIG_NO_VALUES = "commands.impactslib.config.no_values";
    public static final String CONFIG_VALUE = "commands.impactslib.config.value";
    public static final String CONFIG_UNKNOWN_KEY = "commands.impactslib.config.unknown_key";
    public static final String CONFIG_INVALID_VALUE = "commands.impactslib.config.invalid_value";
    public static final String CONFIG_CHANGED = "commands.impactslib.config.changed";
    public static final String DUMP_HEADER = "commands.impactslib.dump.header";
    public static final String DUMP_SECTION = "commands.impactslib.dump.section";
    public static final String DUMP_ENTRY = "commands.impactslib.dump.entry";
    public static final String DUMP_HELD_HEADER = "commands.impactslib.dump.held_header";
    public static final String DUMP_BLOCK_HEADER = "commands.impactslib.dump.block_header";
    public static final String DUMP_NO_BLOCK = "commands.impactslib.dump.no_block";

    public static final String AUDIT_SUMMARY = "commands.impactslib.audit.summary";
    public static final String AUDIT_REPLACED = "commands.impactslib.audit.replaced";
    public static final String AUDIT_TURNED_OFF = "commands.impactslib.audit.turned_off";
    public static final String CONFLICTS_SUMMARY = "commands.impactslib.conflicts.summary";
    public static final String CONFLICT_ENTRY = "commands.impactslib.conflicts.entry";
    public static final String JEI_TOOL_CRAFTING = "jei.impactslib.tool_crafting";
    public static final String JEI_GRINDING = "jei.impactslib.grinding";
    public static final String JEI_TOOL = "jei.impactslib.tool";
    public static final String JEI_BYPRODUCT = "jei.impactslib.byproduct";
    public static final String JEI_WOODEN_GRINDER = "jei.impactslib.wooden_grinder";
    public static final String JEI_STONE_GRINDER = "jei.impactslib.stone_grinder";
    public static final String BOWL_EMPTY = "tooltip.impactslib.bowl_empty";
    public static final String BOWL_ENTRY = "tooltip.impactslib.bowl_entry";
    public static final String WOODEN_GRINDER_BOWL = "item.impactslib.wooden_grinder_bowl";
    public static final String STONE_GRINDER_BOWL = "item.impactslib.stone_grinder_bowl";
    public static final String WOODEN_GRINDING_STICK = "item.impactslib.wooden_grinding_stick";
    public static final String STONE_GRINDING_STICK = "item.impactslib.stone_grinding_stick";

    public static final String WEIGHT_HELD = "commands.impactslib.weight.held";
    public static final String WEIGHT_NOTHING_HELD = "commands.impactslib.weight.nothing_held";
    public static final String WEIGHT_TOOLTIP = "tooltip.impactslib.weight";
    public static final String LEATHER_GLOVES = "item.impactslib.leather_gloves";
    public static final String WORK_GLOVES = "item.impactslib.work_gloves";
    public static final String SPLINTER_DEATH = "death.attack.impactslib.splinter";
    public static final String HAND_THORNS_DEATH = "death.attack.impactslib.hand_thorns";
    public static final String HAND_BURN_DEATH = "death.attack.impactslib.hand_burn";
    public static final String SHATTERED_BOWL_DEATH = "death.attack.impactslib.shattered_bowl";
    public static final String GLOVES_TOOLTIP = "tooltip.impactslib.gloves";
    public static final String HOLD_SHIFT_HINT = "tooltip.impactslib.hold_shift";
    public static final String BOWL_HOW_TO_TITLE = "tooltip.impactslib.bowl_how_to.title";
    public static final String BOWL_HOW_TO = "tooltip.impactslib.bowl_how_to";
    public static final String BOWL_EMPTYING_TITLE = "tooltip.impactslib.bowl_emptying.title";
    public static final String BOWL_EMPTYING = "tooltip.impactslib.bowl_emptying";
    public static final String STICK_HOW_TO_TITLE = "tooltip.impactslib.stick_how_to.title";
    public static final String STICK_HOW_TO = "tooltip.impactslib.stick_how_to";
    public static final String THERMOMETER_ATTACHED = "message.impactslib.thermometer_attached";
    public static final String THERMOMETER_ALREADY_ATTACHED = "message.impactslib.thermometer_already_attached";

    public static final Map<String, String> ENGLISH = englishText();

    private LibTranslations() {
    }

    private static Map<String, String> englishText() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put(WHY_AM_I_HERE_TITLE, "Why am I here?");
        english.put(WEIGHT_HELD, "%s weighs %s each, %s for the stack (from %s)");
        english.put(WEIGHT_NOTHING_HELD, "Hold an item to see its weight");
        english.put(WEIGHT_TOOLTIP, "Weight: %s");
        english.put(LEATHER_GLOVES, "Leather Gloves");
        english.put(WORK_GLOVES, "Work Gloves");
        english.put(SPLINTER_DEATH, "%1$s got one splinter too many");
        english.put(HAND_THORNS_DEATH, "%1$s grabbed one thorn too many");
        english.put(HAND_BURN_DEATH, "%1$s held on to something too hot");
        english.put(SHATTERED_BOWL_DEATH, "%1$s found out why glass is glass");
        english.put(GLOVES_TOOLTIP, "Fewer splinters and thorns, and a little Haste");
        english.put(HOLD_SHIFT_HINT, "[Hold SHIFT to show how to use]");
        english.put(BOWL_HOW_TO_TITLE, "Loading:");
        english.put(BOWL_HOW_TO, "Off hand: right-click with something to grind. Or drop it onto the bowl in your inventory.");
        english.put(BOWL_EMPTYING_TITLE, "Emptying:");
        english.put(BOWL_EMPTYING, "Sneak-use with an empty hand, or click it with an empty cursor.");
        english.put(STICK_HOW_TO_TITLE, "Grinding:");
        english.put(STICK_HOW_TO, "Main hand, with a loaded grinder bowl in the off hand: hold right-click.");
        english.put(THERMOMETER_ATTACHED, "Thermometer attached: look at the container for its temperature");
        english.put(THERMOMETER_ALREADY_ATTACHED, "A Thermometer is already attached here");
        english.put(TemperatureWord.FREEZING.translationKey(), "Freezing");
        english.put(TemperatureWord.COLD.translationKey(), "Cold");
        english.put(TemperatureWord.AVERAGE.translationKey(), "Average");
        english.put(TemperatureWord.WARM.translationKey(), "Warm");
        english.put(TemperatureWord.HOT.translationKey(), "Hot");
        english.put(WHY_AM_I_HERE_DESCRIPTION, "Join a world where Impact's Lib is the only Impact mod. It adds nothing on its own!");
        english.put(UNKNOWN_MOD, "No Impact mod called %s. Known mods: %s");
        english.put(DEBUG_FAMILY_SWITCH, "Debug lines for every Impact mod (debug.allMods): %s");
        english.put(DEBUG_FAMILY_SWITCH_OFF, "Debug lines stay hidden while debug.allMods is off in config/impactslib/impactslib-common.toml");
        english.put(DEBUG_STATUS, "%s: debug %s, categories [%s], verbose %s");
        english.put(DEBUG_CHANGED, "%s: debug is now %s (saved to its config file)");
        english.put(DEBUG_CATEGORY_CHANGED, "%s: debug category %s is now %s (saved to its config file)");
        english.put(DEBUG_UNKNOWN_CATEGORY, "%s has no debug category %s. Its categories: %s");
        english.put(DEBUG_UNKNOWN_CATEGORY_ANY_MOD, "No Impact mod has the debug category %s");
        english.put(CONFIG_NO_VALUES, "%s has no server config values");
        english.put(CONFIG_VALUE, "%s = %s (default %s, allowed %s)");
        english.put(CONFIG_UNKNOWN_KEY, "%s has no server config key %s");
        english.put(CONFIG_INVALID_VALUE, "%s is not a valid value for %s (allowed %s)");
        english.put(CONFIG_CHANGED, "%s is now %s, saved to %s");
        english.put(DUMP_HEADER, "Impact dump for %s");
        english.put(DUMP_SECTION, "[%s]");
        english.put(DUMP_ENTRY, "  %s = %s");
        english.put(DUMP_HELD_HEADER, "Impact dump of the item %s holds");
        english.put(DUMP_BLOCK_HEADER, "Impact dump of the block at %s");
        english.put(DUMP_NO_BLOCK, "Look at a block first.");
        WoodData.VANILLA_WOODS.forEach(wood -> english.put(WoodData.nameKey(wood), WoodData.titleCase(wood.getPath())));
        english.put(AUDIT_SUMMARY, "%s vanilla recipes are replaced or turned off by Impact mods");
        english.put(AUDIT_REPLACED, "  %s: replaced by %s");
        english.put(AUDIT_TURNED_OFF, "  %s: turned off by %s");
        english.put(CONFLICTS_SUMMARY, "Recipe conflicts: %s (details in the log)");
        english.put(CONFLICT_ENTRY, "  %s and %s: %s");
        english.put(JEI_TOOL_CRAFTING, "Tool Crafting");
        english.put(JEI_GRINDING, "Grinding");
        english.put(JEI_TOOL, "Tool: stays in the grid (any slot) and takes %s damage");
        english.put(JEI_BYPRODUCT, "Byproduct: %s%% chance");
        english.put(JEI_WOODEN_GRINDER, "Any grinder bowl");
        english.put(JEI_STONE_GRINDER, "Needs a stone grinder bowl");
        english.put(BOWL_EMPTY, "Empty. Right-click a grindable item onto it, or hold it in your off hand");
        english.put(BOWL_ENTRY, "%s x%s");
        english.put(WOODEN_GRINDER_BOWL, "Wooden Grinder Bowl");
        english.put(STONE_GRINDER_BOWL, "Stone Grinder Bowl");
        english.put(WOODEN_GRINDING_STICK, "Wooden Grinding Stick");
        english.put(STONE_GRINDING_STICK, "Stone Grinding Stick");
        return Collections.unmodifiableMap(english);
    }
}
