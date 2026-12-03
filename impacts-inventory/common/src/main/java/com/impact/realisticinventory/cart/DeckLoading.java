package com.impact.realisticinventory.cart;

import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.carry.CarriedBlocks;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.pack.InventoryTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.IntPredicate;

/**
 * Putting blocks on a Wagon's deck and taking them off:
 * <ul>
 *   <li>right-click the wagon while carrying a block with Carry On: the block, and whatever is stored in it, goes onto
 *       the spot you aim at, or the first free one;</li>
 *   <li>right-click the wagon holding a block item: one goes on the same way;</li>
 *   <li>attack the wagon without sneaking: the block you aim at (or the last one) comes off. With Carry On and both
 *       hands empty you carry it off in your arms; otherwise it comes off as its item, carrying what was stored in it.</li>
 * </ul>
 * Only solid, single-piece blocks with an item ride: no beds, doors or blocks in {@code #impactsinventory:wagon_deck_refuses}.
 */
public final class DeckLoading {
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    private static final double SIGHT_REACH = 5.0;

    private DeckLoading() {
    }

    /** Right-click on a wagon. False when the player carries no block and holds no block item that can ride, so the click does what it usually does. */
    public static boolean load(CartEntity wagon, Player player) {
        Optional<DeckBlock> carried = CarriedBlocks.carriedBlock(player).filter(block -> canRide(block.state()));
        ItemStack held = player.getMainHandItem();
        Optional<DeckBlock> fromHand = held.getItem() instanceof BlockItem blockItem ? Optional.of(DeckBlock.fromItem(blockItem, held)) : Optional.empty();
        Optional<DeckBlock> loaded = carried.or(() -> fromHand.filter(block -> canRide(block.state())));
        if (loaded.isEmpty()) {
            return false;
        }
        OptionalInt aimed = aimedSpot(wagon, player, wagon.deck()::isFree);
        OptionalInt spot = aimed.isPresent() ? aimed : wagon.deck().firstFreeSpot();
        if (spot.isEmpty()) {
            player.displayClientMessage(Component.translatable(InventoryTranslations.DECK_FULL), true);
            return true;
        }
        if (wagon.level().isClientSide) {
            return true;
        }
        if (carried.isPresent()) {
            CarriedBlocks.stopCarrying(player);
        } else if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        DeckBlock block = new DeckBlock(standalone(loaded.get().state()), loaded.get().blockEntityData());
        wagon.putOnDeck(spot.getAsInt(), block);
        LOG.debug(InventoryLogCategories.CARTS, "block loaded onto deck", "block", block.state().getBlock().getDescriptionId(), "spot", spot.getAsInt(),
                "carried", carried.isPresent(), "by", player.getScoreboardName());
        return true;
    }

    /** A plain attack on a wagon: the aimed (or last) block comes off to the attacker. False when the deck is empty. */
    public static boolean takeOff(CartEntity wagon, Player player) {
        OptionalInt aimed = aimedSpot(wagon, player, filled -> !wagon.deck().isFree(filled));
        OptionalInt spot = aimed.isPresent() ? aimed : wagon.deck().lastFilledSpot();
        if (spot.isEmpty()) {
            return false;
        }
        boolean carriesIt = CarriedBlocks.canStartCarrying(player);
        wagon.takeFromDeck(spot.getAsInt()).ifPresent(block -> {
            if (carriesIt) {
                CarriedBlocks.startCarrying(player, block);
            } else {
                ImpactsItems.giveOrDrop(player, block.asItem());
            }
            LOG.debug(InventoryLogCategories.CARTS, "block taken off deck", "block", block.state().getBlock().getDescriptionId(), "spot", spot.getAsInt(),
                    "carried", carriesIt, "by", player.getScoreboardName());
        });
        return true;
    }

    /** Solid, single-piece blocks that break and have an item; beds and doors would leave their other half behind. */
    public static boolean canRide(BlockState state) {
        boolean isMultiPart = state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || state.hasProperty(BlockStateProperties.BED_PART);
        boolean isSolid = !state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
        boolean breaks = state.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) >= 0.0F;
        return !state.isAir() && !isMultiPart && isSolid && breaks && state.getBlock().asItem() != Items.AIR && !state.is(InventoryTags.WAGON_DECK_REFUSES);
    }

    // Half of a double chest rides as a single chest, and nothing rides waterlogged.
    private static BlockState standalone(BlockState state) {
        BlockState single = state.hasProperty(ChestBlock.TYPE) ? state.setValue(ChestBlock.TYPE, ChestType.SINGLE) : state;
        return single.hasProperty(BlockStateProperties.WATERLOGGED) ? single.setValue(BlockStateProperties.WATERLOGGED, false) : single;
    }

    private static OptionalInt aimedSpot(CartEntity wagon, Player player, IntPredicate isWanted) {
        Vec3 eye = player.getEyePosition();
        Vec3 sightEnd = eye.add(player.getViewVector(1.0F).scale(SIGHT_REACH));
        return DeckSpots.aimedSpot(eye, sightEnd, wagon.position(), wagon.getYRot(), isWanted);
    }
}
