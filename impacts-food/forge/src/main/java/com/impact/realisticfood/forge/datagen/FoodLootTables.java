package com.impact.realisticfood.forge.datagen;

import com.impact.realisticfood.slab.CookingSlabBlockEntity;
import com.impact.realisticfood.slab.CookingSlabs;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyNbtFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.List;
import java.util.Set;

/** Block loot: a Cooking Slab drops itself with its wear, so a picked-up slab is as worn as it was. */
final class FoodLootTables {
    private static final String ITEM_WEAR_PATH = "BlockEntityTag." + CookingSlabBlockEntity.WEAR_KEY;

    private FoodLootTables() {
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
            CookingSlabs.blocks().forEach(slab -> add(slab, keepingWear(slab)));
        }

        private LootTable.Builder keepingWear(Block slab) {
            return LootTable.lootTable().withPool(applyExplosionCondition(slab, LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(slab)
                            .apply(CopyNbtFunction.copyData(ContextNbtProvider.BLOCK_ENTITY).copy(CookingSlabBlockEntity.WEAR_KEY, ITEM_WEAR_PATH)))));
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return CookingSlabs.blocks();
        }
    }
}
