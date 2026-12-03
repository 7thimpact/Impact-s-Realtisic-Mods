package com.impact.realisticinventory.forge.datagen;

import com.impact.realisticinventory.lock.Locks;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;

/** Block loot: the Keyed Chests and the Iron Punch Cutter drop themselves (a chest's contents and lock spill out on their own). */
final class InventoryLootTables {
    private InventoryLootTables() {
    }

    static LootTableProvider create(PackOutput output) {
        return new LootTableProvider(output, Set.of(), List.of(new LootTableProvider.SubProviderEntry(BlockDrops::new, LootContextParamSets.BLOCK)));
    }

    private static final class BlockDrops extends BlockLootSubProvider {
        private BlockDrops() {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags());
        }

        @Override
        protected void generate() {
            Locks.blocks().forEach(this::dropSelf);
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return Locks.blocks();
        }
    }
}
