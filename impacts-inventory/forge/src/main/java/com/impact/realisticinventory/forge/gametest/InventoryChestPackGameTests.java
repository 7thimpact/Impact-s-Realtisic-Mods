package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.forge.curios.CuriosWornSlots;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackContents;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.PackMenu;
import com.impact.realisticinventory.pack.PackMenus;
import com.impact.realisticinventory.pack.PackRows;
import com.impact.realisticinventory.pack.WornOn;
import com.impact.realisticinventory.pack.WornPack;
import com.impact.realisticinventory.pack.WornSlots;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

/** Packs on the chest (Curios's body slot): a second pack worn alongside the one on the back (requested by the user, Nov 2026). */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryChestPackGameTests {
    private static final int FIRST_SLOT = 0;
    private static final boolean IS_COSMETIC = false;
    private static final boolean IS_VISIBLE = true;
    private static final int SATCHEL_SLOTS = 3;
    private static final int FOUR_ROWS_OF_SLOTS = 36;
    private static final int FULL_STACK = 64;
    private static final int COBBLESTONE_COUNT = 5 * FULL_STACK;

    private InventoryChestPackGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void theChestIsCuriosBodySlot(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            helper.assertTrue(WornSlots.hasSlot(player, WornOn.CHEST), "Inventory's data gives every player Curios's body slot");
            WornSlots.set(player, WornOn.CHEST, new ItemStack(InventoryItems.leatherBackpack()));
            ItemStack inCurios = CuriosApi.getCuriosInventory(player).resolve()
                    .flatMap(curios -> curios.getStacksHandler(CuriosWornSlots.CHEST_SLOT_TYPE))
                    .map(handler -> handler.getStacks().getStackInSlot(FIRST_SLOT))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(inCurios.is(InventoryItems.leatherBackpack()), "The chest pack is in Curios's body slot");
            SlotContext chest = new SlotContext(CuriosWornSlots.CHEST_SLOT_TYPE, player, FIRST_SLOT, IS_COSMETIC, IS_VISIBLE);
            helper.assertTrue(CuriosApi.isStackValid(chest, new ItemStack(InventoryItems.slingBag())), "A Satchel fits the chest in Curios's screen");
            helper.assertTrue(CuriosApi.isStackValid(chest, new ItemStack(InventoryItems.leatherBackpack())), "and so does a Backpack");
            helper.assertFalse(CuriosApi.isStackValid(chest, new ItemStack(InventoryItems.pack(PackKind.LEATHER_DUFFLE_BAG))), "A Frame Pack is too big for the chest");
            helper.assertFalse(CuriosApi.isStackValid(chest, new ItemStack(Items.STONE)), "Stone doesn't");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void sneakRightClickWearsThePackOnTheChest(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            player.setShiftKeyDown(true);
            useInMainHand(player, new ItemStack(InventoryItems.leatherBackpack()));
            helper.assertTrue(WornSlots.get(player, WornOn.CHEST).is(InventoryItems.leatherBackpack()), "Sneak-right-click puts the pack on the chest");
            helper.assertTrue(WornSlots.get(player, WornOn.BACK).isEmpty(), "and leaves the back alone");
            player.setShiftKeyDown(false);
            useInMainHand(player, new ItemStack(InventoryItems.slingBag()));
            helper.assertTrue(WornSlots.get(player, WornOn.BACK).is(InventoryItems.slingBag()), "A plain right-click still wears it on the back");
            helper.assertTrue(WornSlots.get(player, WornOn.CHEST).is(InventoryItems.leatherBackpack()), "with the chest pack still on");
            helper.assertTrue(WornPack.worn(player).size() == 2, "Two packs are worn at once");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void pickupsFillTheBackPackThenTheChestPack(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            WornSlots.set(player, WornOn.BACK, new ItemStack(InventoryItems.slingBag()));
            WornSlots.set(player, WornOn.CHEST, new ItemStack(InventoryItems.leatherBackpack()));
            ItemStack cobblestone = new ItemStack(Items.COBBLESTONE, COBBLESTONE_COUNT);
            int movedCount = WornPack.placeInEmptySlots(player, cobblestone);
            int inBack = countIn(WornSlots.get(player, WornOn.BACK));
            int inChest = countIn(WornSlots.get(player, WornOn.CHEST));
            helper.assertTrue(movedCount == COBBLESTONE_COUNT && cobblestone.isEmpty(), "Both packs together take all five stacks");
            helper.assertTrue(inBack == SATCHEL_SLOTS * FULL_STACK, "The pack on the back fills first");
            helper.assertTrue(inChest == COBBLESTONE_COUNT - SATCHEL_SLOTS * FULL_STACK, "and the rest goes into the chest pack");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void bothPacksOpenTogetherAndKeepTheirOwnItems(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            ItemStack backPack = new ItemStack(InventoryItems.slingBag());
            WornSlots.set(player, WornOn.BACK, backPack);
            ItemStack chestPack = new ItemStack(InventoryItems.leatherBackpack());
            WornSlots.set(player, WornOn.CHEST, chestPack);
            PackMenus.openWornPack(player, WornOn.CHEST);
            helper.assertTrue(player.containerMenu instanceof PackMenu, "N opens the pack screen");
            PackMenu menu = (PackMenu) player.containerMenu;
            helper.assertTrue(menu.sections().size() == 2, "with both worn packs in it");
            helper.assertTrue(menu.sections().get(1).slotCount() == WornPack.slotCount(chestPack), "the chest pack after the back pack");
            // Rows: back pack's divider, its 3 slots, the chest pack's divider, its 9 slots.
            helper.assertFalse(menu.getSlot(FIRST_SLOT).isActive(), "The first row is the back pack's divider");
            menu.getSlot(PackRows.COLUMNS).set(new ItemStack(Items.BREAD));
            menu.getSlot(3 * PackRows.COLUMNS).set(new ItemStack(Items.APPLE));
            helper.assertTrue(PackContents.stacksIn(backPack).stream().anyMatch(stack -> stack.is(Items.BREAD)), "The back pack keeps its bread");
            helper.assertTrue(PackContents.stacksIn(chestPack).stream().anyMatch(stack -> stack.is(Items.APPLE)), "and the chest pack its apple");
            helper.assertFalse(PackContents.stacksIn(chestPack).stream().anyMatch(stack -> stack.is(Items.BREAD)), "each apart");
            WornSlots.set(player, WornOn.CHEST, ItemStack.EMPTY);
            helper.assertFalse(menu.stillValid(player), "Taking a pack off closes the screen");
            player.closeContainer();
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void manyRowsScrollAndShiftClickFillsTheBackPackFirst(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            ConfigOverrides.withValue(InventoryServerConfig.get().packs.largeBackpackSlots, FOUR_ROWS_OF_SLOTS, () -> {
                ItemStack backPack = new ItemStack(InventoryItems.pack(PackKind.LARGE_BACKPACK));
                WornSlots.set(player, WornOn.BACK, backPack);
                ItemStack chestPack = new ItemStack(InventoryItems.leatherBackpack());
                WornSlots.set(player, WornOn.CHEST, chestPack);
                PackMenus.openWornPack(player, WornOn.BACK);
                PackMenu menu = (PackMenu) player.containerMenu;
                // Rows: divider, 4 rows of a 36-slot Large Backpack, divider, 1 row of the Backpack: 7, so the window scrolls one row.
                helper.assertTrue(menu.rows().rowCount() == 7 && menu.rows().maximumScroll() == 1, "Seven rows scroll by one: " + menu.rows().rowCount());
                menu.sections().get(0).container().setItem(0, new ItemStack(Items.DIAMOND));
                helper.assertFalse(menu.getSlot(FIRST_SLOT).isActive(), "Before scrolling, the top row is the divider");
                helper.assertTrue(menu.clickMenuButton(player, 1), "Scrolling is a menu button click");
                helper.assertTrue(menu.getSlot(FIRST_SLOT).getItem().is(Items.DIAMOND), "After scrolling, the top row shows the Large Backpack's first slot");
                helper.assertFalse(menu.clickMenuButton(player, 2), "and it can't scroll past the end");
                int pocketSlot = menu.viewSlotCount();
                menu.getSlot(pocketSlot).set(new ItemStack(Items.COBBLESTONE, 64));
                menu.quickMoveStack(player, pocketSlot);
                helper.assertTrue(PackContents.stacksIn(backPack).stream().anyMatch(stack -> stack.is(Items.COBBLESTONE)), "Shift-click fills the back pack");
                helper.assertTrue(PackContents.stacksIn(chestPack).isEmpty(), "before the chest pack");
                player.closeContainer();
            });
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void bigPacksDontGoOnTheChest(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            helper.assertTrue(WornSlots.accepts(WornOn.CHEST, new ItemStack(InventoryItems.slingBag())), "A Sling Bag fits the chest");
            helper.assertTrue(WornSlots.accepts(WornOn.CHEST, new ItemStack(InventoryItems.leatherBackpack())), "A Backpack fits the chest");
            for (PackKind kind : List.of(PackKind.LEATHER_DUFFLE_BAG, PackKind.WOOL_DUFFLE_BAG, PackKind.LARGE_BACKPACK, PackKind.ENDERPACK)) {
                helper.assertFalse(WornSlots.accepts(WornOn.CHEST, new ItemStack(InventoryItems.pack(kind))), kind + " is too big for the chest");
            }
            player.setShiftKeyDown(true);
            useInMainHand(player, new ItemStack(InventoryItems.pack(PackKind.LEATHER_DUFFLE_BAG)));
            helper.assertTrue(WornSlots.get(player, WornOn.CHEST).isEmpty(), "Sneak-right-clicking a Duffle Bag doesn't put it on the chest");
            helper.assertTrue(player.getMainHandItem().is(InventoryItems.pack(PackKind.LEATHER_DUFFLE_BAG)), "and it stays in the hand");
            player.setShiftKeyDown(false);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }


    private static void useInMainHand(ServerPlayer player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        player.gameMode.useItem(player, player.level(), held, InteractionHand.MAIN_HAND);
    }

    private static int countIn(ItemStack pack) {
        return PackContents.stacksIn(pack).stream().mapToInt(ItemStack::getCount).sum();
    }
}
