package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.weight.ItemWeights;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.carry.CarriedBlocks;
import com.impact.realisticinventory.cart.CartEntity;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.cart.DeckBlock;
import com.impact.realisticinventory.cart.DeckLoading;
import com.impact.realisticinventory.cart.DeckSpots;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.encumbrance.CarriedWeight;
import com.impact.realisticinventory.encumbrance.ContainedItems;
import com.impact.realisticinventory.forge.compat.carryon.CarryOnCompat;
import com.impact.realisticinventory.lock.KeyCuts;
import com.impact.realisticinventory.lock.KeyedChestBlockEntity;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** The Wagon's 4×2 block deck: what rides, loading and taking blocks off with what's stored in them, their weight, and Carry On. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryWagonDeckGameTests {
    private static final int IRON_IN_THE_CHEST = 20;
    private static final double WEIGHT_TOLERANCE = 1.0E-6;
    private static final int CHEST_SIZE = 27;

    private InventoryWagonDeckGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void onlySolidSinglePieceBlocksRide(GameTestHelper helper) {
        helper.assertTrue(DeckLoading.canRide(Blocks.CHEST.defaultBlockState()), "A chest rides");
        helper.assertTrue(DeckLoading.canRide(Blocks.STONE.defaultBlockState()), "So does stone");
        helper.assertFalse(DeckLoading.canRide(Blocks.OAK_DOOR.defaultBlockState()), "A door would leave its other half behind");
        helper.assertFalse(DeckLoading.canRide(Blocks.RED_BED.defaultBlockState()), "So would a bed");
        helper.assertFalse(DeckLoading.canRide(Blocks.TORCH.defaultBlockState()), "A torch isn't solid");
        helper.assertFalse(DeckLoading.canRide(Blocks.BEDROCK.defaultBlockState()), "Bedrock doesn't break");
        helper.assertFalse(DeckLoading.canRide(Blocks.BUDDING_AMETHYST.defaultBlockState()), "Budding amethyst is in the refuse tag");
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aChestOnTheDeckWeighsWithWhatsInIt(GameTestHelper helper) {
        ServerPlayer player = InventoryCartGameTests.joinInSurvival(helper);
        CartEntity wagon = InventoryCartGameTests.placeCart(helper, CartKind.WAGON);
        try {
            ItemStack fullChest = chestHolding(new ItemStack(Items.IRON_INGOT, IRON_IN_THE_CHEST));
            player.setItemInHand(InteractionHand.MAIN_HAND, fullChest.copy());
            double emptyLoad = wagon.load();
            wagon.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "Right-clicking the wagon with a chest puts it on the deck");
            helper.assertTrue(wagon.deck().blockCount() == 1, "The deck holds one block");
            helper.assertTrue(wagon.puller().isEmpty(), "and the click didn't take hold of the wagon");
            double expected = ItemWeights.of(new ItemStack(Items.CHEST)) + ItemWeights.of(new ItemStack(Items.IRON_INGOT, IRON_IN_THE_CHEST));
            helper.assertTrue(Math.abs(wagon.load() - emptyLoad - expected) < WEIGHT_TOLERANCE, "The chest and the iron in it count toward the wagon's load");
            helper.assertTrue(expected > ItemWeights.of(new ItemStack(Items.CHEST)), "The iron weighs something");
        } finally {
            wagon.discard();
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aBlockTakenOffKeepsWhatsInItWhenPlaced(GameTestHelper helper) {
        ServerPlayer player = InventoryCartGameTests.joinInSurvival(helper);
        CartEntity wagon = InventoryCartGameTests.placeCart(helper, CartKind.WAGON);
        BlockPos placedAt = helper.absolutePos(new BlockPos(0, 1, 0));
        try {
            wagon.putOnDeck(0, DeckBlock.fromItem((BlockItem) Items.CHEST, chestHolding(new ItemStack(Items.IRON_INGOT, IRON_IN_THE_CHEST))));
            // A full hand: with Carry On and both hands empty, the chest would go into the player's arms instead.
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STICK));
            wagon.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
            ItemStack taken = player.getInventory().items.stream().filter(stack -> stack.is(Items.CHEST)).findFirst().orElse(ItemStack.EMPTY);
            helper.assertTrue(!taken.isEmpty() && wagon.deck().isEmpty(), "A plain hit takes the chest off and gives it to the player");
            helper.assertTrue(ContainedItems.of(taken).stream().mapToInt(ItemStack::getCount).sum() == IRON_IN_THE_CHEST, "The chest item still holds the iron");
            helper.getLevel().setBlockAndUpdate(placedAt, Blocks.CHEST.defaultBlockState());
            BlockItem.updateCustomBlockEntityTag(helper.getLevel(), player, placedAt, taken);
            ChestBlockEntity placed = (ChestBlockEntity) helper.getLevel().getBlockEntity(placedAt);
            helper.assertTrue(placed.countItem(Items.IRON_INGOT) == IRON_IN_THE_CHEST, "Placed again, the chest holds the iron");
        } finally {
            helper.getLevel().setBlockAndUpdate(placedAt, Blocks.AIR.defaultBlockState());
            wagon.discard();
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aFullDeckTakesNoMoreAndABrokenWagonDropsItsBlocks(GameTestHelper helper) {
        ServerPlayer player = InventoryCartGameTests.joinInSurvival(helper);
        CartEntity wagon = InventoryCartGameTests.placeCart(helper, CartKind.WAGON);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_LOG, DeckSpots.SPOT_COUNT + 1));
            for (int spot = 0; spot <= DeckSpots.SPOT_COUNT; spot++) {
                wagon.interact(player, InteractionHand.MAIN_HAND);
            }
            helper.assertTrue(wagon.deck().blockCount() == DeckSpots.SPOT_COUNT, "The deck holds 8 blocks");
            helper.assertTrue(player.getMainHandItem().getCount() == 1, "The ninth log stays in hand");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setShiftKeyDown(true);
            Set<UUID> itemsAlreadyNearby = DroppedItems.idsNear(player);
            for (int hit = 0; hit < InventoryServerConfig.get().carts.hitsToBreak.get(); hit++) {
                wagon.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
            }
            int droppedLogs = DroppedItems.countNewNear(player, Items.OAK_LOG, itemsAlreadyNearby);
            helper.assertTrue(wagon.isRemoved() && droppedLogs == DeckSpots.SPOT_COUNT, "Breaking the wagon drops every block on its deck");
        } finally {
            wagon.discard();
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aLockedKeyedChestWontBreakForAnyoneWithoutItsKey(GameTestHelper helper) {
        ServerPlayer player = InventoryCartGameTests.joinInSurvival(helper);
        BlockPos chestAt = helper.absolutePos(new BlockPos(0, 1, 0));
        try {
            helper.getLevel().setBlockAndUpdate(chestAt, Locks.keyedChest(KeyedChestKind.WOODEN).defaultBlockState());
            ((KeyedChestBlockEntity) helper.getLevel().getBlockEntity(chestAt)).setLock(Optional.of(KeyCuts.uncut()));
            BlockEvent.BreakEvent breaking = new BlockEvent.BreakEvent(helper.getLevel(), chestAt, helper.getLevel().getBlockState(chestAt), player);
            MinecraftForge.EVENT_BUS.post(breaking);
            helper.assertTrue(breaking.isCanceled(), "The break is refused, so Carry On can't pick the chest up either");
            player.setItemInHand(InteractionHand.MAIN_HAND, KeyCuts.uncut().applyTo(new ItemStack(Locks.key())));
            BlockEvent.BreakEvent withKey = new BlockEvent.BreakEvent(helper.getLevel(), chestAt, helper.getLevel().getBlockState(chestAt), player);
            MinecraftForge.EVENT_BUS.post(withKey);
            helper.assertFalse(withKey.isCanceled(), "The key's holder may");
        } finally {
            helper.getLevel().setBlockAndUpdate(chestAt, Blocks.AIR.defaultBlockState());
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    /** Runs only with Carry On installed (the {@code inventory-with-carryon} setup). */
    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void carriedBlocksWeighAndRideTheDeck(GameTestHelper helper) {
        if (!ImpactsLib.isLoaded(CarryOnCompat.MOD_ID)) {
            helper.succeed();
            return;
        }
        ServerPlayer player = InventoryCartGameTests.joinInSurvival(helper);
        CartEntity wagon = InventoryCartGameTests.placeCart(helper, CartKind.WAGON);
        try {
            DeckBlock fullChest = DeckBlock.fromItem((BlockItem) Items.CHEST, chestHolding(new ItemStack(Items.IRON_INGOT, IRON_IN_THE_CHEST)));
            double emptyHanded = CarriedWeight.of(player);
            helper.assertTrue(CarriedBlocks.canStartCarrying(player), "Empty hands can carry a block");
            CarriedBlocks.startCarrying(player, fullChest);
            helper.assertTrue(Math.abs(CarriedWeight.of(player) - emptyHanded - fullChest.weight()) < WEIGHT_TOLERANCE,
                    "A carried chest weighs what it and its iron weigh");
            wagon.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(CarriedBlocks.carriedBlock(player).isEmpty() && wagon.deck().blockCount() == 1, "Right-clicking the wagon sets the carried chest on its deck");
            wagon.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
            helper.assertTrue(wagon.deck().isEmpty(), "A plain hit takes it off");
            List<ItemStack> carriedContents = CarriedBlocks.carriedBlock(player).map(block -> ContainedItems.of(block.asItem())).orElse(List.of());
            helper.assertTrue(carriedContents.stream().mapToInt(ItemStack::getCount).sum() == IRON_IN_THE_CHEST, "into the player's arms, iron and all");
            CarriedBlocks.stopCarrying(player);
        } finally {
            CarriedBlocks.stopCarrying(player);
            wagon.discard();
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    // A chest item holding these items, the way vanilla's pick-block with data or Inventory's deck writes it.
    private static ItemStack chestHolding(ItemStack... contents) {
        NonNullList<ItemStack> slots = NonNullList.withSize(CHEST_SIZE, ItemStack.EMPTY);
        for (int slot = 0; slot < contents.length; slot++) {
            slots.set(slot, contents[slot]);
        }
        CompoundTag blockEntityData = new CompoundTag();
        ContainerHelper.saveAllItems(blockEntityData, slots);
        ItemStack chest = new ItemStack(Items.CHEST);
        chest.addTagElement(BlockItem.BLOCK_ENTITY_TAG, blockEntityData);
        return chest;
    }
}
