package com.impact.realisticinventory.hotbar;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.inventory.InventoryLocks;
import com.impact.realisticinventory.pack.WornPack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * The hands refill themselves: when a hand's stack runs out because it was used up (the last block placed, the last
 * food eaten, a snowball thrown, a tool broken), the same item from the pockets, then a worn pack, takes its place
 * ({@code hotbar.autoRefill}). Watched once a tick: a hand that went empty while that item left the player's
 * inventory, cursor and crafting grid altogether was used up; one that was dropped, swapped or moved wasn't. Nothing
 * refills while another menu is open (moving items into a chest), for creative players, or for an item tossed this tick.
 */
public final class HandRefill {
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    // Server thread only. Keyed by player object, so a player who respawns or leaves starts afresh.
    private static final Map<Player, HandsSeen> LAST_SEEN = new WeakHashMap<>();

    private HandRefill() {
    }

    /** What a hand held at the end of the last tick, and how many of that item the player carried then. */
    private record HandSeen(ItemStack held, int carriedCount) {
        private static final HandSeen EMPTY = new HandSeen(ItemStack.EMPTY, 0);
    }

    private static final class HandsSeen {
        private final Map<InteractionHand, HandSeen> byHand = new EnumMap<>(InteractionHand.class);
        private boolean wasItemTossed;
    }

    /** Server, at the end of each player tick. */
    public static void tick(ServerPlayer player) {
        HandsSeen seen = LAST_SEEN.computeIfAbsent(player, newPlayer -> new HandsSeen());
        boolean canRefill = InventoryServerConfig.get().hotbar.isAutoRefillOn.get() && InventoryLocks.isActiveFor(player)
                && player.isAlive() && player.containerMenu == player.inventoryMenu && !seen.wasItemTossed;
        for (InteractionHand hand : InteractionHand.values()) {
            HandSeen before = seen.byHand.getOrDefault(hand, HandSeen.EMPTY);
            if (canRefill && wasUsedUp(player, hand, before)) {
                refill(player, hand, before.held());
            }
            ItemStack heldNow = player.getItemInHand(hand);
            seen.byHand.put(hand, new HandSeen(heldNow.copy(), heldNow.isEmpty() ? 0 : carriedCount(player, sameKindAs(heldNow))));
        }
        seen.wasItemTossed = false;
    }

    /** Server: the player dropped an item this tick (Q, or out of a screen), so an emptied hand was emptied on purpose. */
    public static void onItemTossed(Player player) {
        HandsSeen seen = LAST_SEEN.get(player);
        if (seen != null) {
            seen.wasItemTossed = true;
        }
    }

    // Empty now, and fewer of the item carried than before: it was used, not moved.
    private static boolean wasUsedUp(ServerPlayer player, InteractionHand hand, HandSeen before) {
        boolean isEmptiedNow = !before.held().isEmpty() && player.getItemInHand(hand).isEmpty();
        return isEmptiedNow && carriedCount(player, sameKindAs(before.held())) < before.carriedCount();
    }

    private static void refill(ServerPlayer player, InteractionHand hand, ItemStack usedUp) {
        Predicate<ItemStack> isSameKind = sameKindAs(usedUp);
        String from = "pocket";
        Optional<ItemStack> refill = takeFromPockets(player.getInventory(), isSameKind);
        if (refill.isEmpty()) {
            from = "pack";
            refill = WornPack.takeFirstMatching(player, isSameKind);
        }
        if (refill.isEmpty()) {
            return;
        }
        player.setItemInHand(hand, refill.get());
        LOG.debug(InventoryLogCategories.HOTBAR, "hand refilled", "player", player.getGameProfile().getName(),
                "hand", hand == InteractionHand.MAIN_HAND ? "main" : "off", "item", ResourceIds.itemId(refill.get().getItem()),
                "count", refill.get().getCount(), "from", from);
    }

    private static Optional<ItemStack> takeFromPockets(Inventory inventory, Predicate<ItemStack> isSameKind) {
        for (int pocket = InventoryLayout.FIRST_POCKET_INDEX; pocket <= InventoryLayout.LAST_POCKET_INDEX; pocket++) {
            ItemStack inPocket = inventory.getItem(pocket);
            if (!inPocket.isEmpty() && isSameKind.test(inPocket)) {
                inventory.setItem(pocket, ItemStack.EMPTY);
                return Optional.of(inPocket);
            }
        }
        return Optional.empty();
    }

    // Tools and armor match by item alone (another pickaxe, however worn); everything else by item and NBT.
    private static Predicate<ItemStack> sameKindAs(ItemStack template) {
        if (template.isDamageableItem()) {
            return candidate -> candidate.is(template.getItem());
        }
        return candidate -> ItemStack.isSameItemSameTags(candidate, template);
    }

    // The player's inventory (hands, pockets, armor), the cursor and the 2x2 grid: everywhere an item moved by hand can be.
    private static int carriedCount(ServerPlayer player, Predicate<ItemStack> isSameKind) {
        int count = 0;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            count += countIf(inventory.getItem(slot), isSameKind);
        }
        count += countIf(player.inventoryMenu.getCarried(), isSameKind);
        for (ItemStack inGrid : player.inventoryMenu.getCraftSlots().getItems()) {
            count += countIf(inGrid, isSameKind);
        }
        return count;
    }

    private static int countIf(ItemStack stack, Predicate<ItemStack> isSameKind) {
        return !stack.isEmpty() && isSameKind.test(stack) ? stack.getCount() : 0;
    }
}
