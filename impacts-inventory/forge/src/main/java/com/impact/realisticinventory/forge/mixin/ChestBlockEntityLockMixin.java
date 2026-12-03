package com.impact.realisticinventory.forge.mixin;

import com.impact.realisticinventory.lock.KeyedChestBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A locked Keyed Chest (or one whose other half is locked) offers hoppers and pipes no item handler. Forge's chest hands
 * its handler out before anything attached to it is asked, so this is the one place to refuse it.
 */
@Mixin(value = ChestBlockEntity.class, remap = false)
public abstract class ChestBlockEntityLockMixin {
    @Inject(method = "getCapability", at = @At("HEAD"), cancellable = true)
    private <T> void impactsinventory$refuseLockedChest(Capability<T> capability, @Nullable Direction side,
                                                         CallbackInfoReturnable<LazyOptional<T>> callback) {
        boolean isGuardedChest = (Object) this instanceof KeyedChestBlockEntity chest && chest.isGuarded();
        if (isGuardedChest && capability == ForgeCapabilities.ITEM_HANDLER) {
            callback.setReturnValue(LazyOptional.empty());
        }
    }
}
