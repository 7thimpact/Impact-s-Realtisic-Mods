package com.impact.realisticinventory.lock;

import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * A Keyed Chest: a chest with a keyhole. Use a cut Lock on it to fit the lock; from then on only a player holding the
 * Key with the same cuts opens or breaks it, and hoppers can't reach inside. Sneak-use with the matching Key in the main
 * hand takes the lock back out. Unlocked, it's an ordinary chest.
 */
public final class KeyedChestBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final float CANT_BREAK = 0.0F;
    private static final float SOUND_VOLUME = 1.0F;
    private static final float SOUND_PITCH = 1.0F;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    private final KeyedChestKind kind;

    public KeyedChestBlock(KeyedChestKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public KeyedChestKind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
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
        if (!chest.isLocked() && Locks.isLock(held)) {
            return fitLock(level, position, player, chest, held);
        }
        if (chest.isLocked() && !Locks.holdsMatchingKey(player, chest)) {
            player.displayClientMessage(Component.translatable(InventoryTranslations.CHEST_LOCKED), true);
            level.playSound(null, position, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, SOUND_VOLUME, SOUND_PITCH);
            return InteractionResult.CONSUME;
        }
        boolean isTakingLockOut = chest.isLocked() && player.isSecondaryUseActive() && Locks.isMatchingKey(player.getMainHandItem(), chest);
        if (isTakingLockOut) {
            return takeLockOut(level, position, player, chest);
        }
        player.openMenu(new SimpleMenuProvider((containerId, playerInventory, opener) -> ChestMenu.threeRows(containerId, playerInventory, chest),
                chest.displayName()));
        return InteractionResult.CONSUME;
    }

    private static InteractionResult fitLock(Level level, BlockPos position, Player player, KeyedChestBlockEntity chest, ItemStack lock) {
        Optional<KeyCuts> cuts = KeyCuts.of(lock);
        if (cuts.isEmpty()) {
            player.displayClientMessage(Component.translatable(InventoryTranslations.LOCK_UNCUT), true);
            return InteractionResult.CONSUME;
        }
        chest.setLock(cuts);
        if (!player.getAbilities().instabuild) {
            lock.shrink(1);
        }
        level.playSound(null, position, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, SOUND_VOLUME, SOUND_PITCH);
        LOG.debug(InventoryLogCategories.KEYED_CHESTS, "lock fitted", "player", player.getScoreboardName(), "pos", position.toShortString(),
                "cuts", cuts.get().describe());
        return InteractionResult.CONSUME;
    }

    private static InteractionResult takeLockOut(Level level, BlockPos position, Player player, KeyedChestBlockEntity chest) {
        KeyCuts cuts = chest.lock().orElseThrow();
        chest.setLock(Optional.empty());
        ImpactsItems.giveOrDrop(player, cuts.applyTo(new ItemStack(Locks.lock())));
        level.playSound(null, position, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, SOUND_VOLUME, SOUND_PITCH);
        LOG.debug(InventoryLogCategories.KEYED_CHESTS, "lock taken out", "player", player.getScoreboardName(), "pos", position.toShortString());
        return InteractionResult.CONSUME;
    }

    /** A locked chest won't break for anyone without its key (creative players aside). */
    @SuppressWarnings("deprecation")
    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos position) {
        return isGuardedFrom(player, level, position) ? CANT_BREAK : super.getDestroyProgress(state, player, level, position);
    }

    /**
     * A locked chest here, and the player has no key for it (creative players aside). Other mods that take blocks
     * away (Carry On picks them up) ask through Forge's break event, which Inventory refuses for these.
     */
    public static boolean isGuardedFrom(Player player, BlockGetter level, BlockPos position) {
        return level.getBlockEntity(position) instanceof KeyedChestBlockEntity chest && chest.isLocked()
                && !Locks.holdsMatchingKey(player, chest) && !player.getAbilities().instabuild;
    }

    /** Broken (with its key) or blown up: the contents spill out, and the lock with them. */
    @SuppressWarnings("deprecation")
    @Override
    public void onRemove(BlockState state, Level level, BlockPos position, BlockState newState, boolean isMoving) {
        boolean isReplaced = !state.is(newState.getBlock());
        if (isReplaced && level.getBlockEntity(position) instanceof KeyedChestBlockEntity chest) {
            Containers.dropContents(level, position, chest);
            chest.lock().ifPresent(cuts -> Containers.dropItemStack(level, position.getX(), position.getY(), position.getZ(),
                    cuts.applyTo(new ItemStack(Locks.lock()))));
            level.updateNeighbourForOutputSignal(position, this);
        }
        super.onRemove(state, level, position, newState, isMoving);
    }
}
