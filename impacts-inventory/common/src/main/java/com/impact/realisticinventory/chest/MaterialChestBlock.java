package com.impact.realisticinventory.chest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.function.Supplier;

/**
 * A chest drawn and opened like vanilla's, with its own texture ({@code impactsinventory:entity/chest/<textureName>}, and
 * {@code _left} and {@code _right} for a double chest). Two of the same block side by side join into a double chest,
 * unless the chest is one that never joins (the Leather-Lined Chest, which is already big).
 */
public class MaterialChestBlock extends ChestBlock {
    private final ChestMaterial material;
    private final String textureName;
    private final boolean canJoin;

    public MaterialChestBlock(ChestMaterial material, String textureName, boolean canJoin, Properties properties,
                              Supplier<BlockEntityType<? extends ChestBlockEntity>> blockEntityType) {
        super(properties, blockEntityType);
        this.material = material;
        this.textureName = textureName;
        this.canJoin = canJoin;
    }

    public ChestMaterial material() {
        return material;
    }

    public String textureName() {
        return textureName;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new MaterialChestBlockEntity(blockEntityType(), position, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState placed = super.getStateForPlacement(context);
        return canJoin || placed == null ? placed : placed.setValue(TYPE, ChestType.SINGLE);
    }

    // Vanilla marks this deprecated for callers only; overriding it is how blocks react to their neighbours.
    @SuppressWarnings("deprecation")
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos position,
                                  BlockPos neighbourPosition) {
        BlockState updated = super.updateShape(state, direction, neighbour, level, position, neighbourPosition);
        return canJoin || !updated.hasProperty(TYPE) ? updated : updated.setValue(TYPE, ChestType.SINGLE);
    }
}
