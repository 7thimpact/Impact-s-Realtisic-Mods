package com.impact.lib.forge.datagen;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.backslot.BackSlot;
import com.impact.lib.forge.compat.curios.CuriosGloveSlot;
import com.impact.lib.forge.crafting.WaterBottleIngredient;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.grinding.BowlShattering;
import com.impact.lib.grinding.Grinding;
import com.impact.lib.temperature.ContainerTemperatureHooks;
import com.impact.lib.temperature.ItemTemperatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/** Writes Lib's item tags. They start empty; the mods that use them add their own entries. */
final class LibItemTagsProvider extends ItemTagsProvider {
    private static final String CURIOS_MOD_ID = "curios";

    LibItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), ImpactsLib.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(BackSlot.BACK_SLOT_ITEMS);
        tag(WaterBottleIngredient.WATER_BOTTLES);
        tag(ContainerTemperatureHooks.THERMOMETERS);
        tag(ItemTemperatures.TAKES_TEMPERATURE);
        tag(Gloves.GLOVES).add(Gloves.leatherGloves(), Gloves.workGloves());
        // Lib's own rough tools: the wooden and stone grinders. Other mods add their hammers.
        // Salty's Realistic Forging's Blacksmith's Tongs hold hot items (optional: SRF isn't always installed).
        tag(Gloves.TONGS).addOptional(ResourceIds.of("realisticforgingores", "blacksmithstongs"));
        tag(Gloves.HOT_ITEMS);
        tag(BowlShattering.FRAGILE_BOWLS);
        tag(Gloves.COOL_HANDLED);
        tag(Gloves.ROUGH_TOOLS).add(Grinding.woodenStick(), Grinding.stoneStick(), Grinding.woodenBowl(), Grinding.stoneBowl());
        tag(TagKey.create(Registries.ITEM, ResourceIds.of(CURIOS_MOD_ID, CuriosGloveSlot.HANDS_SLOT_TYPE))).add(Gloves.leatherGloves(), Gloves.workGloves());
    }
}
