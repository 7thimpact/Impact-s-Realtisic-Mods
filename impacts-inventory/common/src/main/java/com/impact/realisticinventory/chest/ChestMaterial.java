package com.impact.realisticinventory.chest;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * What a chest is made of. Each material chest is as strong as its material's block (a wooden one as a vanilla
 * chest); obsidian and netherite ones shrug off explosions, and netherite ones (as items) also fire and lava.
 */
public enum ChestMaterial {
    WOOD("wood", 2.5F, 2.5F, MiningTier.HAND, false, false),
    STONE("stone", 1.5F, 6.0F, MiningTier.WOOD, false, false),
    IRON("iron", 5.0F, 6.0F, MiningTier.STONE, false, false),
    OBSIDIAN("obsidian", 50.0F, 1200.0F, MiningTier.DIAMOND, true, false),
    NETHERITE("netherite", 50.0F, 1200.0F, MiningTier.DIAMOND, true, true);

    /** The least a pickaxe (or nothing, for wood) must be to get the chest back. */
    public enum MiningTier {
        HAND, WOOD, STONE, DIAMOND
    }

    public final String path;
    public final float hardness;
    public final float blastResistance;
    public final MiningTier miningTier;
    public final boolean isBlastProof;
    public final boolean isFireproof;

    ChestMaterial(String path, float hardness, float blastResistance, MiningTier miningTier, boolean isBlastProof, boolean isFireproof) {
        this.path = path;
        this.hardness = hardness;
        this.blastResistance = blastResistance;
        this.miningTier = miningTier;
        this.isBlastProof = isBlastProof;
        this.isFireproof = isFireproof;
    }

    public boolean isMinedWithPickaxe() {
        return this != WOOD;
    }

    /** The block properties of a chest of this material. */
    public BlockBehaviour.Properties blockProperties() {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().strength(hardness, blastResistance);
        return switch (this) {
            case WOOD -> properties.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).ignitedByLava();
            case STONE -> properties.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops();
            case IRON -> properties.mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).sound(SoundType.METAL)
                    .requiresCorrectToolForDrops();
            case OBSIDIAN -> properties.mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops();
            case NETHERITE -> properties.mapColor(MapColor.COLOR_BLACK).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
        };
    }
}
