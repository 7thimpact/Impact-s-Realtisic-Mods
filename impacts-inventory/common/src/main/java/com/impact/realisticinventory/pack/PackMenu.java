package com.impact.realisticinventory.pack;

import com.impact.realisticinventory.inventory.InventoryLayout;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The open packs, like a chest: the back pack's rows, then the chest pack's when both are worn (each keeps its own
 * items), above the player's pockets and hands. More than 6 rows scroll. On the server the pack slots read and write
 * the worn packs' NBT; on the client they hold the synced copies. Shift-click moves between the packs and the pockets,
 * filling the back pack first.
 */
public final class PackMenu extends AbstractContainerMenu {
    private static final int POCKET_COLUMNS = 3;
    private static final int VIEW_SLOTS = PackRows.VISIBLE_ROWS * PackRows.COLUMNS;

    private final List<PackSection> sections;
    private final PackRows rows;
    private final PackView view;
    private final PackMenuLayout layout;

    public PackMenu(int containerId, Inventory playerInventory, List<PackSection> sections) {
        super(PackMenus.packMenuType(), containerId);
        this.sections = List.copyOf(sections);
        this.rows = new PackRows(this.sections.stream().map(PackSection::slotCount).toList());
        this.view = new PackView(this.sections, rows);
        this.layout = new PackMenuLayout(rows);
        addViewSlots();
        addPlayerSlots(playerInventory);
        view.startOpen(playerInventory.player);
    }

    /** The menu's pack slots come first: always 54 view slots, some of them switched off. */
    public int viewSlotCount() {
        return VIEW_SLOTS;
    }

    public List<PackSection> sections() {
        return sections;
    }

    public PackRows rows() {
        return rows;
    }

    public PackView view() {
        return view;
    }

    public PackMenuLayout layout() {
        return layout;
    }

    @Override
    public boolean stillValid(Player player) {
        return view.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        view.stopOpen(player);
    }

    /** Button clicks are scroll positions: the client sends the row it scrolled to, so both sides show the same slots. */
    @Override
    public boolean clickMenuButton(Player player, int row) {
        if (row < 0 || row > rows.maximumScroll()) {
            return false;
        }
        view.scrollTo(row);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int clickedSlotIndex) {
        Slot clickedSlot = slots.get(clickedSlotIndex);
        if (!clickedSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack clickedStack = clickedSlot.getItem();
        ItemStack originalStack = clickedStack.copy();
        boolean isPackSlot = clickedSlotIndex < VIEW_SLOTS;
        boolean hasMoved = isPackSlot ? moveItemStackTo(clickedStack, VIEW_SLOTS, slots.size(), false) : moveIntoPacks(clickedStack);
        if (!hasMoved) {
            return ItemStack.EMPTY;
        }
        if (clickedStack.isEmpty()) {
            clickedSlot.setByPlayer(ItemStack.EMPTY);
        } else {
            clickedSlot.setChanged();
        }
        return originalStack;
    }

    // Into every open pack, scrolled out of view or not: first onto matching stacks, then into empty slots, back pack first.
    private boolean moveIntoPacks(ItemStack moving) {
        if (!PackRules.canGoInPack(moving)) {
            return false;
        }
        int countBefore = moving.getCount();
        sections.forEach(section -> mergeOntoMatching(section.container(), moving));
        sections.forEach(section -> placeInEmpty(section.container(), moving));
        return moving.getCount() < countBefore;
    }

    private static void mergeOntoMatching(Container container, ItemStack moving) {
        for (int slot = 0; slot < container.getContainerSize() && !moving.isEmpty(); slot++) {
            ItemStack existing = container.getItem(slot);
            if (existing.isEmpty() || !ItemStack.isSameItemSameTags(existing, moving)) {
                continue;
            }
            int room = Math.min(existing.getMaxStackSize(), container.getMaxStackSize()) - existing.getCount();
            int moved = Math.min(room, moving.getCount());
            if (moved > 0) {
                existing.grow(moved);
                moving.shrink(moved);
                container.setItem(slot, existing);
            }
        }
    }

    private static void placeInEmpty(Container container, ItemStack moving) {
        for (int slot = 0; slot < container.getContainerSize() && !moving.isEmpty(); slot++) {
            if (!container.getItem(slot).isEmpty() || !container.canPlaceItem(slot, moving)) {
                continue;
            }
            int moved = Math.min(moving.getCount(), Math.min(moving.getMaxStackSize(), container.getMaxStackSize()));
            container.setItem(slot, moving.split(moved));
        }
    }

    private void addViewSlots() {
        for (int viewSlot = 0; viewSlot < VIEW_SLOTS; viewSlot++) {
            addSlot(new PackMenuSlot(view, viewSlot, layout.viewSlotX(viewSlot), layout.viewSlotY(viewSlot)));
        }
    }

    // The hands start in hotbar order for slot 1 active; the screen moves them to match the real active slot.
    private void addPlayerSlots(Inventory playerInventory) {
        for (int pocket = 0; pocket < InventoryLayout.POCKET_COUNT; pocket++) {
            int column = pocket % POCKET_COLUMNS;
            int row = pocket / POCKET_COLUMNS;
            addSlot(new Slot(playerInventory, InventoryLayout.FIRST_POCKET_INDEX + pocket, layout.pocketX(column), layout.pocketY(row)));
        }
        addSlot(new Slot(playerInventory, InventoryLayout.MAIN_HAND_INDEX, layout.mainHandX(), layout.handsTop()));
        addSlot(new OffHandSlot(playerInventory, layout.offHandX(), layout.handsTop()));
    }

    /** The off hand shows vanilla's empty-shield outline, as in the inventory screen. */
    private static final class OffHandSlot extends Slot {
        OffHandSlot(Inventory playerInventory, int x, int y) {
            super(playerInventory, InventoryLayout.OFF_HAND_INDEX, x, y);
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
        }
    }
}
