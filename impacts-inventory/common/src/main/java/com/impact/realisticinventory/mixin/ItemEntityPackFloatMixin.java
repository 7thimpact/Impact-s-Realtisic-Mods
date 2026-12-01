package com.impact.realisticinventory.mixin;

import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.pack.PackEnchantments;
import com.impact.realisticinventory.pack.PackItem;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A dropped pack is heavy: in water it sinks instead of bobbing up like other items. Floating Bag III or more keeps it
 * afloat for {@code packEnchantments.floatSeconds}, then it sinks too.
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityPackFloatMixin extends Entity {
    private static final double SINKING_SPEED = -0.04;
    private static final int TICKS_PER_SECOND = 20;

    @Unique
    private int impactsinventory$ticksAfloat;

    @Shadow
    public abstract ItemStack getItem();

    private ItemEntityPackFloatMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void impactsinventory$sinkHeavyPacks(CallbackInfo callback) {
        ItemStack stack = getItem();
        if (!(stack.getItem() instanceof PackItem) || !isInWater()) {
            return;
        }
        InventoryServerConfig.PackEnchantmentSettings settings = InventoryServerConfig.get().packEnchantments;
        boolean isFloatingBag = PackEnchantments.level(stack, PackEnchantments.Kind.FLOATING_BAG) >= settings.floatingBagFloatsFrom.get();
        if (isFloatingBag && impactsinventory$ticksAfloat < settings.floatSeconds.get() * TICKS_PER_SECOND) {
            impactsinventory$ticksAfloat++;
            return;
        }
        if (getDeltaMovement().y > SINKING_SPEED) {
            setDeltaMovement(getDeltaMovement().with(Direction.Axis.Y, SINKING_SPEED));
        }
    }
}
