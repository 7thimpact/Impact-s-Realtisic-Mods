package com.impact.realisticvitality.item;

import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.impact.realisticvitality.thirst.WaterPurity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The items Vitality 3.0 retired, each with what it turns into: old water bottles into Thirst Was Taken 2's bottles of
 * the same grade, gear the other mods replaced into theirs (by registry ID, so nothing of theirs is imported), and the
 * rest into its main material.
 */
public final class RetiredItems {
    private RetiredItems() {
    }

    /** Registry path to replacement, in registration order. */
    public static Map<String, Supplier<ItemStack>> all() {
        Map<String, Supplier<ItemStack>> retired = new LinkedHashMap<>();
        retired.put("filthy_water", () -> WaterGrades.bottle(WaterPurity.FILTHY));
        retired.put("dirty_water", () -> WaterGrades.bottle(WaterPurity.DIRTY));
        retired.put("unclean_water", () -> WaterGrades.bottle(WaterPurity.UNCLEAN));
        retired.put("decent_water", () -> WaterGrades.bottle(WaterPurity.DECENT));
        retired.put("clean_water", () -> WaterGrades.bottle(WaterPurity.CLEAN));
        retired.put("salt_water", () -> WaterGrades.bottle(WaterPurity.SALT));
        retired.put("purified_water", () -> WaterGrades.bottle(WaterPurity.PURIFIED));
        retired.put("cold_water", () -> WaterGrades.bottle(WaterPurity.PURIFIED));
        retired.put("waterskin", () -> byId("thirstwastaken2:waterskin", Items.LEATHER));
        retired.put("canteen", () -> byId("thirstwastaken2:copper_canteen", Items.COPPER_INGOT));
        retired.put("insulated_flask", () -> byId("thirstwastaken2:iron_flask", Items.IRON_INGOT));
        retired.put("water_filter", () -> new ItemStack(Items.CAULDRON));
        retired.put("copper_still", () -> new ItemStack(Items.COPPER_BLOCK));
        retired.put("charcoal_filter", () -> new ItemStack(Items.CHARCOAL));
        retired.put("respirator", () -> byId("thinair:respirator", Items.LEATHER));
        retired.put("air_bladder", () -> byId("thinair:air_bladder", Items.LEATHER));
        retired.put("thermometer", () -> byId("cold_sweat:thermometer", Items.GLASS_BOTTLE));
        retired.put("sewing_table", () -> byId("cold_sweat:sewing_table", Items.CRAFTING_TABLE));
        retired.put("fur_hood", () -> new ItemStack(Items.LEATHER_HELMET));
        retired.put("fur_coat", () -> new ItemStack(Items.LEATHER_CHESTPLATE));
        retired.put("fur_trousers", () -> new ItemStack(Items.LEATHER_LEGGINGS));
        retired.put("fur_boots", () -> new ItemStack(Items.LEATHER_BOOTS));
        retired.put("linen_wrap", () -> new ItemStack(Items.LEATHER_HELMET));
        retired.put("linen_shirt", () -> new ItemStack(Items.LEATHER_CHESTPLATE));
        retired.put("linen_trousers", () -> new ItemStack(Items.LEATHER_LEGGINGS));
        retired.put("sandals", () -> new ItemStack(Items.LEATHER_BOOTS));
        return retired;
    }

    private static ItemStack byId(String itemId, Item fallback) {
        return new ItemStack(ResourceIds.tryParse(itemId).flatMap(ResourceIds::item).orElse(fallback));
    }
}
