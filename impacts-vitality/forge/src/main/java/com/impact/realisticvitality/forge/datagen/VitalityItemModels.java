package com.impact.realisticvitality.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.item.RetiredItem;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

/** Vitality's item models. Retired water bottles reuse vanilla's potion bottle; everything else uses its own texture. */
final class VitalityItemModels extends ItemModelProvider {
    private static final String GENERATED_PARENT = "item/generated";
    private static final String LIQUID_TEXTURE = "minecraft:item/potion_overlay";
    private static final String BOTTLE_TEXTURE = "minecraft:item/potion";
    private static final String WATER_SUFFIX = "_water";
    private static final String MINECRAFT = "minecraft";
    /** An old block whose replacement belongs to another mod looks like a crafting table. */
    private static final String RETIRED_BLOCK_PARENT = "minecraft:item/crafting_table";

    VitalityItemModels(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, VitalityMod.MOD_ID, existingFiles);
    }

    @Override
    protected void registerModels() {
        for (WaterContainer container : WaterContainer.values()) {
            basicItem(VitalityItems.container(container));
        }
        basicItem(VitalityItems.strawHat());
        for (BreathingMask mask : BreathingMask.values()) {
            basicItem(VitalityItems.mask(mask));
        }
        for (AirTank tank : AirTank.values()) {
            basicItem(VitalityItems.tank(tank));
        }
        basicItem(VitalityItems.handAirPump());
        basicItem(VitalityItems.bottledAir());
        basicItem(VitalityItems.looseAirTank());
        basicItem(VitalityItems.pressureGauge());
        VitalityItems.retired().forEach(this::retiredModel);
    }

    // Old bottles look like a water bottle; old gear keeps its texture; old blocks show what they turn into.
    private void retiredModel(RetiredItem retired) {
        String path = ResourceIds.itemId(retired).getPath();
        if (path.endsWith(WATER_SUFFIX)) {
            withExistingParent(path, GENERATED_PARENT).texture("layer0", LIQUID_TEXTURE).texture("layer1", BOTTLE_TEXTURE);
            return;
        }
        if (existingFileHelper.exists(modLoc("item/" + path), PackType.CLIENT_RESOURCES, ".png", "textures")) {
            basicItem(retired);
            return;
        }
        ResourceLocation replacement = ResourceIds.itemId(retired.replacement().getItem());
        String parent = replacement.getNamespace().equals(MINECRAFT) ? MINECRAFT + ":item/" + replacement.getPath() : RETIRED_BLOCK_PARENT;
        withExistingParent(path, parent);
    }
}
