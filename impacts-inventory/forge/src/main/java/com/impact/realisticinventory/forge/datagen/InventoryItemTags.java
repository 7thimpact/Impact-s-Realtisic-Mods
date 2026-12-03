package com.impact.realisticinventory.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.lib.backslot.BackSlot;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.forge.curios.CuriosWornSlots;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.InventoryTags;
import com.impact.realisticinventory.pack.PackKind;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

/**
 * Inventory's item tags: {@code #impactsinventory:packs}, Curios's {@code #curios:back}, which lets the packs and Lib's
 * {@code #impactslib:back_slot_items} (Vitality's Air Tanks) into the back slot, and {@code #curios:body}, which lets
 * the packs onto the chest, and {@code #impactsinventory:lined_storage_accepts}, the drinks the Leather-Lined Chest and Barrel take.
 */
final class InventoryItemTags extends ItemTagsProvider {
    private static final TagKey<Item> CURIOS_BACK = TagKey.create(Registries.ITEM, ResourceIds.of("curios", CuriosWornSlots.BACK_SLOT_TYPE));
    private static final TagKey<Item> CURIOS_BODY = TagKey.create(Registries.ITEM, ResourceIds.of("curios", CuriosWornSlots.CHEST_SLOT_TYPE));

    InventoryItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), InventoryMod.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(InventoryTags.PACKS).add(InventoryItems.packs().toArray(Item[]::new));
        tag(CURIOS_BACK).addTag(InventoryTags.PACKS).addOptionalTag(BackSlot.BACK_SLOT_ITEMS.location());
        // Only the sling bag and backpacks fit on the chest.
        tag(CURIOS_BODY).add(Arrays.stream(PackKind.values()).filter(PackKind::fitsOnChest).map(InventoryItems::pack).toArray(Item[]::new));
        tag(InventoryTags.VALUABLES).addTags(Tags.Items.GEMS_DIAMOND, Tags.Items.GEMS_EMERALD, Tags.Items.INGOTS_GOLD, Tags.Items.INGOTS_NETHERITE,
                Tags.Items.STORAGE_BLOCKS_DIAMOND, Tags.Items.STORAGE_BLOCKS_EMERALD, Tags.Items.STORAGE_BLOCKS_GOLD, Tags.Items.STORAGE_BLOCKS_NETHERITE)
                .add(Items.ANCIENT_DEBRIS);
        // Drinks and water containers; anything edible goes in already. Other mods' are optional, so packs without them load.
        tag(InventoryTags.LINED_STORAGE_ACCEPTS).add(Items.POTION, Items.MILK_BUCKET, Items.WATER_BUCKET, Items.HONEY_BOTTLE)
                .addOptional(ResourceIds.of("impactsvitality", "tidebound_canteen"))
                .addOptional(ResourceIds.of("impactsvitality", "wooden_cup"))
                .addOptional(ResourceIds.of("impactsvitality", "wooden_water_bucket"))
                .addOptional(ResourceIds.of("thirstwastaken2", "waterskin"))
                .addOptional(ResourceIds.of("thirstwastaken2", "copper_canteen"))
                .addOptional(ResourceIds.of("thirstwastaken2", "iron_flask"));
    }
}
