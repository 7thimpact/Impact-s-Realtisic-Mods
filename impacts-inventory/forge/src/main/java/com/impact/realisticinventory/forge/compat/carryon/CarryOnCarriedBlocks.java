package com.impact.realisticinventory.forge.compat.carryon;

import com.impact.realisticinventory.carry.CarriedBlockBackend;
import com.impact.realisticinventory.cart.DeckBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;

import java.util.Optional;

/**
 * Carry On's carried blocks, for Inventory: the block a player carries (its state and its block entity's data), and
 * taking blocks into or out of their arms the way Carry On's own pick-up and placing do. Carry On syncs what a player
 * carries to every client, so the carried weight reads the same on both sides.
 */
public final class CarryOnCarriedBlocks implements CarriedBlockBackend {
    // Carry On's own pick-up sound settings.
    private static final float PICKUP_VOLUME = 1.0F;
    private static final float PICKUP_PITCH = 0.5F;

    @Override
    public Optional<DeckBlock> carriedBlock(Player player) {
        CarryOnData carried = CarryOnDataManager.getCarryData(player);
        if (!carried.isCarrying(CarryOnData.CarryType.BLOCK)) {
            return Optional.empty();
        }
        BlockState state = carried.getBlock();
        BlockEntity blockEntity = carried.getBlockEntity(BlockPos.ZERO);
        CompoundTag blockEntityData = blockEntity == null ? new CompoundTag() : blockEntity.saveWithoutMetadata();
        return Optional.of(new DeckBlock(state, blockEntityData));
    }

    @Override
    public boolean canStartCarrying(Player player) {
        boolean hasEmptyHands = player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
        return hasEmptyHands && !CarryOnDataManager.getCarryData(player).isCarrying();
    }

    @Override
    public void startCarrying(Player player, DeckBlock block) {
        CarryOnData carried = CarryOnDataManager.getCarryData(player);
        carried.setBlock(block.state(), blockEntityFor(block));
        CarryOnDataManager.setCarryData(player, carried);
        player.level().playSound(null, player.blockPosition(), block.state().getSoundType().getBreakSound(), SoundSource.BLOCKS, PICKUP_VOLUME, PICKUP_PITCH);
        player.swing(InteractionHand.MAIN_HAND, true);
    }

    @Override
    public void stopCarrying(Player player) {
        CarryOnData carried = CarryOnDataManager.getCarryData(player);
        carried.clear();
        CarryOnDataManager.setCarryData(player, carried);
    }

    // Carry On keeps a block entity's data by saving a real block entity, so one is made and filled from the deck's copy;
    // a block without one has none to give (Carry On's setBlock takes null for that).
    @Nullable
    private static BlockEntity blockEntityFor(DeckBlock block) {
        if (!(block.state().getBlock() instanceof EntityBlock entityBlock)) {
            return null;
        }
        BlockEntity blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, block.state());
        if (blockEntity != null && !block.blockEntityData().isEmpty()) {
            blockEntity.load(block.blockEntityData());
        }
        return blockEntity;
    }
}
