package com.impact.lib.forge.compat.jei;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.crafting.ToolCraftingRecipe;
import com.impact.lib.grinding.Grinding;
import java.util.Optional;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

/** Lib's JEI plugin: the shared Tool Crafting and Grinding categories, filled from the live recipe set. JEI finds it on its own. */
@JeiPlugin
public final class LibJeiPlugin implements IModPlugin {
    private static final int PLAYER_SLOT_COUNT = 36;
    // The Crafting Table: its result, then the 3x3 grid (1 to 9), then the player's slots from 10.
    private static final ToolCraftingTransferInfo.Grid CRAFTING_TABLE_GRID = new ToolCraftingTransferInfo.Grid(1, 3, 3, 10, PLAYER_SLOT_COUNT);
    // The player's own menu: its result, the 2x2 grid (1 to 4), the armor, then the player's slots from 9.
    private static final ToolCraftingTransferInfo.Grid INVENTORY_GRID = new ToolCraftingTransferInfo.Grid(InventoryMenu.CRAFT_SLOT_START, 2, 2,
            InventoryMenu.INV_SLOT_START, PLAYER_SLOT_COUNT);
    private static final ResourceLocation PLUGIN_ID = ResourceIds.of(ImpactsLib.MOD_ID, "jei");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new ToolCraftingCategory(guiHelper), new GrindingCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipes = Minecraft.getInstance().level.getRecipeManager();
        registration.addRecipes(LibJeiRecipeTypes.TOOL_CRAFTING, toolRecipes(recipes));
        registration.addRecipes(LibJeiRecipeTypes.GRINDING, recipes.getAllRecipesFor(Grinding.recipeType()));
    }

    /**
     * Tool recipes show in the vanilla recipe book, so JEI's plain Crafting page would list them too, without their
     * tools. They're shown only on the Tool Crafting page.
     */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        List<CraftingRecipe> toolRecipes = List.copyOf(toolRecipes(Minecraft.getInstance().level.getRecipeManager()));
        if (!toolRecipes.isEmpty()) {
            runtime.getRecipeManager().hideRecipes(RecipeTypes.CRAFTING, toolRecipes);
        }
    }

    private static List<ToolCraftingRecipe> toolRecipes(RecipeManager recipes) {
        return recipes.getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(ToolCraftingRecipe.class::isInstance)
                .map(ToolCraftingRecipe.class::cast)
                .toList();
    }

    /** JEI's + button fills the Crafting Table's grid and the player's 2x2 grid from the Tool Crafting page. */
    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(ToolCraftingTransferInfo.forGrid(CraftingMenu.class, Optional.of(MenuType.CRAFTING), CRAFTING_TABLE_GRID));
        registration.addRecipeTransferHandler(ToolCraftingTransferInfo.forGrid(InventoryMenu.class, Optional.empty(), INVENTORY_GRID));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(LibJeiRecipeTypes.TOOL_CRAFTING, Items.CRAFTING_TABLE);
        registration.addRecipeCatalysts(LibJeiRecipeTypes.GRINDING, Grinding.woodenBowl(), Grinding.stoneBowl(), Grinding.woodenStick(), Grinding.stoneStick());
    }
}
