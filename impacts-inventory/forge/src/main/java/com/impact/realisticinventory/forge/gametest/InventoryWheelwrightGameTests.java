package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.wheelwright.WheelKind;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import com.impact.realisticinventory.wheelwright.WheelwrightMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The Wheelwright's Bench: wheels and carts are made on it (never at a crafting table), every cart rolls on a wheel made
 * there, taking the result uses up one of each ingredient, and closing the bench gives back what's left in its grid.
 * With Crafting installed the same tests build from Crafting's parts, looked up by ID.
 */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryWheelwrightGameTests {
    private static final BlockPos BENCH_POSITION = new BlockPos(1, 2, 1);
    private static final String WITH_CRAFTING_SUFFIX = "_with_" + InventoryCraftingGameTests.CRAFTING_MOD_ID;
    private static final int WHEELS_TO_MAKE = 2;
    private static final List<String> BENCH_MADE = Stream.concat(Arrays.stream(WheelKind.values()).map(kind -> kind.path),
            Arrays.stream(CartKind.values()).map(CartKind::bodyPath)).toList();

    private InventoryWheelwrightGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void wheelsAndCartsAreMadeAtTheBenchOnWheels(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (String path : BENCH_MADE) {
            Optional<Recipe<?>> recipe = loadedRecipe(recipes, path);
            helper.assertTrue(recipe.isPresent(), "There's a recipe for " + path);
            helper.assertTrue(recipe.get().getType() == Wheelwright.recipeType(), path + " is made at the Wheelwright's Bench, not a crafting table");
        }
        for (CartKind kind : CartKind.values()) {
            boolean bodyHasNoWheel = loadedRecipe(recipes, kind.bodyPath()).map(Recipe::getIngredients).orElseThrow().stream()
                    .noneMatch(InventoryWheelwrightGameTests::isWheel);
            helper.assertTrue(bodyHasNoWheel, "The " + kind.path + " body is made without wheels: they go on once it's placed");
        }
        CraftingContainer wheelGrid = TestCraftingGrids.holding(woodenWheelLayout());
        helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, wheelGrid, helper.getLevel()).isEmpty(), "A crafting table can't make a wheel");
        helper.assertTrue(recipes.getRecipeFor(Wheelwright.recipeType(), wheelGrid, helper.getLevel()).isPresent(), "The bench can");
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void takingTheResultUsesUpOneOfEachIngredient(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            WheelwrightMenu bench = openBench(helper, player);
            List<ItemStack> layout = woodenWheelLayout();
            for (int gridSlot = 0; gridSlot < layout.size(); gridSlot++) {
                bench.slots.get(WheelwrightMenu.FIRST_GRID_SLOT + gridSlot).set(layout.get(gridSlot).copyWithCount(WHEELS_TO_MAKE));
            }
            Item woodenWheel = Wheelwright.wheel(WheelKind.WOODEN);
            helper.assertTrue(bench.slots.get(WheelwrightMenu.RESULT_SLOT).getItem().is(woodenWheel), "The grid shows a wooden wheel");
            bench.clicked(WheelwrightMenu.RESULT_SLOT, 0, ClickType.PICKUP, player);
            helper.assertTrue(bench.getCarried().is(woodenWheel), "Clicking the result takes the wheel");
            boolean oneOfEachLeft = bench.slots.subList(WheelwrightMenu.FIRST_GRID_SLOT, WheelwrightMenu.BENCH_SLOT_COUNT).stream()
                    .allMatch(slot -> slot.getItem().getCount() == WHEELS_TO_MAKE - 1);
            helper.assertTrue(oneOfEachLeft, "Making it used up one of each ingredient");
            bench.setCarried(ItemStack.EMPTY);
            bench.clicked(WheelwrightMenu.RESULT_SLOT, 0, ClickType.QUICK_MOVE, player);
            helper.assertTrue(player.getInventory().countItem(woodenWheel) == 1, "Shift-clicking the result makes the next wheel into the pockets");
            helper.assertTrue(bench.slots.get(WheelwrightMenu.RESULT_SLOT).getItem().isEmpty(), "and nothing is left to make");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void closingTheBenchGivesBackItsGrid(GameTestHelper helper) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            WheelwrightMenu bench = openBench(helper, player);
            bench.slots.get(WheelwrightMenu.FIRST_GRID_SLOT).set(new ItemStack(Items.IRON_INGOT, 3));
            bench.removed(player);
            helper.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 3, "The iron left in the grid comes back to the player");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static WheelwrightMenu openBench(GameTestHelper helper, ServerPlayer player) {
        helper.setBlock(BENCH_POSITION, Wheelwright.bench());
        return new WheelwrightMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BENCH_POSITION)));
    }

    // The bench's recipe for this item that loads here: from Crafting's parts with Crafting installed, from vanilla's without.
    private static Optional<Recipe<?>> loadedRecipe(RecipeManager recipes, String path) {
        Optional<Recipe<?>> withCrafting = recipes.byKey(ResourceIds.of(InventoryMod.MOD_ID, path + WITH_CRAFTING_SUFFIX)).map(recipe -> recipe);
        return withCrafting.isPresent() ? withCrafting : recipes.byKey(ResourceIds.of(InventoryMod.MOD_ID, path)).map(recipe -> recipe);
    }

    private static boolean isWheel(Ingredient ingredient) {
        return Arrays.stream(WheelKind.values()).anyMatch(kind -> ingredient.test(new ItemStack(Wheelwright.wheel(kind))));
    }

    // Planks and sticks around a log hub, or with Crafting, trimmed planks and sticks around a fence post.
    private static List<ItemStack> woodenWheelLayout() {
        boolean hasCrafting = ImpactsLib.isLoaded(InventoryCraftingGameTests.CRAFTING_MOD_ID);
        ItemStack board = hasCrafting ? crafting("trimmed_planks") : new ItemStack(Items.OAK_PLANKS);
        ItemStack spoke = hasCrafting ? crafting("trimmed_stick") : new ItemStack(Items.STICK);
        ItemStack hub = hasCrafting ? crafting("fence_post") : new ItemStack(Items.OAK_LOG);
        return Stream.of(board, spoke, board, spoke, hub, spoke, board, spoke, board).map(ItemStack::copy).toList();
    }

    private static ItemStack crafting(String itemPath) {
        ResourceLocation itemId = ResourceIds.of(InventoryCraftingGameTests.CRAFTING_MOD_ID, itemPath);
        return new ItemStack(ResourceIds.item(itemId).orElseThrow(() -> new IllegalStateException("Crafting has no item " + itemId)));
    }
}
