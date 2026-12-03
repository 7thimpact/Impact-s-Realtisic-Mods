package com.impact.realisticinventory.lock;

import com.impact.realisticinventory.chest.MaterialChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A Keyed Chest's 27 slots and its lock. A lock fitted to a double chest locks both halves: the half it was fitted to
 * holds the lock item ({@code LockCuts}); the other half shares its cuts ({@code LockShared}) and gives no lock back.
 * While either half is locked, hoppers and pipes reach neither (Forge's item handler is refused by a mixin in Inventory's
 * Forge module, and vanilla hoppers ask {@link #canPlaceItem} and {@link #canTakeItem}).
 */
public final class KeyedChestBlockEntity extends MaterialChestBlockEntity {
    private static final String LOCK_KEY = "LockCuts";
    private static final String SHARED_KEY = "LockShared";

    private Optional<KeyCuts> lock = Optional.empty();
    private boolean isLockShared;

    public KeyedChestBlockEntity(BlockPos position, BlockState state) {
        super(Locks.keyedChestBlockEntityType(), position, state);
    }

    public Optional<KeyCuts> lock() {
        return lock;
    }

    public boolean isLocked() {
        return lock.isPresent();
    }

    /** Whether this half's lock is its partner's, fitted while the two were a double chest: it gives no lock item back. */
    public boolean isLockShared() {
        return isLockShared;
    }

    public void setLock(Optional<KeyCuts> newLock) {
        setLock(newLock, false);
    }

    public void setLock(Optional<KeyCuts> newLock, boolean isShared) {
        lock = newLock;
        isLockShared = newLock.isPresent() && isShared;
        setChanged();
    }

    /** This half, and the other half when it's part of a double Keyed Chest. */
    public List<KeyedChestBlockEntity> halves() {
        List<KeyedChestBlockEntity> halves = new ArrayList<>(List.of(this));
        partner().ifPresent(halves::add);
        return halves;
    }

    public Optional<KeyedChestBlockEntity> partner() {
        BlockState state = getBlockState();
        boolean isDouble = level != null && state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE;
        if (!isDouble) {
            return Optional.empty();
        }
        BlockPos partnerPosition = worldPosition.relative(ChestBlock.getConnectedDirection(state));
        boolean isSameBlock = level.getBlockState(partnerPosition).is(state.getBlock());
        return isSameBlock && level.getBlockEntity(partnerPosition) instanceof KeyedChestBlockEntity partner ? Optional.of(partner) : Optional.empty();
    }

    /** Whether this half or its partner is locked: then nothing reaches the chest without the key. */
    public boolean isGuarded() {
        return halves().stream().anyMatch(KeyedChestBlockEntity::isLocked);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !isGuarded() && super.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return !isGuarded() && super.canTakeItem(target, slot, stack);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        lock = KeyCuts.read(tag, LOCK_KEY);
        isLockShared = lock.isPresent() && tag.getBoolean(SHARED_KEY);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        lock.ifPresent(cuts -> cuts.write(tag, LOCK_KEY));
        if (isLockShared) {
            tag.putBoolean(SHARED_KEY, true);
        }
    }
}
