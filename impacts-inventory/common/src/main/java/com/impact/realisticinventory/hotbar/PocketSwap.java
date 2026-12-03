package com.impact.realisticinventory.hotbar;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.inventory.InventoryLocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Number keys 1 to 4 swap the main hand with that pocket. The swap takes {@code hotbar.pocketSwapTicks}: the client
 * lowers the hand out of sight when the key is pressed, and the items change places once the time is up, when vanilla's
 * equip animation raises the new item. A second press during a swap replaces the first. Server side.
 */
public final class PocketSwap {
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    private static final Map<UUID, PendingSwap> PENDING = new HashMap<>();

    private PocketSwap() {
    }

    private record PendingSwap(int pocket, long dueGameTime) {
    }

    /** The player pressed the number key for this pocket (0 to 3). */
    public static void request(ServerPlayer player, int pocket) {
        boolean isValidPocket = pocket >= 0 && pocket < InventoryLayout.POCKET_COUNT;
        if (!isValidPocket || !InventoryLocks.isActiveFor(player) || player.isSpectator()) {
            return;
        }
        long dueGameTime = player.level().getGameTime() + InventoryServerConfig.get().hotbar.pocketSwapTicks.get();
        PENDING.put(player.getUUID(), new PendingSwap(pocket, dueGameTime));
        tick(player);
    }

    /** Every server tick: a swap whose time is up happens. */
    public static void tick(ServerPlayer player) {
        PendingSwap pending = PENDING.get(player.getUUID());
        if (pending == null || player.level().getGameTime() < pending.dueGameTime()) {
            return;
        }
        PENDING.remove(player.getUUID());
        swap(player, pending.pocket());
    }

    public static void forget(ServerPlayer player) {
        PENDING.remove(player.getUUID());
    }

    /** Swaps the main hand with a pocket at once, the way a finished number-key swap does. */
    public static void swap(ServerPlayer player, int pocket) {
        Inventory inventory = player.getInventory();
        int pocketIndex = InventoryLayout.FIRST_POCKET_INDEX + pocket;
        ItemStack fromPocket = inventory.getItem(pocketIndex);
        ItemStack fromHand = inventory.getItem(InventoryLayout.MAIN_HAND_INDEX);
        if (fromPocket.isEmpty() && fromHand.isEmpty()) {
            return;
        }
        player.stopUsingItem();
        inventory.setItem(InventoryLayout.MAIN_HAND_INDEX, fromPocket);
        inventory.setItem(pocketIndex, fromHand);
        player.inventoryMenu.broadcastChanges();
        LOG.debug(InventoryLogCategories.HOTBAR, "pocket swapped", "player", player.getGameProfile().getName(), "pocket", pocket + 1,
                "toMainHand", ResourceIds.itemId(fromPocket.getItem()), "toPocket", ResourceIds.itemId(fromHand.getItem()));
    }
}
