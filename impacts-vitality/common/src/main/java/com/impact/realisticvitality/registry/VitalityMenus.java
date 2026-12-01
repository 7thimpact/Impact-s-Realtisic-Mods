package com.impact.realisticvitality.registry;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.sewing.SewingTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

/** Vitality's menu types: the Sewing Table's. */
public final class VitalityMenus {
    private static volatile Supplier<MenuType<SewingTableMenu>> sewingTable;

    private VitalityMenus() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        sewingTable = LoaderPlatform.current().registrar(VitalityMod.MOD_ID)
                .register(Registries.MENU, "sewing_table", () -> LoaderPlatform.current().menuType(SewingTableMenu::new));
    }

    public static MenuType<SewingTableMenu> sewingTable() {
        return sewingTable.get();
    }
}
