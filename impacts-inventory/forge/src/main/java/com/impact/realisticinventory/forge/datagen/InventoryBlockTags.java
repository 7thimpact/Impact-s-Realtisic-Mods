package com.impact.realisticinventory.forge.datagen;

import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.pack.InventoryTags;
import com.impact.realisticinventory.pack.PlacedPacks;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * A placed pack is storage, so piglins guard it like a chest or a barrel. Budding amethyst can't be moved in survival,
 * so it doesn't ride on a Wagon's deck either.
 */
final class InventoryBlockTags extends BlockTagsProvider {
    InventoryBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, InventoryMod.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(BlockTags.GUARDED_BY_PIGLINS).add(PlacedPacks.block(), Locks.keyedChest(KeyedChestKind.WOODEN));
        tag(BlockTags.MINEABLE_WITH_AXE).add(Locks.keyedChest(KeyedChestKind.WOODEN), Wheelwright.bench());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(Locks.keyedChest(KeyedChestKind.NETHERITE), Locks.keyedChest(KeyedChestKind.OBSIDIAN), Locks.punchCutter());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(Locks.keyedChest(KeyedChestKind.NETHERITE), Locks.keyedChest(KeyedChestKind.OBSIDIAN));
        tag(InventoryTags.WAGON_DECK_REFUSES).add(Blocks.BUDDING_AMETHYST, Blocks.SPAWNER);
    }
}
