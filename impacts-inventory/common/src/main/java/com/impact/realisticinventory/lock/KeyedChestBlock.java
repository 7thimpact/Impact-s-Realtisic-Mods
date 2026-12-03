package com.impact.realisticinventory.lock;

import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.chest.MaterialChestBlock;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * A Keyed Chest: a chest with a keyhole, of any chest material. Use a cut Lock on it to fit the lock (on a double chest,
 * one lock locks both halves); from then on only a player holding the Key with the same cuts opens or breaks it, and
 * hoppers can't reach inside. Sneak-use with the matching Key in the main hand takes the lock back out. Unlocked, it's an
 * ordinary chest. It takes {@code locks.breakTimeMultiplier} times as long to break as a plain chest of its material.
 */
public final class KeyedChestBlock extends MaterialChestBlock implements WorldlyContainerHolder {
    private static final float CANT_BREAK = 0.0F;
    private static final float SOUND_VOLUME = 1.0F;
    private static final float SOUND_PITCH = 1.0F;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    private final KeyedChestKind kind;

    public KeyedChestBlock(KeyedChestKind kind, Properties properties) {
        super(kind.material, kind.textureName(), true, properties, Locks::keyedChestBlockEntityType);
        this.kind = kind;
    }

    public KeyedChestKind kind() {
        return kind;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new KeyedChestBlockEntity(position, state);
    }

    // Vanilla marks this deprecated for callers only; overriding it is how blocks react to use.
    @SuppressWarnings("deprecation")
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos position, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(position) instanceof KeyedChestBlockEntity chest)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (!chest.isGuarded() && Locks.isLock(held)) {
            return fitLock(level, position, player, chest, held);
        }
        if (!holdsEveryKey(player, chest)) {
            player.displayClientMessage(Component.translatable(InventoryTranslations.CHEST_LOCKED), true);
            level.playSound(null, position, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, SOUND_VOLUME, SOUND_PITCH);
            return InteractionResult.CONSUME;
        }
        boolean isTakingLockOut = chest.isGuarded() && player.isSecondaryUseActive() && opensEveryLock(player.getMainHandItem(), chest);
        if (isTakingLockOut) {
            return takeLockOut(level, position, player, chest);
        }
        return super.use(state, level, position, player, hand, hit);
    }

    private static InteractionResult fitLock(Level level, BlockPos position, Player player, KeyedChestBlockEntity chest, ItemStack lock) {
        Optional<KeyCuts> cuts = KeyCuts.of(lock);
        if (cuts.isEmpty()) {
            player.displayClientMessage(Component.translatable(InventoryTranslations.LOCK_UNCUT), true);
            return InteractionResult.CONSUME;
        }
        chest.setLock(cuts, false);
        chest.partner().ifPresent(partner -> partner.setLock(cuts, true));
        if (!player.getAbilities().instabuild) {
            lock.shrink(1);
        }
        level.playSound(null, position, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, SOUND_VOLUME, SOUND_PITCH);
        LOG.debug(InventoryLogCategories.KEYED_CHESTS, "lock fitted", "player", player.getScoreboardName(), "pos", position.toShortString(),
                "cuts", cuts.get().describe(), "double", chest.partner().isPresent());
        return InteractionResult.CONSUME;
    }

    // Every lock on the chest comes out; each half that holds a lock item gives it back.
    private static InteractionResult takeLockOut(Level level, BlockPos position, Player player, KeyedChestBlockEntity chest) {
        for (KeyedChestBlockEntity half : chest.halves()) {
            Optional<KeyCuts> cuts = half.lock();
            boolean holdsLockItem = cuts.isPresent() && !half.isLockShared();
            half.setLock(Optional.empty());
            if (holdsLockItem) {
                ImpactsItems.giveOrDrop(player, cuts.get().applyTo(new ItemStack(Locks.lock())));
            }
        }
        level.playSound(null, position, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, SOUND_VOLUME, SOUND_PITCH);
        LOG.debug(InventoryLogCategories.KEYED_CHESTS, "lock taken out", "player", player.getScoreboardName(), "pos", position.toShortString());
        return InteractionResult.CONSUME;
    }

    /** Whether the player holds, in either hand, a Key for every lock on this chest (both halves of a double one). */
    private static boolean holdsEveryKey(Player player, KeyedChestBlockEntity chest) {
        return chest.halves().stream().filter(KeyedChestBlockEntity::isLocked).allMatch(half -> Locks.holdsMatchingKey(player, half));
    }

    private static boolean opensEveryLock(ItemStack key, KeyedChestBlockEntity chest) {
        return chest.halves().stream().filter(KeyedChestBlockEntity::isLocked).allMatch(half -> Locks.isMatchingKey(key, half));
    }

    /** Vanilla hoppers ask this before the block entity: they see nothing of a locked chest. */
    @Override
    public WorldlyContainer getContainer(BlockState state, LevelAccessor level, BlockPos position) {
        if (!(level instanceof Level world) || !(world.getBlockEntity(position) instanceof KeyedChestBlockEntity chest)) {
            return new HopperChestView(new SimpleContainer(0), true);
        }
        Container whole = ChestBlock.getContainer(this, state, world, position, true);
        return new HopperChestView(whole == null ? chest : whole, chest.isGuarded());
    }

    /** A locked chest won't break for anyone without its key (creative players aside), and takes longer for everyone else. */
    @SuppressWarnings("deprecation")
    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos position) {
        if (isGuardedFrom(player, level, position)) {
            return CANT_BREAK;
        }
        double multiplier = InventoryServerConfig.get().locks.breakTimeMultiplier.get();
        return (float) (super.getDestroyProgress(state, player, level, position) / multiplier);
    }

    /**
     * A locked chest here (or its other half is locked), and the player has no key for it (creative players aside). Other
     * mods that take blocks away (Carry On picks them up) ask through Forge's break event, which Inventory refuses for these.
     */
    public static boolean isGuardedFrom(Player player, BlockGetter level, BlockPos position) {
        return level.getBlockEntity(position) instanceof KeyedChestBlockEntity chest && !holdsEveryKey(player, chest)
                && !player.getAbilities().instabuild;
    }

    /** Broken (with its key) or blown up: the contents spill out, and the lock with them; a shared lock goes from the partner too. */
    @SuppressWarnings("deprecation")
    @Override
    public void onRemove(BlockState state, Level level, BlockPos position, BlockState newState, boolean isMoving) {
        boolean isReplaced = !state.is(newState.getBlock());
        if (isReplaced && level.getBlockEntity(position) instanceof KeyedChestBlockEntity chest) {
            dropLock(level, position, chest);
        }
        super.onRemove(state, level, position, newState, isMoving);
    }

    // A half whose lock is shared gives nothing back: its partner holds the lock item, and keeps its lock.
    private static void dropLock(Level level, BlockPos position, KeyedChestBlockEntity chest) {
        Optional<KeyCuts> cuts = chest.lock();
        if (cuts.isEmpty() || chest.isLockShared()) {
            return;
        }
        Containers.dropItemStack(level, position.getX(), position.getY(), position.getZ(), cuts.get().applyTo(new ItemStack(Locks.lock())));
        chest.partner().filter(KeyedChestBlockEntity::isLockShared).ifPresent(partner -> partner.setLock(Optional.empty()));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(InventoryTranslations.KEYED_CHEST_TOOLTIP).withStyle(ChatFormatting.GRAY));
    }
}
