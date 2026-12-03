package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.hotbar.HandRefill;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackContents;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.PackSorting;
import com.impact.realisticinventory.pack.WornOn;
import com.impact.realisticinventory.pack.WornSlots;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.function.Consumer;

/** QoL: a hand whose stack is used up refills from the pockets, then a worn pack (dropped or moved stacks don't); packs show how full they are and sort. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryRefillGameTests {
    private static final int POCKET = InventoryLayout.FIRST_POCKET_INDEX + 2;
    private static final int TORCHES_IN_PACK = 8;
    private static final int DIRT_IN_POCKET = 5;

    private InventoryRefillGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aUsedUpStackRefillsFromThePockets(GameTestHelper helper) {
        withPlayer(helper, player -> {
            Inventory inventory = player.getInventory();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
            inventory.setItem(POCKET, new ItemStack(Items.DIRT, DIRT_IN_POCKET));
            HandRefill.tick(player);
            player.getMainHandItem().shrink(1);
            HandRefill.tick(player);
            helper.assertTrue(player.getMainHandItem().is(Items.DIRT) && player.getMainHandItem().getCount() == DIRT_IN_POCKET,
                    "Placing the last dirt brings the pocket's dirt to the hand");
            helper.assertTrue(inventory.getItem(POCKET).isEmpty(), "and empties that pocket");
        });
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aBrokenToolRefillsWithAnotherOfItsKind(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ItemStack worn = new ItemStack(Items.IRON_PICKAXE);
            worn.setDamageValue(worn.getMaxDamage() - 1);
            ItemStack spare = new ItemStack(Items.IRON_PICKAXE);
            spare.setDamageValue(10);
            player.setItemInHand(InteractionHand.MAIN_HAND, worn);
            player.getInventory().setItem(POCKET, spare);
            HandRefill.tick(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            HandRefill.tick(player);
            helper.assertTrue(player.getMainHandItem().is(Items.IRON_PICKAXE), "The spare pickaxe replaces the broken one, however worn");
        });
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void theOffHandRefillsFromAWornPack(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ItemStack backpack = new ItemStack(InventoryItems.leatherBackpack());
            NonNullList<ItemStack> packSlots = NonNullList.withSize(9, ItemStack.EMPTY);
            packSlots.set(0, new ItemStack(Items.TORCH, TORCHES_IN_PACK));
            PackContents.write(backpack, packSlots);
            WornSlots.set(player, WornOn.BACK, backpack);
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
            HandRefill.tick(player);
            player.getOffhandItem().shrink(1);
            HandRefill.tick(player);
            helper.assertTrue(player.getOffhandItem().is(Items.TORCH) && player.getOffhandItem().getCount() == TORCHES_IN_PACK,
                    "With none in the pockets, the torches come out of the worn pack");
            helper.assertTrue(PackContents.stacksIn(WornSlots.get(player, WornOn.BACK)).isEmpty(), "and the pack is written back");
        });
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void droppedOrMovedStacksDontRefill(GameTestHelper helper) {
        withPlayer(helper, player -> {
            Inventory inventory = player.getInventory();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
            inventory.setItem(POCKET, new ItemStack(Items.DIRT, DIRT_IN_POCKET));
            HandRefill.tick(player);
            HandRefill.onItemTossed(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            HandRefill.tick(player);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "Dropping the stack leaves the hand empty");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
            HandRefill.tick(player);
            inventory.setItem(InventoryLayout.FIRST_POCKET_INDEX, player.getMainHandItem().copy());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            HandRefill.tick(player);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "Moving the stack into a pocket isn't using it up");
        });
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void refillingCanBeSwitchedOff(GameTestHelper helper) {
        ConfigOverrides.withValue(InventoryServerConfig.get().hotbar.isAutoRefillOn, false, () -> withPlayer(helper, player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
            player.getInventory().setItem(POCKET, new ItemStack(Items.DIRT, DIRT_IN_POCKET));
            HandRefill.tick(player);
            player.getMainHandItem().shrink(1);
            HandRefill.tick(player);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "hotbar.autoRefill off leaves the hand empty");
        }));
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void packsShowHowFullTheyAre(GameTestHelper helper) {
        ItemStack backpack = new ItemStack(InventoryItems.leatherBackpack());
        helper.assertFalse(backpack.isBarVisible(), "An empty pack shows no bar");
        NonNullList<ItemStack> packSlots = NonNullList.withSize(9, ItemStack.EMPTY);
        for (int slot = 0; slot < 3; slot++) {
            packSlots.set(slot, new ItemStack(Items.TORCH));
        }
        PackContents.write(backpack, packSlots);
        helper.assertTrue(backpack.isBarVisible(), "A pack with something in it shows a bar");
        helper.assertTrue(backpack.getBarWidth() == Math.round(13.0F * 3 / 9), "A third-full backpack fills a third of the bar");
        helper.assertFalse(new ItemStack(InventoryItems.pack(PackKind.ENDERPACK)).isBarVisible(),
                "The Enderpack holds nothing itself, so it shows no bar");
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void sortingMergesAndOrdersAPack(GameTestHelper helper) {
        SimpleContainer pack = new SimpleContainer(9);
        pack.setItem(1, new ItemStack(Items.TORCH, 10));
        pack.setItem(3, new ItemStack(Items.APPLE, 2));
        pack.setItem(5, new ItemStack(Items.TORCH, 60));
        pack.setItem(8, new ItemStack(Items.APPLE, 3));
        int stacksBefore = PackSorting.sort(pack);
        helper.assertTrue(stacksBefore == 4, "The pack held four stacks");
        helper.assertTrue(pack.getItem(0).is(Items.APPLE) && pack.getItem(0).getCount() == 5, "The apples merge into the first slot");
        helper.assertTrue(pack.getItem(1).is(Items.TORCH) && pack.getItem(1).getCount() == 64, "The torches fill a stack");
        helper.assertTrue(pack.getItem(2).is(Items.TORCH) && pack.getItem(2).getCount() == 6, "and the rest sits right after it");
        helper.assertTrue(pack.getItem(3).isEmpty() && pack.getItem(8).isEmpty(), "leaving the other slots empty");
        helper.succeed();
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            test.accept(player);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
