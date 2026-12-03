package com.impact.realisticinventory.network;

import com.impact.lib.ResourceIds;
import com.impact.lib.network.NetworkChannel;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.hotbar.PocketSwap;
import com.impact.realisticinventory.pack.PackMenus;
import com.impact.realisticinventory.pack.PackSorting;
import com.impact.realisticinventory.pack.WornOn;

/** Inventory's {@code impactsinventory:main} channel. */
public final class InventoryNetwork {
    private static final String PROTOCOL_VERSION = "5";
    private static volatile NetworkChannel channel;

    private InventoryNetwork() {
    }

    /** Creates the channel and registers every message. Called once, during mod construction. */
    public static void create() {
        channel = LoaderPlatform.current().createChannel(ResourceIds.of(InventoryMod.MOD_ID, "main"), PROTOCOL_VERSION);
        channel.registerServerbound(OpenPackMessage.class, OpenPackMessage.CODEC, (message, sender) -> PackMenus.openWornPack(sender, message.place()));
        channel.registerServerbound(SortPackMessage.class, SortPackMessage.CODEC, (message, sender) -> PackSorting.sortOpenPack(sender));
        channel.registerServerbound(PocketSwapMessage.class, PocketSwapMessage.CODEC, (message, sender) -> PocketSwap.request(sender, message.pocket()));
    }

    /** Client side: asks the server to sort the open pack. */
    public static void requestSortPack() {
        channel.sendToServer(new SortPackMessage());
    }

    /** Client side: number key {@code pocket + 1} asks the server to swap the main hand with that pocket. */
    public static void requestPocketSwap(int pocket) {
        channel.sendToServer(new PocketSwapMessage(pocket));
    }

    /** Client side: asks the server to open the pack worn there. */
    public static void requestOpenPack(WornOn place) {
        channel.sendToServer(new OpenPackMessage(place));
    }
}
