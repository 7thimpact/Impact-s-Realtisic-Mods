package com.impact.realisticfood.mixin;

import com.impact.realisticfood.boiling.CauldronPots;
import com.impact.realisticfood.slab.PlainSlabFood;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla cauldrons have no block entity and don't tick, so Food watches their block changes: a water cauldron filled
 * or refilled, a heat source changing under one, and a water cauldron emptied or broken. Plain slabs hold food the
 * same way: using their top, a campfire changing under them, and the slab going away.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    @Inject(method = "onPlace", at = @At("TAIL"))
    private void impactsfood$waterCauldronPlaced(Level level, BlockPos position, BlockState oldState, boolean isMoving, CallbackInfo callback) {
        if (level instanceof ServerLevel serverLevel && CauldronPots.isWaterCauldron(self())) {
            CauldronPots.onWaterCauldronUpdated(serverLevel, position);
        }
    }

    @Inject(method = "neighborChanged", at = @At("HEAD"))
    private void impactsfood$heatChangedBelow(Level level, BlockPos position, Block neighborBlock, BlockPos neighborPosition, boolean isMoving,
                                               CallbackInfo callback) {
        boolean isFromBelow = neighborPosition.equals(position.below());
        if (!isFromBelow || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (CauldronPots.isWaterCauldron(self())) {
            CauldronPots.onWaterCauldronUpdated(serverLevel, position);
        }
        PlainSlabFood.onChangedBelow(serverLevel, position, self());
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void impactsfood$useSlabTop(Level level, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        InteractionResult result = PlainSlabFood.use(self(), level, player, hand, hit);
        if (result != InteractionResult.PASS) {
            callback.setReturnValue(result);
        }
    }

    @Inject(method = "onRemove", at = @At("HEAD"))
    private void impactsfood$waterCauldronRemoved(Level level, BlockPos position, BlockState newState, boolean isMoving, CallbackInfo callback) {
        if (level instanceof ServerLevel serverLevel && PlainSlabFood.isPlainBottomSlab(self())) {
            PlainSlabFood.onSlabChanged(serverLevel, position, newState);
        }
        boolean isStillWater = CauldronPots.isWaterCauldron(newState);
        if (!isStillWater && level instanceof ServerLevel serverLevel && CauldronPots.isWaterCauldron(self())) {
            CauldronPots.onWaterCauldronRemoved(serverLevel, position);
        }
    }

    private BlockState self() {
        return (BlockState) (Object) this;
    }
}
