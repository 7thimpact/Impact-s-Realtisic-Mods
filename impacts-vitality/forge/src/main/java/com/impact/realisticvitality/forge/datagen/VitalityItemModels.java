package com.impact.realisticvitality.forge.datagen;

import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.item.WeatherClothing;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.BottledWater;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

/** Vitality's item models. Water bottles reuse vanilla's potion bottle, with the liquid layer tinted per water; containers use their own textures. */
final class VitalityItemModels extends ItemModelProvider {
    private static final String GENERATED_PARENT = "item/generated";
    private static final String LIQUID_TEXTURE = "minecraft:item/potion_overlay";
    private static final String BOTTLE_TEXTURE = "minecraft:item/potion";

    VitalityItemModels(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, VitalityMod.MOD_ID, existingFiles);
    }

    @Override
    protected void registerModels() {
        for (BottledWater water : BottledWater.values()) {
            withExistingParent(water.itemPath, GENERATED_PARENT)
                    .texture("layer0", LIQUID_TEXTURE)
                    .texture("layer1", BOTTLE_TEXTURE);
        }
        for (WaterContainer container : WaterContainer.values()) {
            basicItem(VitalityItems.container(container));
        }
        basicItem(VitalityItems.charcoalFilter());
        basicItem(VitalityItems.strawHat());
        basicItem(VitalityItems.thermometer());
        for (WeatherClothing piece : WeatherClothing.values()) {
            basicItem(VitalityItems.clothing(piece));
        }
        for (BreathingMask mask : BreathingMask.values()) {
            basicItem(VitalityItems.mask(mask));
        }
        for (AirTank tank : AirTank.values()) {
            basicItem(VitalityItems.tank(tank));
        }
        basicItem(VitalityItems.airBladder());
        basicItem(VitalityItems.handAirPump());
        basicItem(VitalityItems.bottledAir());
        basicItem(VitalityItems.looseAirTank());
    }
}
