package com.impact.realisticinventory.forge.compat.jei;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackKind;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Inventory's JEI plugin: info pages on the packs (wearing them on the back or the chest, opening them, pickups, setting
 * them down, upgrades) and on the Ender, Netherite and Frame Packs. The pack recipes are ordinary crafting recipes, so
 * JEI shows them already. JEI finds it on its own.
 */
@JeiPlugin
public final class InventoryJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = ResourceIds.of(InventoryMod.MOD_ID, "jei");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        info(registration, InventoryItems.packs().stream().map(ItemStack::new).toList(), InventoryTranslations.JEI_PACKS_INFO);
        info(registration, List.of(new ItemStack(InventoryItems.pack(PackKind.ENDERPACK))), InventoryTranslations.JEI_ENDER_PACK_INFO);
        info(registration, List.of(new ItemStack(InventoryItems.pack(PackKind.WOOL_BACKPACK)), new ItemStack(InventoryItems.pack(PackKind.WOOL_DUFFLE_BAG))),
                InventoryTranslations.JEI_WOOL_BAGS_INFO);
        info(registration, List.of(new ItemStack(InventoryItems.pack(PackKind.LARGE_BACKPACK))), InventoryTranslations.JEI_LARGE_BACKPACK_INFO);
    }

    private static void info(IRecipeRegistration registration, List<ItemStack> stacks, String translationKey) {
        registration.addIngredientInfo(stacks, VanillaTypes.ITEM_STACK, Component.translatable(translationKey));
    }
}
