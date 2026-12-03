package com.impact.realisticinventory.forge.datagen;

import com.impact.realisticinventory.chest.Chests;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Block loot: the chests, the Leather-Lined Barrel, the Keyed Chests, the Iron Punch Cutter and the Wheelwright's Bench drop themselves (a chest's contents and lock spill out on their own). */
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
            Chests.blocks().forEach(this::dropSelf);
            dropSelf(Wheelwright.bench());
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            List<Block> blocks = new ArrayList<>(Locks.blocks());
            blocks.addAll(Chests.blocks());
            blocks.add(Wheelwright.bench());
            return blocks;
        }
    }
}
