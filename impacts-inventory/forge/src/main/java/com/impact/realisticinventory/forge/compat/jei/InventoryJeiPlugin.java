package com.impact.realisticinventory.forge.compat.jei;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import com.impact.realisticinventory.wheelwright.WheelwrightMenu;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

/**
 * Inventory's JEI plugin: the Wheelwright's Bench's recipes (and moving them into its grid), and info pages on the
 * bench, the packs (wearing them on the back or the chest, opening them, pickups, setting them down, upgrades) and on
 * the Ender, Wool and Large packs. The pack recipes are ordinary crafting recipes, so JEI shows them already. JEI finds
 * it on its own.
 */
@JeiPlugin
public final class InventoryJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = ResourceIds.of(InventoryMod.MOD_ID, "jei");
    private static final int HAND_SLOT_COUNT = 2;

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new WheelwrightCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipes = Minecraft.getInstance().level.getRecipeManager();
        registration.addRecipes(InventoryJeiRecipeTypes.WHEELWRIGHT, recipes.getAllRecipesFor(Wheelwright.recipeType()));
        info(registration, List.of(new ItemStack(Wheelwright.benchItem())), InventoryTranslations.JEI_WHEELWRIGHT_INFO);
        info(registration, InventoryItems.packs().stream().map(ItemStack::new).toList(), InventoryTranslations.JEI_PACKS_INFO);
        info(registration, List.of(new ItemStack(InventoryItems.pack(PackKind.ENDERPACK))), InventoryTranslations.JEI_ENDER_PACK_INFO);
        info(registration, List.of(new ItemStack(InventoryItems.pack(PackKind.WOOL_BACKPACK)), new ItemStack(InventoryItems.pack(PackKind.WOOL_DUFFLE_BAG))),
                InventoryTranslations.JEI_WOOL_BAGS_INFO);
        info(registration, List.of(new ItemStack(InventoryItems.pack(PackKind.LARGE_BACKPACK))), InventoryTranslations.JEI_LARGE_BACKPACK_INFO);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Wheelwright.benchItem()), InventoryJeiRecipeTypes.WHEELWRIGHT);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        int firstPlayerSlot = WheelwrightMenu.BENCH_SLOT_COUNT;
        int playerSlotCount = InventoryLayout.POCKET_COUNT + HAND_SLOT_COUNT;
        registration.addRecipeTransferHandler(WheelwrightMenu.class, Wheelwright.menuType(), InventoryJeiRecipeTypes.WHEELWRIGHT,
                WheelwrightMenu.FIRST_GRID_SLOT, WheelwrightMenu.GRID_SLOT_COUNT, firstPlayerSlot, playerSlotCount);
    }

    private static void info(IRecipeRegistration registration, List<ItemStack> stacks, String translationKey) {
        registration.addIngredientInfo(stacks, VanillaTypes.ITEM_STACK, Component.translatable(translationKey));
    }
}
