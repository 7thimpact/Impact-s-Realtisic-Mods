package com.impact.lib.mixin;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A smithing upgrade's base and addition (vanilla lists no ingredients for it), so its result's weight includes both. */
@Mixin(SmithingTransformRecipe.class)
public interface SmithingTransformRecipeAccessor {
    @Accessor("base")
    Ingredient impactslib$base();

    @Accessor("addition")
    Ingredient impactslib$addition();
}
