package com.impact.realisticinventory.forge.datagen;

import com.impact.realisticinventory.InventoryMod;
import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.chest.ChestMaterial;
import com.impact.realisticinventory.chest.Chests;
import com.impact.realisticinventory.chest.MaterialChestBlock;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.pack.PlacedPacks;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

/**
 * Block states: the placed pack's (its block entity draws the pack, so the block model only names the texture for
 * breaking particles), the chests' (drawn by vanilla's chest renderer, so again only particles), the Leather-Lined
 * Barrel's, and the Iron Punch Cutter and Wheelwright's Bench, turned to face the player who placed them.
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
            chestModel(Locks.keyedChest(kind));
        }
        Chests.PLAIN_MATERIALS.forEach(material -> chestModel(Chests.plainChest(material)));
        chestModel(Chests.linedChest());
        linedBarrel();
        ModelFile cutter = models().cubeBottomTop("iron_punch_cutter", mcLoc("block/smooth_stone_slab_side"), mcLoc("block/smooth_stone"),
                modLoc("block/iron_punch_cutter_top"));
        horizontalBlock(Locks.punchCutter(), cutter);
        ModelFile bench = models().orientableWithBottom(Wheelwright.BENCH_PATH, modLoc("block/wheelwrights_bench_side"), modLoc("block/wheelwrights_bench_front"),
                mcLoc("block/spruce_planks"), modLoc("block/wheelwrights_bench_top"));
        horizontalBlock(Wheelwright.bench(), bench);
    }

    // A chest is drawn by its block entity renderer; its block model only gives the breaking particles.
    private void chestModel(MaterialChestBlock chest) {
        String path = ResourceIds.blockId(chest).getPath();
        ModelFile particlesOnly = models().getBuilder(path).texture("particle", mcLoc(chestParticle(chest.material())));
        getVariantBuilder(chest).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(particlesOnly).build(),
                ChestBlock.FACING, ChestBlock.TYPE, ChestBlock.WATERLOGGED);
    }

    static String chestParticle(ChestMaterial material) {
        return switch (material) {
            case WOOD -> "block/oak_planks";
            case STONE -> "block/stone";
            case IRON -> "block/iron_block";
            case OBSIDIAN -> "block/obsidian";
            case NETHERITE -> "block/netherite_block";
        };
    }

    // A barrel's sides and bottom with a leather-lined lid, turned to face like vanilla's barrel.
    private void linedBarrel() {
        String path = Chests.LINED_BARREL_PATH;
        ModelFile closed = models().cubeBottomTop(path, mcLoc("block/barrel_side"), mcLoc("block/barrel_bottom"), modLoc("block/" + path + "_top"));
        ModelFile open = models().cubeBottomTop(path + "_open", mcLoc("block/barrel_side"), mcLoc("block/barrel_bottom"), modLoc("block/" + path + "_top_open"));
        getVariantBuilder(Chests.linedBarrel()).forAllStates(state -> {
            Direction facing = state.getValue(BarrelBlock.FACING);
            int xRotation = facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90;
            int yRotation = facing.getAxis().isVertical() ? 0 : ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder().modelFile(state.getValue(BarrelBlock.OPEN) ? open : closed).rotationX(xRotation).rotationY(yRotation).build();
        });
    }
}
