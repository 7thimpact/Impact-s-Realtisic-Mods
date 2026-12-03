package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackContents;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.PackRules;
import com.impact.realisticinventory.pack.RetiredPack;
import com.impact.realisticinventory.pack.RetiredPacks;
import com.impact.realisticinventory.pack.WornOn;
import com.impact.realisticinventory.pack.WornSlots;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.stream.IntStream;

/** The packs from before the Mods.md overhaul turn into their new bags, carried or worn, keeping what fits and handing out the rest. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryRetiredPackGameTests {
    private static final int APPLE_COUNT = 5;
    private static final int NETHERITE_PACK_SLOTS = 36;
    private static final double DROP_SEARCH_BLOCKS = 4.0;

    private InventoryRetiredPackGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void everyOldPackConvertsToItsNearestBag(GameTestHelper helper) {
        for (RetiredPack retired : RetiredPack.values()) {
            ItemStack oldPack = new ItemStack(InventoryItems.retired(retired));
            ItemStack converted = RetiredPacks.converted(oldPack);
            helper.assertTrue(converted.is(InventoryItems.pack(retired.replacement())), retired + " becomes " + retired.replacement());
        }
        helper.assertTrue(RetiredPack.SATCHEL.replacement() == PackKind.SLING_BAG, "The Satchel becomes the Sling Bag");
        helper.assertTrue(RetiredPack.EXPEDITION_PACK.replacement() == PackKind.LARGE_BACKPACK, "The Expedition Pack becomes the Large Backpack");
        helper.assertTrue(RetiredPack.ENDER_PACK.replacement() == PackKind.ENDERPACK, "The Ender Pack becomes the Enderpack");
        helper.assertFalse(InventoryItems.creativeTabItems().stream().anyMatch(item -> InventoryItems.retiredPacks().contains(item)),
                "Old packs are hidden from the creative tab");
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aCarriedSatchelConvertsWithItsContents(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            ItemStack satchel = new ItemStack(InventoryItems.retired(RetiredPack.SATCHEL));
            NonNullList<ItemStack> slots = NonNullList.withSize(PackRules.MAXIMUM_SLOTS, ItemStack.EMPTY);
            slots.set(0, new ItemStack(Items.APPLE, APPLE_COUNT));
            PackContents.write(satchel, slots);
            player.getInventory().setItem(InventoryLayout.FIRST_POCKET_INDEX, satchel);
            RetiredPacks.convertCarried(player, player.getInventory().getItem(InventoryLayout.FIRST_POCKET_INDEX));
            ItemStack converted = player.getInventory().getItem(InventoryLayout.FIRST_POCKET_INDEX);
            helper.assertTrue(converted.is(InventoryItems.slingBag()), "The carried Satchel is now a Sling Bag");
            helper.assertTrue(InventoryPackGameTests.keepsTheApples(converted), "with its apples");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void aWornNetheritePackHandsOutWhatTheLargeBackpackCantHold(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            ItemStack netheritePack = new ItemStack(InventoryItems.retired(RetiredPack.NETHERITE_PACK));
            NonNullList<ItemStack> slots = NonNullList.withSize(PackRules.MAXIMUM_SLOTS, ItemStack.EMPTY);
            IntStream.range(0, NETHERITE_PACK_SLOTS).forEach(slot -> slots.set(slot, new ItemStack(Items.COBBLESTONE)));
            PackContents.write(netheritePack, slots);
            WornSlots.set(player, WornOn.BACK, netheritePack);
            RetiredPacks.convertWorn(player);
            ItemStack worn = WornSlots.get(player, WornOn.BACK);
            helper.assertTrue(worn.is(InventoryItems.pack(PackKind.LARGE_BACKPACK)), "The worn Netherite Pack is now a Large Backpack");
            int keptStacks = PackContents.stacksIn(worn).size();
            helper.assertTrue(keptStacks == PackKind.LARGE_BACKPACK.slotCount(), "It keeps as many stacks as it holds: " + keptStacks);
            int handedOut = player.getInventory().countItem(Items.COBBLESTONE) + countDroppedNear(helper, player);
            helper.assertTrue(keptStacks + handedOut == NETHERITE_PACK_SLOTS, "and nothing is lost: " + handedOut + " handed out");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static int countDroppedNear(GameTestHelper helper, ServerPlayer player) {
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(DROP_SEARCH_BLOCKS),
                drop -> drop.getItem().is(Items.COBBLESTONE));
        int count = drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum();
        drops.forEach(ItemEntity::discard);
        return count;
    }
}
