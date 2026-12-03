package com.impact.realisticvitality.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.lib.backslot.BackSlot;
import com.impact.lib.temperature.ContainerTemperatureHooks;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.registry.VitalityTags;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Vitality's entries in other mods' item tags: Thin Air's breathing equipment, Curios's slots, Lib's back slot and
 * Thermometers, and Forge's helmets.
 */
final class VitalityItemTags extends ItemTagsProvider {
    private static final ResourceLocation COLD_SWEAT_THERMOMETER = ResourceIds.of("cold_sweat", "thermometer");

    VitalityItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), VitalityMod.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        Item[] rebreathers = {VitalityItems.mask(BreathingMask.REBREATHER), VitalityItems.mask(BreathingMask.NETHERITE_REBREATHER)};
        tag(VitalityTags.BREATHING_EQUIPMENT).add(VitalityItems.mask(BreathingMask.CLOTH_MASK)).add(rebreathers);
        tag(VitalityTags.HEAVY_BREATHING_EQUIPMENT).add(rebreathers);
        tag(BackSlot.BACK_SLOT_ITEMS).add(VitalityItems.container(WaterContainer.HYDRATION_PACK), VitalityItems.tank(AirTank.AIR_TANK),
                VitalityItems.tank(AirTank.SHULKER_AIR_TANK));
        // Curios's head slot takes Vitality's headwear, its back slot the Air Tanks and Hydration Pack, and its charm slot the Pressure Gauge.
        tag(TagKey.create(Registries.ITEM, ResourceIds.of("curios", "head"))).add(VitalityItems.headwear().toArray(Item[]::new));
        tag(TagKey.create(Registries.ITEM, ResourceIds.of("curios", "back"))).add(VitalityItems.tank(AirTank.AIR_TANK),
                VitalityItems.tank(AirTank.SHULKER_AIR_TANK), VitalityItems.container(WaterContainer.HYDRATION_PACK));
        tag(TagKey.create(Registries.ITEM, ResourceIds.of("curios", "charm"))).add(VitalityItems.pressureGauge());
        // Every headwear piece is a helmet: Forge's shared armor tag lists it with the others, and the wool Cloth Mask muffles vibrations like wool.
        tag(Tags.Items.ARMORS_HELMETS).add(VitalityItems.headwear().toArray(Item[]::new));
        tag(ItemTags.DAMPENS_VIBRATIONS).add(VitalityItems.mask(BreathingMask.CLOTH_MASK));
        // Cold Sweat's Thermometer reads Lib's item and container temperatures, as Vitality's retired one did.
        tag(ContainerTemperatureHooks.THERMOMETERS).addOptional(COLD_SWEAT_THERMOMETER);
    }
}
