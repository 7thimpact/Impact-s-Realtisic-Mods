package com.impact.realisticinventory.forge.compat.jei;

import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import com.impact.realisticinventory.wheelwright.WheelwrightRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Recipes made at the Wheelwright's Bench, laid out like JEI's own crafting table page: the 3x3 grid, an arrow and the result. */
final class WheelwrightCategory implements IRecipeCategory<WheelwrightRecipe> {
    // JEI's crafting grid helper puts the grid at the left and the result at (95, 19), on a 116 by 54 page.
    private static final int WIDTH = 116;
    private static final int HEIGHT = 54;
    private static final int ARROW_X = 61;
    private static final int ARROW_Y = 19;

    private final IDrawable icon;
    private final ICraftingGridHelper gridHelper;

    WheelwrightCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableItemStack(new ItemStack(Wheelwright.benchItem()));
        gridHelper = guiHelper.createCraftingGridHelper();
    }

    @Override
    public RecipeType<WheelwrightRecipe> getRecipeType() {
        return InventoryJeiRecipeTypes.WHEELWRIGHT;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(InventoryTranslations.JEI_WHEELWRIGHT);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, WheelwrightRecipe recipe, IFocusGroup focuses) {
        gridHelper.createAndSetIngredients(builder, recipe.getIngredients(), recipe.getWidth(), recipe.getHeight());
        gridHelper.createAndSetOutputs(builder, List.of(recipe.getResultItem(registryAccess())));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, WheelwrightRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(ARROW_X, ARROW_Y);
    }

    private static RegistryAccess registryAccess() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level == null ? RegistryAccess.EMPTY : minecraft.level.registryAccess();
    }
}
