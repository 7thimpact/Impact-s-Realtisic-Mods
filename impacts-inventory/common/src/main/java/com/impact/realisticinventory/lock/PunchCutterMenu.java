package com.impact.realisticinventory.lock;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Iron Punch Cutter's menu. Put iron in, set each of the five pins (0 to 6) with its buttons, then press Key (one
 * ingot and {@code locks.keyLevelCost} levels) or Lock (four ingots, the 2x2 plate, and {@code locks.lockLevelCost}
 * levels) to punch the piece into the result slot. A Key and a Lock cut alike match. A cut Key or Lock put in the pattern
 * slot sets the pins to its cuts, so a lock can be cut for a key already made (and the other way round). The menu keeps
 * nothing: what's left in it goes back to the player on closing, like a stonecutter's.
 */
public final class PunchCutterMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    public static final int PATTERN_SLOT = 2;
    public static final int CUTTER_SLOT_COUNT = 3;
    /** Button ids: raise pin n is n, lower pin n is PIN_COUNT + n, then the two cut buttons. */
    public static final int FIRST_LOWER_BUTTON = KeyCuts.PIN_COUNT;
    public static final int CUT_KEY_BUTTON = 2 * KeyCuts.PIN_COUNT;
    public static final int CUT_LOCK_BUTTON = CUT_KEY_BUTTON + 1;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    private final Container cutter = new SimpleContainer(CUTTER_SLOT_COUNT) {
        @Override
        public void setChanged() {
            super.setChanged();
            copyPatternCuts();
        }
    };
    private final ContainerData depths;
    private final ContainerLevelAccess access;
    private final Player player;

    /** The client's copy, opened by the server. */
    public PunchCutterMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public PunchCutterMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(Locks.punchCutterMenuType(), containerId);
        this.access = access;
        this.player = playerInventory.player;
        this.depths = new SimpleContainerData(KeyCuts.PIN_COUNT);
        addSlot(new Slot(cutter, INPUT_SLOT, PunchCutterLayout.INPUT_X, PunchCutterLayout.PIECE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.IRON_INGOT);
            }
        });
        addSlot(new Slot(cutter, RESULT_SLOT, PunchCutterLayout.RESULT_X, PunchCutterLayout.PIECE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new Slot(cutter, PATTERN_SLOT, PunchCutterLayout.INPUT_X, PunchCutterLayout.PATTERN_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isCutPiece(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addPlayerSlots(playerInventory);
        addDataSlots(depths);
    }

    private void addPlayerSlots(Inventory playerInventory) {
        for (int pocket = 0; pocket < InventoryLayout.POCKET_COUNT; pocket++) {
            int column = pocket % InventoryLayout.POCKET_COLUMNS;
            int row = pocket / InventoryLayout.POCKET_COLUMNS;
            addSlot(new Slot(playerInventory, InventoryLayout.FIRST_POCKET_INDEX + pocket, PunchCutterLayout.pocketX(column), PunchCutterLayout.pocketY(row)));
        }
        addSlot(new Slot(playerInventory, InventoryLayout.MAIN_HAND_INDEX, PunchCutterLayout.mainHandX(), PunchCutterLayout.handsTop()));
        addSlot(new Slot(playerInventory, InventoryLayout.OFF_HAND_INDEX, PunchCutterLayout.offHandX(), PunchCutterLayout.handsTop()));
    }

    private static boolean isCutPiece(ItemStack stack) {
        return stack.getItem() instanceof LockPartItem && KeyCuts.of(stack).isPresent();
    }

    // A cut Key or Lock in the pattern slot sets the pins to its cuts (server side; the client sees them through the synced data).
    private void copyPatternCuts() {
        if (player.level().isClientSide) {
            return;
        }
        KeyCuts.of(cutter.getItem(PATTERN_SLOT)).ifPresent(pattern -> {
            for (int pin = 0; pin < KeyCuts.PIN_COUNT; pin++) {
                depths.set(pin, pattern.depths()[pin]);
            }
        });
    }

    public int depth(int pin) {
        return depths.get(pin);
    }

    public KeyCuts cuts() {
        int[] pinDepths = new int[KeyCuts.PIN_COUNT];
        for (int pin = 0; pin < KeyCuts.PIN_COUNT; pin++) {
            pinDepths[pin] = depths.get(pin);
        }
        return new KeyCuts(pinDepths);
    }

    @Override
    public boolean clickMenuButton(Player clicker, int buttonId) {
        if (buttonId < FIRST_LOWER_BUTTON) {
            return setDepth(buttonId, depths.get(buttonId) + 1);
        }
        if (buttonId < CUT_KEY_BUTTON) {
            int pin = buttonId - FIRST_LOWER_BUTTON;
            return setDepth(pin, depths.get(pin) - 1);
        }
        if (buttonId == CUT_KEY_BUTTON) {
            return cut(false);
        }
        return buttonId == CUT_LOCK_BUTTON && cut(true);
    }

    private boolean setDepth(int pin, int depth) {
        boolean isInRange = depth >= 0 && depth <= KeyCuts.DEEPEST_CUT;
        if (isInRange) {
            depths.set(pin, depth);
        }
        return isInRange;
    }

    private boolean cut(boolean isLock) {
        InventoryServerConfig.LockSettings settings = InventoryServerConfig.get().locks;
        int ironCost = isLock ? settings.lockIronCost.get() : settings.keyIronCost.get();
        int levelCost = isLock ? settings.lockLevelCost.get() : settings.keyLevelCost.get();
        ItemStack iron = cutter.getItem(INPUT_SLOT);
        boolean canCut = cutter.getItem(RESULT_SLOT).isEmpty() && iron.is(Items.IRON_INGOT) && iron.getCount() >= ironCost;
        if (!canCut) {
            return false;
        }
        boolean isFree = player.getAbilities().instabuild;
        if (!isFree && player.experienceLevel < levelCost) {
            player.displayClientMessage(Component.translatable(InventoryTranslations.NOT_ENOUGH_LEVELS, levelCost), true);
            return false;
        }
        if (!isFree) {
            player.giveExperienceLevels(-levelCost);
        }
        iron.shrink(ironCost);
        cutter.setChanged();
        KeyCuts cuts = cuts();
        cutter.setItem(RESULT_SLOT, cuts.applyTo(new ItemStack(isLock ? Locks.lock() : Locks.key())));
        LOG.debug(InventoryLogCategories.KEYED_CHESTS, isLock ? "lock cut" : "key cut", "player", player.getScoreboardName(), "cuts", cuts.describe(),
                "levels", isFree ? 0 : levelCost);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player clicker, int clickedSlotIndex) {
        Slot clicked = slots.get(clickedSlotIndex);
        if (!clicked.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = clicked.getItem();
        ItemStack original = stack.copy();
        boolean isFromCutter = clickedSlotIndex < CUTTER_SLOT_COUNT;
        boolean moved = isFromCutter
                ? moveItemStackTo(stack, CUTTER_SLOT_COUNT, slots.size(), false)
                : moveIntoCutter(stack);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            clicked.setByPlayer(ItemStack.EMPTY);
        } else {
            clicked.setChanged();
        }
        return original;
    }

    private boolean moveIntoCutter(ItemStack stack) {
        if (stack.is(Items.IRON_INGOT)) {
            return moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false);
        }
        return isCutPiece(stack) && moveItemStackTo(stack, PATTERN_SLOT, PATTERN_SLOT + 1, false);
    }

    @Override
    public boolean stillValid(Player clicker) {
        return stillValid(access, clicker, Locks.punchCutter());
    }

    @Override
    public void removed(Player closer) {
        super.removed(closer);
        access.execute((level, position) -> clearContainer(closer, cutter));
    }
}
