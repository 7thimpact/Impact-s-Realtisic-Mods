package com.impact.realisticinventory.wheelwright;

import com.impact.lib.ResourceIds;
import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.inventory.InventoryLayout;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * The Wheelwright's Bench's menu: a 3x3 grid that makes {@link WheelwrightRecipe}s, like a crafting table's. Taking the
 * result uses up one of each ingredient and leaves each one's remainder (a bucket's bucket, a tool that survives) in its
 * grid slot, or gives it to the player when that slot is still taken. What's left in the grid goes back to the player on
 * closing.
 */
public final class WheelwrightMenu extends AbstractContainerMenu {
    public static final int RESULT_SLOT = 0;
    public static final int FIRST_GRID_SLOT = 1;
    public static final int GRID_SLOT_COUNT = WheelwrightLayout.GRID_SIZE * WheelwrightLayout.GRID_SIZE;
    public static final int BENCH_SLOT_COUNT = FIRST_GRID_SLOT + GRID_SLOT_COUNT;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    private final CraftingContainer grid = new TransientCraftingContainer(this, WheelwrightLayout.GRID_SIZE, WheelwrightLayout.GRID_SIZE);
    private final ResultContainer result = new ResultContainer();
    private final ContainerLevelAccess access;

    /** The client's copy, opened by the server. */
    public WheelwrightMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public WheelwrightMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(Wheelwright.menuType(), containerId);
        this.access = access;
        addSlot(new ResultSlot());
        for (int row = 0; row < WheelwrightLayout.GRID_SIZE; row++) {
            for (int column = 0; column < WheelwrightLayout.GRID_SIZE; column++) {
                addSlot(new Slot(grid, row * WheelwrightLayout.GRID_SIZE + column, WheelwrightLayout.gridX(column), WheelwrightLayout.gridY(row)));
            }
        }
        addPlayerSlots(playerInventory);
    }

    private void addPlayerSlots(Inventory playerInventory) {
        for (int pocket = 0; pocket < InventoryLayout.POCKET_COUNT; pocket++) {
            int column = pocket % InventoryLayout.POCKET_COLUMNS;
            int row = pocket / InventoryLayout.POCKET_COLUMNS;
            addSlot(new Slot(playerInventory, InventoryLayout.FIRST_POCKET_INDEX + pocket, WheelwrightLayout.pocketX(column), WheelwrightLayout.pocketY(row)));
        }
        addSlot(new Slot(playerInventory, InventoryLayout.MAIN_HAND_INDEX, WheelwrightLayout.mainHandX(), WheelwrightLayout.handsTop()));
        addSlot(new Slot(playerInventory, InventoryLayout.OFF_HAND_INDEX, WheelwrightLayout.offHandX(), WheelwrightLayout.handsTop()));
    }

    /** The grid's recipe on this side, if it makes one. */
    private Optional<WheelwrightRecipe> recipeIn(Level level) {
        return level.getRecipeManager().getRecipeFor(Wheelwright.recipeType(), grid, level);
    }

    @Override
    public void slotsChanged(Container changed) {
        access.execute((level, position) -> {
            Optional<WheelwrightRecipe> recipe = recipeIn(level);
            result.setRecipeUsed(recipe.orElse(null));
            result.setItem(0, recipe.map(found -> found.assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY));
        });
    }

    @Override
    public ItemStack quickMoveStack(Player clicker, int clickedSlotIndex) {
        Slot clicked = slots.get(clickedSlotIndex);
        if (!clicked.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = clicked.getItem();
        ItemStack original = stack.copy();
        boolean isFromBench = clickedSlotIndex < BENCH_SLOT_COUNT;
        boolean moved = isFromBench
                ? moveItemStackTo(stack, BENCH_SLOT_COUNT, slots.size(), clickedSlotIndex == RESULT_SLOT)
                : moveItemStackTo(stack, FIRST_GRID_SLOT, BENCH_SLOT_COUNT, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (clickedSlotIndex == RESULT_SLOT) {
            clicked.onTake(clicker, original);
            return original;
        }
        if (stack.isEmpty()) {
            clicked.setByPlayer(ItemStack.EMPTY);
        } else {
            clicked.setChanged();
        }
        return original;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot target) {
        return target.container != result && super.canTakeItemForPickAll(stack, target);
    }

    @Override
    public boolean stillValid(Player clicker) {
        return stillValid(access, clicker, Wheelwright.bench());
    }

    @Override
    public void removed(Player closer) {
        super.removed(closer);
        access.execute((level, position) -> clearContainer(closer, grid));
    }

    /**
     * The made cart part. Vanilla's own result slot would look up crafting-table recipes for the remainders, which
     * these aren't, so this one asks the bench's recipe.
     */
    private final class ResultSlot extends Slot {
        private ResultSlot() {
            super(result, 0, WheelwrightLayout.RESULT_X, WheelwrightLayout.RESULT_Y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player taker, ItemStack taken) {
            taken.onCraftedBy(taker.level(), taker, taken.getCount());
            NonNullList<ItemStack> remainders = recipeIn(taker.level())
                    .map(recipe -> recipe.getRemainingItems(grid))
                    .orElseGet(() -> NonNullList.withSize(GRID_SLOT_COUNT, ItemStack.EMPTY));
            for (int gridSlot = 0; gridSlot < GRID_SLOT_COUNT; gridSlot++) {
                useUp(gridSlot, remainders.get(gridSlot), taker);
            }
            if (!taker.level().isClientSide) {
                LOG.debug(InventoryLogCategories.CARTS, "made at wheelwright's bench", "item", ResourceIds.itemId(taken.getItem()), "by", taker.getScoreboardName());
            }
        }

        private void useUp(int gridSlot, ItemStack remainder, Player taker) {
            if (!grid.getItem(gridSlot).isEmpty()) {
                grid.removeItem(gridSlot, 1);
            }
            if (remainder.isEmpty()) {
                return;
            }
            ItemStack left = grid.getItem(gridSlot);
            if (left.isEmpty()) {
                grid.setItem(gridSlot, remainder);
            } else if (ItemStack.isSameItemSameTags(left, remainder)) {
                left.grow(remainder.getCount());
            } else {
                ImpactsItems.giveOrDrop(taker, remainder);
            }
        }
    }
}
