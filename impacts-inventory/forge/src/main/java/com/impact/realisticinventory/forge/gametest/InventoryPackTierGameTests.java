package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.encumbrance.PackWeights;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackContents;
import com.impact.realisticinventory.pack.PackEffects;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.PackMenu;
import com.impact.realisticinventory.pack.PackMenus;
import com.impact.realisticinventory.pack.PackRules;
import com.impact.realisticinventory.pack.PlacedPackBlockEntity;
import com.impact.realisticinventory.pack.PlacedPacks;
import com.impact.realisticinventory.pack.WornOn;
import com.impact.realisticinventory.pack.WornPack;
import com.impact.realisticinventory.pack.WornSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.function.Supplier;

/**
 * The bag ladder: each bag holds more than the last, only the Large Backpack slows its wearer, each upgrade keeps the
 * contents up to the Large Backpack, and the Enderpack opens its wearer's Ender Chest, worn or set down. Without
 * Crafting the upgrades use the vanilla-material recipes, with it Crafting's.
 */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryPackTierGameTests {
    private static final String CRAFTING_MOD_ID = InventoryCraftingGameTests.CRAFTING_MOD_ID;
    private static final List<PackKind> LEATHER_LADDER = List.of(PackKind.SLING_BAG, PackKind.LEATHER_BACKPACK, PackKind.LEATHER_DUFFLE_BAG,
            PackKind.LARGE_BACKPACK);
    private static final double SPEED_TOLERANCE = 0.0001;
    private static final int APPLE_COUNT = 5;

    private InventoryPackTierGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void everyTierHoldsMoreAndOnlyTheLargeBackpackSlows(GameTestHelper helper) {
        for (int tier = 1; tier < LEATHER_LADDER.size(); tier++) {
            PackKind smaller = LEATHER_LADDER.get(tier - 1);
            PackKind bigger = LEATHER_LADDER.get(tier);
            helper.assertTrue(bigger.slotCount() > smaller.slotCount(), bigger + " holds more than " + smaller);
        }
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            double normalSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
            for (PackKind kind : PackKind.values()) {
                boolean shouldSlow = kind == PackKind.LARGE_BACKPACK;
                helper.assertTrue(PackWeights.baseSlowness(kind) > 0.0 == shouldSlow, kind + ": only the Large Backpack slows walking");
            }
            WornSlots.set(player, WornOn.BACK, new ItemStack(InventoryItems.pack(PackKind.LARGE_BACKPACK)));
            PackEffects.tick(player);
            double expected = normalSpeed * (1.0 - PackWeights.baseSlowness(PackKind.LARGE_BACKPACK));
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - expected) < SPEED_TOLERANCE, "by its packs.slowness");
            PackMenus.openWornPack(player, WornOn.BACK);
            helper.assertTrue(player.containerMenu instanceof PackMenu menu && menu.sections().get(0).slotCount() == PackKind.LARGE_BACKPACK.slotCount(),
                    "The worn Large Backpack opens with all 27 slots");
            player.closeContainer();
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void upgradesKeepTheContentsUpToTheLargeBackpack(GameTestHelper helper) {
        ItemStack woolBackpack = woolBackpackOfApples();
        ItemStack woolDuffleBag = craftUpgrade(helper, "wool_duffle_bag",
                List.of(new ItemStack(Items.STRING), ItemStack.EMPTY, new ItemStack(Items.STRING),
                        new ItemStack(Items.WHITE_WOOL), woolBackpack, new ItemStack(Items.WHITE_WOOL),
                        new ItemStack(Items.WHITE_WOOL), new ItemStack(Items.WHITE_WOOL), new ItemStack(Items.WHITE_WOOL)),
                () -> List.of(woolBackpack, new ItemStack(Items.WHITE_WOOL), new ItemStack(Items.WHITE_WOOL), new ItemStack(Items.WHITE_WOOL),
                        crafting("twine"), crafting("twine"), crafting("bone_needle")));
        helper.assertTrue(woolDuffleBag.is(InventoryItems.pack(PackKind.WOOL_DUFFLE_BAG)), "Wool and string make the wool duffle bag");
        helper.assertTrue(InventoryPackGameTests.keepsTheApples(woolDuffleBag), "It keeps the backpack's contents");
        ItemStack largeBackpack = craftUpgrade(helper, "large_backpack",
                List.of(new ItemStack(Items.LEATHER), new ItemStack(Items.CHEST), new ItemStack(Items.LEATHER),
                        new ItemStack(Items.IRON_INGOT), woolDuffleBag, new ItemStack(Items.IRON_INGOT),
                        new ItemStack(Items.LEATHER), new ItemStack(Items.LEATHER), new ItemStack(Items.LEATHER)),
                () -> List.of(woolDuffleBag, crafting("wooden_frame"), crafting("chest_top"), crafting("iron_rivets"),
                        crafting("leather_panel"), crafting("leather_panel"), crafting("twine"), crafting("bone_needle")));
        helper.assertTrue(largeBackpack.is(InventoryItems.pack(PackKind.LARGE_BACKPACK)), "Either duffle bag upgrades into the Large Backpack");
        helper.assertTrue(InventoryPackGameTests.keepsTheApples(largeBackpack), "It keeps the contents");
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void theEnderpackOpensYourEnderChest(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        BlockPos placedAt = helper.absolutePos(BlockPos.ZERO.above());
        try {
            WornSlots.set(player, WornOn.BACK, new ItemStack(InventoryItems.pack(PackKind.ENDERPACK)));
            PackMenus.openWornPack(player, WornOn.BACK);
            helper.assertTrue(isEnderChestOpen(player), "The worn Enderpack opens the wearer's Ender Chest");
            player.closeContainer();
            helper.assertTrue(WornPack.placeInEmptySlots(player, new ItemStack(Items.APPLE)) == 0, "Pickups don't go into the Ender Chest");
            helper.setBlock(BlockPos.ZERO, Blocks.STONE);
            PlacedPacks.place(helper.getLevel(), placedAt, Direction.SOUTH, new ItemStack(InventoryItems.pack(PackKind.ENDERPACK)));
            helper.assertTrue(helper.getLevel().getBlockEntity(placedAt) instanceof PlacedPackBlockEntity, "The Enderpack sets down");
            PackMenus.openPlacedPack(player, (PlacedPackBlockEntity) helper.getLevel().getBlockEntity(placedAt));
            helper.assertTrue(isEnderChestOpen(player), "Set down, it opens the opener's Ender Chest, like an ender chest block");
            player.closeContainer();
        } finally {
            helper.getLevel().removeBlock(placedAt, false);
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static boolean isEnderChestOpen(ServerPlayer player) {
        return player.containerMenu instanceof ChestMenu chest && chest.getContainer() == player.getEnderChestInventory();
    }

    private static ItemStack woolBackpackOfApples() {
        ItemStack woolBackpack = new ItemStack(InventoryItems.pack(PackKind.WOOL_BACKPACK));
        NonNullList<ItemStack> slots = NonNullList.withSize(PackRules.MAXIMUM_SLOTS, ItemStack.EMPTY);
        slots.set(0, new ItemStack(Items.APPLE, APPLE_COUNT));
        PackContents.write(woolBackpack, slots);
        return woolBackpack;
    }

    // Without Crafting the vanilla-material recipe (laid out row by row in a 3x3 grid), with it Crafting's sewn version.
    private static ItemStack craftUpgrade(GameTestHelper helper, String packName, List<ItemStack> aloneGrid,
                                          Supplier<List<ItemStack>> craftingGrid) {
        boolean hasCrafting = ImpactsLib.isLoaded(CRAFTING_MOD_ID);
        String recipeName = hasCrafting ? packName + "_with_" + CRAFTING_MOD_ID : packName;
        CraftingRecipe recipe = recipe(helper, ResourceIds.of(InventoryMod.MOD_ID, recipeName), CraftingRecipe.class);
        CraftingContainer grid = TestCraftingGrids.holding(hasCrafting ? craftingGrid.get() : aloneGrid);
        helper.assertTrue(recipe.matches(grid, helper.getLevel()), "The " + recipeName + " recipe matches its ingredients");
        return recipe.assemble(grid, helper.getLevel().registryAccess());
    }

    private static <T extends Recipe<?>> T recipe(GameTestHelper helper, ResourceLocation recipeId, Class<T> type) {
        Recipe<?> loaded = helper.getLevel().getRecipeManager().byKey(recipeId).orElseThrow(() -> new IllegalStateException("No recipe " + recipeId));
        return type.cast(loaded);
    }

    private static ItemStack crafting(String itemPath) {
        ResourceLocation itemId = ResourceIds.of(CRAFTING_MOD_ID, itemPath);
        Item item = ResourceIds.item(itemId).orElseThrow(() -> new IllegalStateException("Crafting has no item " + itemId));
        return new ItemStack(item);
    }
}
