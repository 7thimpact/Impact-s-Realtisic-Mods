package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.lock.KeyCuts;
import com.impact.realisticinventory.lock.KeyedChestBlockEntity;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.lock.PunchCutterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;

/** Keyed Chests, Keys and Locks: punching them at the Iron Punch Cutter, fitting a lock, and only the matching key opening it. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryKeyedChestGameTests {
    private static final BlockPos CHEST_POSITION = new BlockPos(1, 2, 1);
    private static final int IRON_FOR_A_KEY_AND_A_LOCK = 5;
    private static final int DEEPEST_PIN = 2;
    private static final int STARTING_LEVELS = 20;
    private static final int KEY_LEVELS = 2;
    private static final int LOCK_LEVELS = 8;

    private InventoryKeyedChestGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void theCutterPunchesAKeyFromOneIronAndALockFromFour(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            player.giveExperienceLevels(STARTING_LEVELS);
            PunchCutterMenu cutter = new PunchCutterMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
            cutter.slots.get(PunchCutterMenu.INPUT_SLOT).set(new ItemStack(Items.IRON_INGOT, IRON_FOR_A_KEY_AND_A_LOCK));
            for (int raise = 0; raise < KeyCuts.DEEPEST_CUT; raise++) {
                cutter.clickMenuButton(player, DEEPEST_PIN);
            }
            helper.assertFalse(cutter.clickMenuButton(player, DEEPEST_PIN), "A pin can't be cut past 6");
            cutter.clickMenuButton(player, 0);
            helper.assertTrue(cutter.cuts().describe().equals("1-0-6-0-0"), "The pins read as set: " + cutter.cuts());
            helper.assertTrue(cutter.clickMenuButton(player, PunchCutterMenu.CUT_KEY_BUTTON), "Key cuts a key");
            ItemStack key = cutter.slots.get(PunchCutterMenu.RESULT_SLOT).getItem();
            helper.assertTrue(key.is(Locks.key()) && KeyCuts.of(key).map(cutter.cuts()::matches).orElse(false), "The key carries the cuts");
            helper.assertTrue(cutter.slots.get(PunchCutterMenu.INPUT_SLOT).getItem().getCount() == IRON_FOR_A_KEY_AND_A_LOCK - 1, "A key costs one iron");
            helper.assertFalse(cutter.clickMenuButton(player, PunchCutterMenu.CUT_LOCK_BUTTON), "Nothing is cut while the result slot is full");
            cutter.slots.get(PunchCutterMenu.RESULT_SLOT).set(ItemStack.EMPTY);
            helper.assertTrue(cutter.clickMenuButton(player, PunchCutterMenu.CUT_LOCK_BUTTON), "Lock cuts a lock");
            helper.assertTrue(cutter.slots.get(PunchCutterMenu.INPUT_SLOT).getItem().isEmpty(), "A lock costs four iron, the 2x2 plate");
            helper.assertTrue(cutter.slots.get(PunchCutterMenu.RESULT_SLOT).getItem().is(Locks.lock()), "The result is a lock");
            helper.assertTrue(player.experienceLevel == STARTING_LEVELS - KEY_LEVELS - LOCK_LEVELS, "A key costs 2 levels and a lock 8: " + player.experienceLevel);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void cuttingTakesLevelsAndACutKeyCanBeCopiedIntoALock(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            PunchCutterMenu cutter = new PunchCutterMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
            cutter.slots.get(PunchCutterMenu.INPUT_SLOT).set(new ItemStack(Items.IRON_INGOT, IRON_FOR_A_KEY_AND_A_LOCK));
            player.giveExperienceLevels(KEY_LEVELS - 1);
            helper.assertFalse(cutter.clickMenuButton(player, PunchCutterMenu.CUT_KEY_BUTTON), "Without 2 levels, no key is cut");
            player.giveExperienceLevels(1);
            helper.assertTrue(cutter.clickMenuButton(player, PunchCutterMenu.CUT_KEY_BUTTON), "With them, it is");
            ItemStack key = cutter.slots.get(PunchCutterMenu.RESULT_SLOT).remove(1);
            helper.assertTrue(cutter.slots.get(PunchCutterMenu.RESULT_SLOT).getItem().isEmpty(), "Taking the key empties the result slot");
            helper.assertTrue(cutter.clickMenuButton(player, PunchCutterMenu.CUT_KEY_BUTTON) == false, "and with no levels left no second key is cut");
            KeyCuts pattern = new KeyCuts(new int[] {4, 1, 0, 5, 3});
            Slot patternSlot = cutter.slots.get(PunchCutterMenu.PATTERN_SLOT);
            helper.assertTrue(patternSlot.mayPlace(pattern.applyTo(new ItemStack(Locks.key()))), "A cut key goes into the pattern slot");
            helper.assertFalse(patternSlot.mayPlace(new ItemStack(Locks.key())), "an uncut one doesn't");
            patternSlot.set(pattern.applyTo(new ItemStack(Locks.key())));
            helper.assertTrue(cutter.cuts().matches(pattern), "The pins take the pattern's cuts: " + cutter.cuts());
            player.giveExperienceLevels(LOCK_LEVELS);
            helper.assertTrue(cutter.clickMenuButton(player, PunchCutterMenu.CUT_LOCK_BUTTON), "A lock is cut after the key was taken");
            ItemStack lock = cutter.slots.get(PunchCutterMenu.RESULT_SLOT).getItem();
            helper.assertTrue(KeyCuts.of(lock).map(pattern::matches).orElse(false), "and it matches the pattern key");
            helper.assertTrue(key.is(Locks.key()), "The first key is still a key");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void onlyTheMatchingKeyOpensALockedChest(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        BlockPos chestAt = helper.absolutePos(CHEST_POSITION);
        try {
            helper.setBlock(CHEST_POSITION, Locks.keyedChest(KeyedChestKind.OBSIDIAN));
            KeyedChestBlockEntity chest = (KeyedChestBlockEntity) helper.getLevel().getBlockEntity(chestAt);
            KeyCuts cuts = new KeyCuts(new int[] {3, 0, 6, 2, 1});
            KeyCuts otherCuts = new KeyCuts(new int[] {3, 0, 6, 2, 2});
            useWith(helper, player, cuts.applyTo(new ItemStack(Locks.lock())), chestAt);
            helper.assertTrue(chest.lock().equals(Optional.of(cuts)), "Using a cut lock fits it to the chest");
            helper.assertTrue(player.getMainHandItem().isEmpty(), "and uses the lock up");
            helper.assertFalse(chest.canPlaceItem(0, new ItemStack(Items.STONE)), "Hoppers can't reach into a locked chest");
            useWith(helper, player, ItemStack.EMPTY, chestAt);
            helper.assertFalse(player.containerMenu instanceof ChestMenu, "An empty hand can't open it");
            useWith(helper, player, otherCuts.applyTo(new ItemStack(Locks.key())), chestAt);
            helper.assertFalse(player.containerMenu instanceof ChestMenu, "nor a key cut differently");
            BlockState state = helper.getLevel().getBlockState(chestAt);
            helper.assertTrue(state.getDestroyProgress(player, helper.getLevel(), chestAt) == 0.0F, "and nobody without the key can break it");
            useWith(helper, player, cuts.applyTo(new ItemStack(Locks.key())), chestAt);
            helper.assertTrue(player.containerMenu instanceof ChestMenu, "The matching key opens it");
            player.closeContainer();
            player.setShiftKeyDown(true);
            useWith(helper, player, cuts.applyTo(new ItemStack(Locks.key())), chestAt);
            helper.assertFalse(chest.isLocked(), "Sneak-using the matching key takes the lock out");
            helper.assertTrue(player.getInventory().countItem(Locks.lock()) == 1, "and gives it back");
        } finally {
            helper.getLevel().removeBlock(chestAt, false);
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static void useWith(GameTestHelper helper, ServerPlayer player, ItemStack held, BlockPos chestAt) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(chestAt), Direction.NORTH, chestAt, false);
        helper.getLevel().getBlockState(chestAt).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
    }
}
