package com.impact.realisticvitality.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.lib.backslot.BackSlot;
import com.impact.lib.temperature.ContainerTemperatureHooks;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.item.ClothingArmorMaterial;
import com.impact.realisticvitality.item.WeatherClothing;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.registry.VitalityTags;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Vitality's item tags, and its entries in Lib's {@code #impactslib:water_bottles}. Food's items are optional entries,
 * so the tags load without Food.
 */
final class VitalityItemTags extends ItemTagsProvider {
    private static final String FOOD_MOD_ID = VitalityMod.FOOD_MOD_ID;
    private static final String INVENTORY_MOD_ID = VitalityMod.INVENTORY_MOD_ID;

    VitalityItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), VitalityMod.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        Item[] waterBottles = VitalityItems.waterBottles().toArray(Item[]::new);
        tag(VitalityTags.WATER_BOTTLES).add(waterBottles);
        tag(VitalityTags.DRINKS).add(waterBottles).add(VitalityItems.containers().toArray(Item[]::new));
        tag(BackSlot.BACK_SLOT_ITEMS).add(VitalityItems.container(WaterContainer.HYDRATION_PACK), VitalityItems.tank(AirTank.AIR_TANK),
                VitalityItems.tank(AirTank.SHULKER_AIR_TANK));
        tag(VitalityTags.DRY_FOODS).add(Items.BREAD, Items.COOKIE, Items.DRIED_KELP)
                .addOptionalTag(ResourceIds.of(FOOD_MOD_ID, "dried_foods"))
                .addOptional(ResourceIds.of(FOOD_MOD_ID, "toasted_bread"))
                .addOptional(ResourceIds.of(FOOD_MOD_ID, "toasted_cookie"))
                .addOptional(ResourceIds.of(FOOD_MOD_ID, "dough_bun"))
                .addOptional(ResourceIds.of(FOOD_MOD_ID, "flatbread"));
        // Moist wins over dry: boiled food (the soggy cookie too), soups, juicy food and every kind of melon.
        tag(VitalityTags.MOIST_FOODS).add(Items.MELON_SLICE, Items.GLISTERING_MELON_SLICE).addTags(VitalityTags.SOUPS, VitalityTags.JUICY_FOODS)
                .addOptionalTag(ResourceIds.of(FOOD_MOD_ID, "boiled_foods"))
                .addOptional(ResourceIds.of(FOOD_MOD_ID, "dried_melon_slice"))
                .addOptional(ResourceIds.of(FOOD_MOD_ID, "toasted_melon_slice"))
                .addOptional(ResourceIds.of(FOOD_MOD_ID, "boiled_melon_slice"));
        tag(VitalityTags.SOUPS).add(Items.MUSHROOM_STEW, Items.RABBIT_STEW, Items.BEETROOT_SOUP, Items.SUSPICIOUS_STEW)
                .addOptionalTag(ResourceIds.of(FOOD_MOD_ID, "soups"));
        // Curios's head slot takes Vitality's headwear, its back slot the Air Tanks and Hydration Pack, and its charm slot the
        // Thermometer (read only when Curios is installed).
        tag(TagKey.create(Registries.ITEM, ResourceIds.of("curios", "head"))).add(VitalityItems.headwear().toArray(Item[]::new));
        tag(TagKey.create(Registries.ITEM, ResourceIds.of("curios", "back"))).add(VitalityItems.tank(AirTank.AIR_TANK),
                VitalityItems.tank(AirTank.SHULKER_AIR_TANK), VitalityItems.container(WaterContainer.HYDRATION_PACK));
        tag(TagKey.create(Registries.ITEM, ResourceIds.of("curios", "charm"))).add(VitalityItems.thermometer());
        // Lib attaches Thermometers to containers and reads held items' temperatures with one in the off hand.
        tag(ContainerTemperatureHooks.THERMOMETERS).add(VitalityItems.thermometer());
        // Every headwear piece is a helmet: Forge's shared armor tag lists it with the others, and the wool Cloth Mask muffles vibrations like wool.
        tag(Tags.Items.ARMORS_HELMETS).add(VitalityItems.headwear().toArray(Item[]::new));
        tag(ItemTags.DAMPENS_VIBRATIONS).add(VitalityItems.mask(BreathingMask.CLOTH_MASK));
        tag(VitalityTags.HEAVY_PACKS).addOptional(ResourceIds.of(INVENTORY_MOD_ID, "frame_pack"));
        tag(VitalityTags.JUICY_FOODS).add(Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.APPLE, Items.CARROT, Items.BEETROOT);
        tag(VitalityTags.WARM_ARMOR).add(Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
        tag(VitalityTags.COOLING_ARMOR).add(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS);
        tag(VitalityTags.VERY_WARM_ARMOR).add(clothing(ClothingArmorMaterial.FUR));
        tag(VitalityTags.VERY_COOLING_ARMOR).add(clothing(ClothingArmorMaterial.LINEN));
        tag(VitalityTags.SEWING_THREAD).add(Items.STRING).addOptional(ResourceIds.of(VitalityMod.CRAFTING_MOD_ID, "twine"));
        // Fur keeps the cold out like leather: it walks on powder snow without freezing.
        tag(ItemTags.FREEZE_IMMUNE_WEARABLES).add(clothing(ClothingArmorMaterial.FUR));
        tag(Tags.Items.ARMORS_CHESTPLATES).add(VitalityItems.clothing(WeatherClothing.FUR_COAT), VitalityItems.clothing(WeatherClothing.LINEN_SHIRT));
        tag(Tags.Items.ARMORS_LEGGINGS).add(VitalityItems.clothing(WeatherClothing.FUR_TROUSERS), VitalityItems.clothing(WeatherClothing.LINEN_TROUSERS));
        tag(Tags.Items.ARMORS_BOOTS).add(VitalityItems.clothing(WeatherClothing.FUR_BOOTS), VitalityItems.clothing(WeatherClothing.SANDALS));
        tag(VitalityTags.CONDUCTIVE_ARMOR).add(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
    }

    private static Item[] clothing(ClothingArmorMaterial material) {
        return WeatherClothing.of(material).stream().map(VitalityItems::clothing).toArray(Item[]::new);
    }
}
