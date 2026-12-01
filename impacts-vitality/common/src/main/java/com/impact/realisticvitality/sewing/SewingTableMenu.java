package com.impact.realisticvitality.sewing;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityMenus;
import com.impact.realisticvitality.temperature.Linings;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * The Sewing Table's menu: armor, a lining material (or shears) and thread go in, the lined (or unlined) armor comes
 * out. Like a crafting table it keeps nothing: what's left in its slots goes back to the player when it's closed.
 */
public final class SewingTableMenu extends AbstractContainerMenu {
    public static final int ARMOR_SLOT = 0;
    public static final int MATERIAL_SLOT = 1;
    public static final int THREAD_SLOT = 2;
    public static final int RESULT_SLOT = 3;
    public static final int SLOT_SIZE = 18;
    public static final int SLOTS_Y = 48;
    public static final int ARMOR_X = 20;
    public static final int MATERIAL_X = 44;
    public static final int THREAD_X = 62;
    public static final int RESULT_X = 116;
    private static final int INPUT_COUNT = 3;
    private static final int FIRST_PLAYER_SLOT = RESULT_SLOT + 1;
    private static final int PLAYER_SLOT_COUNT = 36;
    private static final int INVENTORY_X = 8;
    private static final int INVENTORY_Y = 84;
    private static final int HOTBAR_Y = 142;
    private static final int COLUMNS = 9;
    private static final int INVENTORY_ROWS = 3;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private final ContainerLevelAccess access;
    private final Container inputs = new SimpleContainer(INPUT_COUNT) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();

    /** The client's copy, opened by the server. */
    public SewingTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public SewingTableMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(VitalityMenus.sewingTable(), containerId);
        this.access = access;
        addSlot(new FilteredSlot(inputs, ARMOR_SLOT, ARMOR_X, SLOTS_Y, stack -> stack.getItem() instanceof ArmorItem, 1));
        addSlot(new FilteredSlot(inputs, MATERIAL_SLOT, MATERIAL_X, SLOTS_Y, Sewing::isMaterial, Container.LARGE_MAX_STACK_SIZE));
        addSlot(new FilteredSlot(inputs, THREAD_SLOT, THREAD_X, SLOTS_Y, Sewing::isThread, Container.LARGE_MAX_STACK_SIZE));
        addSlot(new ResultSlot(RESULT_X, SLOTS_Y));
        addPlayerSlots(playerInventory);
    }

    private void addPlayerSlots(Inventory playerInventory) {
        for (int row = 0; row < INVENTORY_ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int index = column + row * COLUMNS + COLUMNS;
                addSlot(new Slot(playerInventory, index, INVENTORY_X + column * SLOT_SIZE, INVENTORY_Y + row * SLOT_SIZE));
            }
        }
        for (int column = 0; column < COLUMNS; column++) {
            addSlot(new Slot(playerInventory, column, INVENTORY_X + column * SLOT_SIZE, HOTBAR_Y));
        }
    }

    /** The job the inputs make right now, if any. */
    public Optional<SewingJob> currentJob() {
        return Sewing.jobFor(inputs.getItem(ARMOR_SLOT), inputs.getItem(MATERIAL_SLOT), inputs.getItem(THREAD_SLOT));
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == inputs) {
            result.setItem(0, currentJob().map(job -> job.result().copy()).orElse(ItemStack.EMPTY));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, VitalityBlocks.sewingTable());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, inputs));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack moving = slot.getItem();
        ItemStack original = moving.copy();
        boolean moved = index < FIRST_PLAYER_SLOT ? moveToPlayer(moving, index == RESULT_SLOT) : moveToInputs(moving);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (moving.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, moving);
        return original;
    }

    private boolean moveToPlayer(ItemStack moving, boolean isResult) {
        return moveItemStackTo(moving, FIRST_PLAYER_SLOT, FIRST_PLAYER_SLOT + PLAYER_SLOT_COUNT, isResult);
    }

    private boolean moveToInputs(ItemStack moving) {
        if (moving.getItem() instanceof ArmorItem) {
            return moveItemStackTo(moving, ARMOR_SLOT, ARMOR_SLOT + 1, false);
        }
        if (Sewing.isMaterial(moving)) {
            return moveItemStackTo(moving, MATERIAL_SLOT, MATERIAL_SLOT + 1, false);
        }
        if (Sewing.isThread(moving)) {
            return moveItemStackTo(moving, THREAD_SLOT, THREAD_SLOT + 1, false);
        }
        return false;
    }

    // Uses up what the job took and wears the shears.
    private void finishJob(Player taker, ItemStack taken) {
        Optional<SewingJob> job = currentJob();
        if (job.isEmpty()) {
            return;
        }
        ItemStack material = inputs.getItem(MATERIAL_SLOT);
        if (job.get().wearsShears() && material.hurt(1, taker.getRandom(), null)) {
            material.shrink(1);
        }
        material.shrink(job.get().materialUsed());
        inputs.getItem(THREAD_SLOT).shrink(job.get().threadUsed());
        inputs.getItem(ARMOR_SLOT).shrink(1);
        inputs.setChanged();
        logJob(taker, taken, job.get());
        access.execute((level, pos) -> level.playSound(null, pos, job.get().wearsShears() ? SoundEvents.SHEEP_SHEAR : SoundEvents.UI_LOOM_TAKE_RESULT,
                SoundSource.BLOCKS, 1.0F, 1.0F));
    }

    private static void logJob(Player taker, ItemStack taken, SewingJob job) {
        if (job.wearsShears()) {
            LOG.debug(VitalityLogCategories.GEAR, "lining cut out", "player", taker.getScoreboardName(), "armor", ResourceIds.itemId(taken.getItem()));
            return;
        }
        Linings.logSewn(taker, taken, "sewing_table");
    }

    private final class ResultSlot extends Slot {
        ResultSlot(int x, int y) {
            super(result, 0, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player taker, ItemStack taken) {
            finishJob(taker, taken);
            super.onTake(taker, taken);
        }
    }

    private static final class FilteredSlot extends Slot {
        private final Predicate<ItemStack> accepts;
        private final int maximumCount;

        FilteredSlot(Container container, int index, int x, int y, Predicate<ItemStack> accepts, int maximumCount) {
            super(container, index, x, y);
            this.accepts = accepts;
            this.maximumCount = maximumCount;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return accepts.test(stack);
        }

        @Override
        public int getMaxStackSize() {
            return maximumCount;
        }
    }
}
