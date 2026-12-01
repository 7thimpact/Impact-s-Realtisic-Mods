package com.impact.realisticinventory.forge.enchantment;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.pack.PackEnchantments;
import net.minecraft.core.registries.Registries;

/** Registers the pack enchantments and hands them to {@link PackEnchantments}. Called once, during mod construction. */
public final class InventoryEnchantments {
    private InventoryEnchantments() {
    }

    public static void register() {
        for (PackEnchantments.Kind kind : PackEnchantments.Kind.values()) {
            PackEnchantments.register(kind, LoaderPlatform.current().registrar(InventoryMod.MOD_ID)
                    .register(Registries.ENCHANTMENT, kind.path(), () -> new PackEnchantment(kind)));
        }
    }
}
