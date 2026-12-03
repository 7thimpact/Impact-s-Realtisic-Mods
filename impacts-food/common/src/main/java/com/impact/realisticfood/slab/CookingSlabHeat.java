package com.impact.realisticfood.slab;

import com.impact.realisticfood.registry.FoodTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * A Cooking Slab is heated by the block right below it: lava, fire or a lit campfire, as listed in
 * {@code #impactsfood:cooking_slab_heat_sources}. Blocks that can be lit (campfires) heat only while lit.
 */
public final class CookingSlabHeat {
    private CookingSlabHeat() {
    }

    public static boolean isHeatedFromBelow(Level level, BlockPos slabPosition) {
        BlockState below = level.getBlockState(slabPosition.below());
        if (!below.is(FoodTags.COOKING_SLAB_HEAT_SOURCES)) {
            return false;
        }
        return !below.hasProperty(BlockStateProperties.LIT) || below.getValue(BlockStateProperties.LIT);
    }
}
