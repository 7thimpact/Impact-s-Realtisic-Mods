package com.impact.realisticinventory.pack;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.CreativeTabs;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.Carts;
import com.impact.realisticinventory.chest.Chests;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Inventory's items: the bags, the old packs they replaced (hidden), and the creative tab. */
public final class InventoryItems {
    private static final Map<PackKind, Supplier<PackItem>> PACKS = new EnumMap<>(PackKind.class);
    private static final Map<RetiredPack, Supplier<RetiredPackItem>> RETIRED_PACKS = new EnumMap<>(RetiredPack.class);

    private InventoryItems() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(InventoryMod.MOD_ID);
        for (PackKind kind : PackKind.values()) {
            PACKS.put(kind, registrar.register(Registries.ITEM, kind.itemPath(), () -> PackItem.create(kind)));
        }
        for (RetiredPack retired : RetiredPack.values()) {
            RETIRED_PACKS.put(retired, registrar.register(Registries.ITEM, retired.itemPath(), () -> new RetiredPackItem(retired)));
        }
        CreativeTabs.register(InventoryMod.MOD_ID, () -> new ItemStack(leatherBackpack()), InventoryItems::creativeTabItems);
    }

    public static PackItem slingBag() {
        return pack(PackKind.SLING_BAG);
    }

    public static PackItem leatherBackpack() {
        return pack(PackKind.LEATHER_BACKPACK);
    }

    public static RetiredPackItem retired(RetiredPack retired) {
        return RETIRED_PACKS.get(retired).get();
    }

    public static List<Item> retiredPacks() {
        return Arrays.stream(RetiredPack.values()).<Item>map(InventoryItems::retired).toList();
    }

    public static PackItem pack(PackKind kind) {
        return PACKS.get(kind).get();
    }

    /** The bags, then the carts and the rest. The old packs stay out of it. */
    public static List<Item> creativeTabItems() {
        List<Item> items = new ArrayList<>(packs());
        items.addAll(Carts.bodies());
        items.addAll(Carts.items());
        items.addAll(Chests.items());
        items.addAll(Locks.items());
        items.addAll(Wheelwright.items());
        return items;
    }

    public static List<Item> packs() {
        return Arrays.stream(PackKind.values()).<Item>map(InventoryItems::pack).toList();
    }
}
