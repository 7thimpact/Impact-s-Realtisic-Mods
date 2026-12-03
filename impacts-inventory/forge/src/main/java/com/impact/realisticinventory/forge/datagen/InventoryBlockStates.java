package com.impact.realisticinventory.forge.datagen;

import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.pack.PlacedPacks;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

/**
 * Block states: the placed pack's (its block entity draws the pack, so the block model only names the texture for
 * breaking particles), and the Keyed Chests, Iron Punch Cutter and Wheelwright's Bench, turned to face the player who
 * placed them.
 */
final class InventoryBlockStates extends BlockStateProvider {
    private static final String PARTICLE_TEXTURE = "block/brown_wool";

    InventoryBlockStates(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, InventoryMod.MOD_ID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        ModelFile particlesOnly = models().getBuilder("placed_pack").texture("particle", mcLoc(PARTICLE_TEXTURE));
        getVariantBuilder(PlacedPacks.block()).forAllStates(state -> ConfiguredModel.builder().modelFile(particlesOnly).build());
        for (KeyedChestKind kind : KeyedChestKind.values()) {
            String sideTexture = keyedChestSide(kind);
            ModelFile chest = models().orientable(kind.path, mcLoc(sideTexture), modLoc("block/" + kind.path + "_front"), mcLoc(sideTexture));
            horizontalBlock(Locks.keyedChest(kind), chest);
        }
        ModelFile cutter = models().cubeBottomTop("iron_punch_cutter", mcLoc("block/smooth_stone_slab_side"), mcLoc("block/smooth_stone"),
                modLoc("block/iron_punch_cutter_top"));
        horizontalBlock(Locks.punchCutter(), cutter);
        ModelFile bench = models().orientableWithBottom(Wheelwright.BENCH_PATH, modLoc("block/wheelwrights_bench_side"), modLoc("block/wheelwrights_bench_front"),
                mcLoc("block/spruce_planks"), modLoc("block/wheelwrights_bench_top"));
        horizontalBlock(Wheelwright.bench(), bench);
    }

    // The sides and top are vanilla's own block textures; only the front with its keyhole is Inventory's.
    private static String keyedChestSide(KeyedChestKind kind) {
        return switch (kind) {
            case WOODEN -> "block/oak_planks";
            case NETHERITE -> "block/netherite_block";
            case OBSIDIAN -> "block/obsidian";
        };
    }
}
