package com.impact.lib.forge.compat.jei;

import com.impact.lib.crafting.ToolCraftingGridLayout;
import com.impact.lib.crafting.ToolCraftingRecipe;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.Optional;

/**
 * JEI's + button on the Tool Crafting page for one kind of crafting menu: the shape's ingredients go in their places and
 * each tool in a free grid slot ({@link ToolCraftingGridLayout}), taken from the player's slots. Other mods register
 * their own grids with {@link #forGrid} (Crafting does, for its Makeshift Tables).
 */
public final class ToolCraftingTransferInfo<C extends AbstractContainerMenu> implements IRecipeTransferInfo<C, ToolCraftingRecipe> {
    private final Class<? extends C> menuClass;
    private final Optional<MenuType<C>> menuType;
    private final Grid grid;

    /** The menu's crafting grid: its first slot, its size, and where the player's slots start (36 of them follow). */
    public record Grid(int firstSlot, int width, int height, int firstInventorySlot, int inventorySlotCount) {
    }

    private ToolCraftingTransferInfo(Class<? extends C> menuClass, Optional<MenuType<C>> menuType, Grid grid) {
        this.menuClass = menuClass;
        this.menuType = menuType;
        this.grid = grid;
    }

    /** A transfer for a menu with a crafting grid; the menu type is empty for the player's own inventory menu. */
    public static <C extends AbstractContainerMenu> ToolCraftingTransferInfo<C> forGrid(Class<? extends C> menuClass,
                                                                                        Optional<MenuType<C>> menuType, Grid grid) {
        return new ToolCraftingTransferInfo<>(menuClass, menuType, grid);
    }

    @Override
    public Class<? extends C> getContainerClass() {
        return menuClass;
    }

    @Override
    public Optional<MenuType<C>> getMenuType() {
        return menuType;
    }

    @Override
    public RecipeType<ToolCraftingRecipe> getRecipeType() {
        return LibJeiRecipeTypes.TOOL_CRAFTING;
    }

    /** Only recipes that fit this grid, tools included. */
    @Override
    public boolean canHandle(C menu, ToolCraftingRecipe recipe) {
        return ToolCraftingGridLayout.gridIndexes(recipe, grid.width(), grid.height()).isPresent();
    }

    @Override
    public List<Slot> getRecipeSlots(C menu, ToolCraftingRecipe recipe) {
        return ToolCraftingGridLayout.gridIndexes(recipe, grid.width(), grid.height()).orElse(List.of()).stream()
                .map(gridIndex -> menu.getSlot(grid.firstSlot() + gridIndex))
                .toList();
    }

    @Override
    public List<Slot> getInventorySlots(C menu, ToolCraftingRecipe recipe) {
        return menu.slots.subList(grid.firstInventorySlot(), grid.firstInventorySlot() + grid.inventorySlotCount());
    }
}
