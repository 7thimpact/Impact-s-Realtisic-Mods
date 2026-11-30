package com.impact.lib.mixin;

import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The two halves of a double chest, so each half's temperature can catch up on its own. */
@Mixin(CompoundContainer.class)
public interface CompoundContainerAccessor {
    @Accessor("container1")
    Container impactslib$firstHalf();

    @Accessor("container2")
    Container impactslib$secondHalf();
}
