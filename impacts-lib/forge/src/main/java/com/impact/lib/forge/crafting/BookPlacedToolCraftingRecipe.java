package com.impact.lib.forge.crafting;

import com.impact.lib.crafting.Byproduct;
import com.impact.lib.crafting.CraftRemainder;
import com.impact.lib.crafting.ToolCraftingBookLayout;
import com.impact.lib.crafting.ToolCraftingRecipe;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.IShapedRecipe;

import java.util.List;
import java.util.Optional;

/**
 * A tool-crafting recipe the recipe book places cell by cell: Forge's book reads a recipe's width and height from
 * {@link IShapedRecipe}, and these come from the recipe's {@link ToolCraftingBookLayout}.
 */
public final class BookPlacedToolCraftingRecipe extends ToolCraftingRecipe implements IShapedRecipe<CraftingContainer> {
    public BookPlacedToolCraftingRecipe(CraftingRecipe shape, List<Ingredient> tools, int toolDamage, List<Byproduct> byproducts,
                                        List<CraftRemainder> remainders, int craftTicks, Optional<Ingredient> nbtSource) {
        super(shape, tools, toolDamage, byproducts, remainders, craftTicks, nbtSource);
    }

    @Override
    public int getRecipeWidth() {
        return bookLayout().map(ToolCraftingBookLayout::width).orElse(ToolCraftingBookLayout.LARGEST_GRID_SIZE);
    }

    @Override
    public int getRecipeHeight() {
        return bookLayout().map(ToolCraftingBookLayout::height).orElse(ToolCraftingBookLayout.LARGEST_GRID_SIZE);
    }
}
