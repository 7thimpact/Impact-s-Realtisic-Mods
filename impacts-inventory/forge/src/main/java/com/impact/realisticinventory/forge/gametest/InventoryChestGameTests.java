package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.chest.ChestMaterial;
import com.impact.realisticinventory.chest.Chests;
import com.impact.realisticinventory.lock.KeyCuts;
import com.impact.realisticinventory.lock.KeyedChestBlock;
import com.impact.realisticinventory.lock.KeyedChestBlockEntity;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * The chests: plain and keyed material chests join into double chests like vanilla's, keyed ones take longer to break,
 * obsidian and netherite ones shrug off explosions, a lock on a double chest locks both halves, and the Leather-Lined
 * Chest and Barrel hold 54 stacks of food and drink only.
 */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryChestGameTests {
    private static final String LIB_NAMESPACE = InventorySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = InventorySkeletonGameTests.EMPTY_TEMPLATE;
    private static final BlockPos FIRST_CHEST = new BlockPos(1, 2, 1);
    private static final BlockPos SECOND_CHEST = new BlockPos(2, 2, 1);
    private static final int SINGLE_SLOTS = 27;
    private static final int DOUBLE_SLOTS = 54;
    private static final double BREAK_TIME_MULTIPLIER = 2.5;
    private static final float BLAST_PROOF = 1200.0F;
    private static final double CLOSE = 1.0E-4;

    private InventoryChestGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void materialChestsHold27AndJoinIntoDoubleChests(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            for (ChestMaterial material : Chests.PLAIN_MATERIALS) {
                assertJoins(helper, player, Chests.plainChest(material));
            }
            assertJoins(helper, player, Locks.keyedChest(KeyedChestKind.STONE));
            placeAt(helper, player, Chests.linedChest(), FIRST_CHEST);
            placeAt(helper, player, Chests.linedChest(), SECOND_CHEST);
            boolean bothSingle = helper.getBlockState(FIRST_CHEST).getValue(ChestBlock.TYPE) == ChestType.SINGLE
                    && helper.getBlockState(SECOND_CHEST).getValue(ChestBlock.TYPE) == ChestType.SINGLE;
            helper.assertTrue(bothSingle, "Leather-Lined Chests never join");
            clear(helper);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static void assertJoins(GameTestHelper helper, ServerPlayer player, Block chest) {
        placeAt(helper, player, chest, FIRST_CHEST);
        Container single = ChestBlock.getContainer((ChestBlock) chest, helper.getBlockState(FIRST_CHEST), helper.getLevel(), helper.absolutePos(FIRST_CHEST), true);
        helper.assertTrue(single != null && single.getContainerSize() == SINGLE_SLOTS, chest + " holds 27 stacks");
        placeAt(helper, player, chest, SECOND_CHEST);
        BlockState joined = helper.getBlockState(FIRST_CHEST);
        Container both = ChestBlock.getContainer((ChestBlock) chest, joined, helper.getLevel(), helper.absolutePos(FIRST_CHEST), true);
        helper.assertTrue(joined.getValue(ChestBlock.TYPE) != ChestType.SINGLE && both != null && both.getContainerSize() == DOUBLE_SLOTS,
                "Two " + chest + "s side by side make a double chest of 54");
        clear(helper);
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void keyedChestsTakeLongerToBreakAndObsidianAndNetheriteOnesAreBlastProof(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            ServerLevel level = helper.getLevel();
            BlockPos chestAt = helper.absolutePos(FIRST_CHEST);
            for (KeyedChestKind kind : KeyedChestKind.values()) {
                Block plain = kind.material == ChestMaterial.WOOD ? Blocks.CHEST : Chests.plainChest(kind.material);
                helper.setBlock(FIRST_CHEST, plain);
                float plainProgress = helper.getBlockState(FIRST_CHEST).getDestroyProgress(player, level, chestAt);
                helper.setBlock(FIRST_CHEST, Locks.keyedChest(kind));
                float keyedProgress = helper.getBlockState(FIRST_CHEST).getDestroyProgress(player, level, chestAt);
                helper.assertTrue(Math.abs(plainProgress / keyedProgress - BREAK_TIME_MULTIPLIER) < CLOSE,
                        kind.path + " takes 2.5 times as long to break as its plain chest: " + plainProgress + " / " + keyedProgress);
            }
            for (ChestMaterial material : Chests.PLAIN_MATERIALS) {
                boolean isBlastProof = Chests.plainChest(material).getExplosionResistance() >= BLAST_PROOF;
                helper.assertTrue(isBlastProof == material.isBlastProof, material.path + " chest blast-proof: " + isBlastProof);
            }
            helper.assertTrue(Chests.plainChest(ChestMaterial.OBSIDIAN).getExplosionResistance() >= BLAST_PROOF
                    && Chests.plainChest(ChestMaterial.NETHERITE).getExplosionResistance() >= BLAST_PROOF
                    && Locks.keyedChest(KeyedChestKind.OBSIDIAN).getExplosionResistance() >= BLAST_PROOF, "Obsidian and Netherite chests are blast-proof");
            helper.assertTrue(Chests.plainChestItem(ChestMaterial.NETHERITE).isFireResistant(), "and a Netherite Chest's item survives fire");
            clear(helper);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aLockOnADoubleChestLocksBothHalves(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            placeAt(helper, player, Locks.keyedChest(KeyedChestKind.IRON), FIRST_CHEST);
            placeAt(helper, player, Locks.keyedChest(KeyedChestKind.IRON), SECOND_CHEST);
            KeyedChestBlockEntity first = (KeyedChestBlockEntity) helper.getBlockEntity(FIRST_CHEST);
            KeyedChestBlockEntity second = (KeyedChestBlockEntity) helper.getBlockEntity(SECOND_CHEST);
            KeyCuts cuts = new KeyCuts(new int[] {1, 2, 3, 4, 5});
            useWith(helper, player, cuts.applyTo(new ItemStack(Locks.lock())), FIRST_CHEST);
            helper.assertTrue(first.isLocked() && second.isLocked() && second.isLockShared(), "One lock locks both halves");
            helper.assertTrue(KeyedChestBlock.isGuardedFrom(player, helper.getLevel(), helper.absolutePos(SECOND_CHEST)), "Neither half breaks without the key");
            useWith(helper, player, ItemStack.EMPTY, SECOND_CHEST);
            helper.assertTrue(player.containerMenu == player.inventoryMenu, "nor opens");
            player.setShiftKeyDown(true);
            useWith(helper, player, cuts.applyTo(new ItemStack(Locks.key())), SECOND_CHEST);
            helper.assertTrue(!first.isLocked() && !second.isLocked(), "Sneak-using the key on either half takes the lock out of both");
            int locksBack = player.getInventory().countItem(Locks.lock());
            helper.assertTrue(locksBack == 1, "and gives back the one lock: " + locksBack);
            clear(helper);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void linedStorageHolds54StacksOfFoodAndDrinkOnly(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            for (Block lined : new Block[] {Chests.linedChest(), Chests.linedBarrel()}) {
                helper.setBlock(FIRST_CHEST, lined);
                Container storage = (Container) helper.getBlockEntity(FIRST_CHEST);
                helper.assertTrue(storage.getContainerSize() == DOUBLE_SLOTS, lined + " holds 54 stacks");
                helper.assertTrue(storage.canPlaceItem(0, new ItemStack(Items.BREAD)) && storage.canPlaceItem(0, new ItemStack(Items.POTION))
                        && storage.canPlaceItem(0, new ItemStack(Items.MILK_BUCKET)), "Food, water bottles and milk go in");
                helper.assertFalse(storage.canPlaceItem(0, new ItemStack(Items.COBBLESTONE)), "Cobblestone doesn't");
                useWith(helper, player, ItemStack.EMPTY, FIRST_CHEST);
                AbstractContainerMenu menu = player.containerMenu;
                helper.assertTrue(menu != player.inventoryMenu, "It opens");
                helper.assertFalse(menu.getSlot(0).mayPlace(new ItemStack(Items.IRON_INGOT)), "and its slots refuse iron");
                helper.assertTrue(menu.getSlot(0).mayPlace(new ItemStack(Items.COOKED_BEEF)), "but take cooked beef");
                player.closeContainer();
            }
            clear(helper);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    // Placed as a player facing south places it, so two side by side along x face the same way.
    private static void placeAt(GameTestHelper helper, ServerPlayer player, Block chest, BlockPos relative) {
        player.setYRot(0.0F);
        BlockPos below = helper.absolutePos(relative).below();
        helper.getLevel().setBlockAndUpdate(below, Blocks.STONE.defaultBlockState());
        ItemStack stack = new ItemStack(chest.asItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(below).add(0.0, 0.5, 0.0), Direction.UP, below, false);
        ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit));
    }

    private static void useWith(GameTestHelper helper, ServerPlayer player, ItemStack held, BlockPos relative) {
        BlockPos chestAt = helper.absolutePos(relative);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(chestAt), Direction.NORTH, chestAt, false);
        helper.getLevel().getBlockState(chestAt).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
    }

    private static void clear(GameTestHelper helper) {
        for (BlockPos chest : new BlockPos[] {FIRST_CHEST, SECOND_CHEST}) {
            if (helper.getBlockEntity(chest) instanceof Container container) {
                container.clearContent();
            }
            helper.getLevel().removeBlock(helper.absolutePos(chest), false);
        }
    }
}
