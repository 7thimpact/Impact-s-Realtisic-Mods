package com.impact.realisticinventory.forge.datagen;

import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.chest.Chests;
import com.impact.realisticinventory.chest.MaterialChestBlock;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * A placed pack and Inventory's chests and barrel are storage, so piglins guard them like a chest. Each material chest
 * needs its material's tool.  Budding amethyst can't be moved in survival,
 * so it doesn't ride on a Wagon's deck either.
 */
final class InventoryBlockTags extends BlockTagsProvider {
    InventoryBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, InventoryMod.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(BlockTags.GUARDED_BY_PIGLINS).add(PlacedPacks.block(), Chests.linedChest(), Chests.linedBarrel());
        tag(BlockTags.MINEABLE_WITH_AXE).add(Wheelwright.bench(), Chests.linedChest(), Chests.linedBarrel());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(Locks.punchCutter());
        for (MaterialChestBlock chest : materialChests()) {
            tag(BlockTags.GUARDED_BY_PIGLINS).add(chest);
            tag(chest.material().isMinedWithPickaxe() ? BlockTags.MINEABLE_WITH_PICKAXE : BlockTags.MINEABLE_WITH_AXE).add(chest);
            switch (chest.material().miningTier) {
                case STONE -> tag(BlockTags.NEEDS_STONE_TOOL).add(chest);
                case DIAMOND -> tag(BlockTags.NEEDS_DIAMOND_TOOL).add(chest);
                default -> {
                }
            }
        }
        tag(InventoryTags.WAGON_DECK_REFUSES).add(Blocks.BUDDING_AMETHYST, Blocks.SPAWNER);
    }

    // The plain material chests and every Keyed Chest.
    private static List<MaterialChestBlock> materialChests() {
        List<MaterialChestBlock> chests = new ArrayList<>(Chests.PLAIN_MATERIALS.stream().map(Chests::plainChest).toList());
        Arrays.stream(KeyedChestKind.values()).map(Locks::keyedChest).forEach(chests::add);
        return chests;
    }
}
