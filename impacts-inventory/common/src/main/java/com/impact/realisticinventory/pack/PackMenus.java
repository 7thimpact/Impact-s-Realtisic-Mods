package com.impact.realisticinventory.pack;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

/** The pack menu's type, and opening a worn pack (B for the back one, N for the chest one, or the buttons by the main hand). */
public final class PackMenus {
    private static final int MINIMUM_SLOTS = 1;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    private static Supplier<MenuType<PackMenu>> packMenuType;

    private PackMenus() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        packMenuType = LoaderPlatform.current().registrar(InventoryMod.MOD_ID)
                .register(Registries.MENU, "pack", () -> LoaderPlatform.current().menuTypeWithData(PackMenus::createClientMenu));
    }

    public static MenuType<PackMenu> packMenuType() {
        return packMenuType.get();
    }

    /**
     * Server: opens the worn packs, the way the player asked (B for the back, N for the chest). An Ender Pack worn
     * there opens the Ender Chest. Otherwise every holding pack worn opens in one screen, the back pack first, each
     * keeping its own items. Nothing happens without a pack worn there.
     */
    public static void openWornPack(ServerPlayer player, WornOn place) {
        Optional<ItemStack> askedPack = WornPack.of(player, place);
        String placeName = place.name().toLowerCase(Locale.ROOT);
        if (askedPack.isEmpty() || !WornPack.arePacksEnabled()) {
            LOG.debug(InventoryLogCategories.PACKS, "pack open refused", "player", player.getGameProfile().getName(), "on", placeName,
                    "reason", askedPack.isEmpty() ? "no pack worn" : "packs disabled");
            return;
        }
        if (((PackItem) askedPack.get().getItem()).kind().opensEnderChest()) {
            EnderPacks.openEnderChest(player, player.blockPosition(), "worn on " + placeName);
            return;
        }
        List<PackSection> sections = new ArrayList<>();
        for (WornOn wornOn : WornOn.values()) {
            WornPack.of(player, wornOn).filter(pack -> !((PackItem) pack.getItem()).kind().opensEnderChest())
                    .ifPresent(pack -> sections.add(wornSection(player, wornOn, pack)));
        }
        Component title = sections.size() == 1 ? sections.get(0).name() : Component.translatable(InventoryTranslations.WORN_PACKS_TITLE);
        open(player, sections, title);
        LOG.debug(InventoryLogCategories.PACKS, "pack opened", "player", player.getGameProfile().getName(), "on", placeName,
                "packs", sections.size(), "slots", sections.stream().mapToInt(PackSection::slotCount).sum());
    }

    /** Server: opens a placed pack, like a small chest (a placed Ender Pack, like an ender chest). */
    public static void openPlacedPack(ServerPlayer player, PlacedPackBlockEntity placedPack) {
        ItemStack pack = placedPack.pack();
        if (pack.isEmpty()) {
            return;
        }
        if (((PackItem) pack.getItem()).kind().opensEnderChest()) {
            EnderPacks.openEnderChest(player, placedPack.getBlockPos(), "placed");
            return;
        }
        open(player, List.of(new PackSection(pack.getHoverName(), placedPack)), pack.getHoverName());
        LOG.debug(InventoryLogCategories.PACKS, "placed pack opened", "player", player.getGameProfile().getName(),
                "item", ResourceIds.itemId(pack.getItem()), "pos", placedPack.getBlockPos());
    }

    private static PackSection wornSection(ServerPlayer player, WornOn place, ItemStack pack) {
        int slotCount = WornPack.slotCount(pack);
        handOutItemsBeyondSize(player, pack, slotCount);
        NonNullList<ItemStack> slots = PackContents.read(pack, slotCount, new ArrayList<>());
        return new PackSection(pack.getHoverName(), new PackContainer(player, place, pack, slots));
    }

    // The client builds the same sections from their sizes and names.
    private static void open(ServerPlayer player, List<PackSection> sections, Component title) {
        SimpleMenuProvider menuProvider = new SimpleMenuProvider((containerId, playerInventory, menuPlayer) ->
                new PackMenu(containerId, playerInventory, sections), title);
        LoaderPlatform.current().openMenuWithData(player, menuProvider, buffer -> {
            buffer.writeVarInt(sections.size());
            sections.forEach(section -> {
                buffer.writeVarInt(section.slotCount());
                buffer.writeComponent(section.name());
            });
        });
    }

    // Trimmed and written back first, so handing the extra items out (which may fill the pack) can't be overwritten.
    private static void handOutItemsBeyondSize(ServerPlayer player, ItemStack pack, int slotCount) {
        List<ItemStack> itemsBeyondSize = new ArrayList<>();
        NonNullList<ItemStack> slots = PackContents.read(pack, slotCount, itemsBeyondSize);
        if (itemsBeyondSize.isEmpty()) {
            return;
        }
        PackContents.write(pack, slots);
        PackOverflow.handOut(player, itemsBeyondSize);
    }

    private static PackMenu createClientMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        int sectionCount = Mth.clamp(extraData.readVarInt(), 1, WornOn.values().length);
        List<PackSection> sections = new ArrayList<>();
        for (int section = 0; section < sectionCount; section++) {
            int slotCount = Mth.clamp(extraData.readVarInt(), MINIMUM_SLOTS, PackRules.MAXIMUM_SLOTS);
            sections.add(new PackSection(extraData.readComponent(), new SimpleContainer(slotCount)));
        }
        return new PackMenu(containerId, playerInventory, sections);
    }
}
