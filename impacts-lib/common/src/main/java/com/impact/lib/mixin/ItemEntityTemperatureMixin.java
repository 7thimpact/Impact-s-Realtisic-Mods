package com.impact.lib.mixin;

import com.impact.lib.config.LibServerConfig;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.lib.temperature.Surroundings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

/** Items on the ground move toward the air's temperature, or much faster toward the water's when they lie in water, and age. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityTemperatureMixin extends Entity {
    private static final int UPDATE_INTERVAL_TICKS = 20;

    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    public abstract void setItem(ItemStack stack);

    private ItemEntityTemperatureMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void impactslib$exchangeTemperature(CallbackInfo callback) {
        if (level().isClientSide() || isRemoved() || tickCount % UPDATE_INTERVAL_TICKS != 0) {
            return;
        }
        ItemStack stack = getItem();
        if (!ItemTemperatures.needsUpdate(stack)) {
            return;
        }
        CompoundTag tagBefore = stack.getTag() == null ? null : stack.getTag().copy();
        boolean isInWater = isInWater();
        double surroundings = isInWater ? Surroundings.waterAt(level(), blockPosition()) : Surroundings.airAt(level(), blockPosition());
        double speedup = isInWater ? LibServerConfig.get().temperature.waterSpeedup.get() : 1.0;
        ItemStack kept = ItemTemperatures.passTime(stack, surroundings, UPDATE_INTERVAL_TICKS, speedup, level().getGameTime());
        // A copy, so the change reaches clients (the synced item only updates when it's a different stack).
        if (kept != stack || !Objects.equals(kept.getTag(), tagBefore)) {
            setItem(kept.copy());
        }
    }
}
