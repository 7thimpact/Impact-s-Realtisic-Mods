package com.impact.lib.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.crafting.Byproduct;
import com.impact.lib.crafting.CraftRemainder;
import com.impact.lib.crafting.ToolCraftingGridLayout;
import com.impact.lib.crafting.ToolCraftingRecipe;
import com.impact.lib.event.ImpactsEvents;
import com.impact.lib.event.WaterFilled;
import com.impact.lib.forge.crafting.WaterBottleIngredient;
import com.impact.lib.fuel.FuelRegistry;
import com.impact.lib.gametest.CraftingGrids;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.grinding.BowlContents;
import com.impact.lib.grinding.BowlLook;
import com.impact.lib.grinding.Grinding;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Lib's food slice: tool crafting, the water bottle ingredient, heat sources, fuel, boiling and the water-filled event. */
@GameTestHolder(ImpactsLib.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LibFoodSystemsGameTests {
    private static final String EMPTY_TEMPLATE = "empty";
    private static final int TOOL_SLOT = 1;
    private static final int FOOD_SLOT = 0;
    private static final int TEST_BURN_TICKS = 50;
    private static final BlockPos HEAT_TEST_POSITION = BlockPos.ZERO;

    private LibFoodSystemsGameTests() {
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void aGrinderBowlLooksLikeWhatItHolds(GameTestHelper helper) {
        ItemStack bowl = new ItemStack(Grinding.woodenBowl());
        helper.assertTrue(BowlLook.of(bowl) == BowlLook.EMPTY, "An empty bowl looks empty");
        BowlContents.write(bowl, List.of(new ItemStack(Items.WHEAT, 3)));
        helper.assertTrue(BowlLook.of(bowl) == BowlLook.GRAIN, "Wheat looks like grain");
        BowlContents.write(bowl, List.of(new ItemStack(Items.SUGAR_CANE)));
        helper.assertTrue(BowlLook.of(bowl) == BowlLook.SUGAR_CANE, "Sugar cane looks like sugar cane");
        BowlContents.write(bowl, List.of(new ItemStack(Items.POPPY)));
        helper.assertTrue(BowlLook.of(bowl) == BowlLook.FLOWERS, "A poppy looks like flowers");
        BowlContents.write(bowl, List.of(new ItemStack(Items.BLUE_DYE), new ItemStack(Items.GREEN_DYE)));
        helper.assertTrue(BowlLook.of(bowl) == BowlLook.GROUND, "Anything else is a ground heap");
        helper.assertTrue(BowlLook.GROUND.propertyValue() > BowlLook.BONE.propertyValue(), "Each look has its own property value");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void toolsStayInTheGridAndTakeDamage(GameTestHelper helper) {
        ToolCraftingRecipe cutting = cuttingRecipe(List.of());
        CraftingContainer grid = gridWith(new ItemStack(Items.BEEF), new ItemStack(Items.IRON_SWORD));
        helper.assertTrue(cutting.matches(grid, helper.getLevel()), "Beef and a tool in any slot match");
        helper.assertTrue(cutting.assemble(grid, helper.getLevel().registryAccess()).is(Items.COOKED_BEEF), "The result comes out");
        NonNullList<ItemStack> remaining = cutting.getRemainingItems(grid);
        helper.assertTrue(remaining.get(TOOL_SLOT).is(Items.IRON_SWORD) && remaining.get(TOOL_SLOT).getDamageValue() == 1,
                "The tool comes back with 1 damage");
        helper.assertTrue(remaining.get(FOOD_SLOT).isEmpty(), "The beef is used up");
        helper.assertFalse(cutting.matches(gridWith(new ItemStack(Items.BEEF), ItemStack.EMPTY), helper.getLevel()), "No tool, no match");
        helper.assertFalse(cutting.matches(gridWith(new ItemStack(Items.BEEF), new ItemStack(Items.DIRT)), helper.getLevel()),
                "An item without durability is never a tool");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void byproductsGoToTheCraftingPlayer(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            ToolCraftingRecipe cutting = cuttingRecipe(List.of(new Byproduct(new ItemStack(Items.BONE), 1.0F)));
            ForgeHooks.setCraftingPlayer(player);
            cutting.getRemainingItems(gridWith(new ItemStack(Items.BEEF), new ItemStack(Items.IRON_SWORD)));
            helper.assertTrue(player.getInventory().countItem(Items.BONE) == 1, "The crafting player gets the bone");
        } finally {
            ForgeHooks.setCraftingPlayer(null);
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void remaindersAndNbtCopyFollowTheRecipe(GameTestHelper helper) {
        ItemStack waterBottle = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        ItemStack namedPaper = new ItemStack(Items.PAPER);
        namedPaper.getOrCreateTag().putString("impactslibtest:mark", "kept");
        ShapelessRecipe shape = new ShapelessRecipe(ResourceIds.of(ImpactsLib.MOD_ID, "test_dough"), "", CraftingBookCategory.MISC,
                new ItemStack(Items.BOOK), NonNullList.of(Ingredient.EMPTY, WaterBottleIngredient.INSTANCE, Ingredient.of(Items.PAPER)));
        ToolCraftingRecipe recipe = new ToolCraftingRecipe(shape, List.of(), 1, List.of(),
                List.of(new CraftRemainder(WaterBottleIngredient.INSTANCE, new ItemStack(Items.GLASS_BOTTLE))), ToolCraftingRecipe.NO_CRAFT_TICKS,
                Optional.of(Ingredient.of(Items.PAPER)));
        CraftingContainer grid = gridWith(waterBottle, namedPaper);
        helper.assertTrue(recipe.matches(grid, helper.getLevel()), "A water bottle and paper match");
        CompoundTag resultTag = recipe.assemble(grid, helper.getLevel().registryAccess()).getTag();
        helper.assertTrue(resultTag != null && "kept".equals(resultTag.getString("impactslibtest:mark")), "The result takes the paper's NBT");
        helper.assertTrue(recipe.getRemainingItems(grid).get(FOOD_SLOT).is(Items.GLASS_BOTTLE), "The water bottle leaves a glass bottle");
        ItemStack awkwardPotion = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD);
        helper.assertFalse(WaterBottleIngredient.INSTANCE.test(awkwardPotion), "Other potions aren't water");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void heatSourcesCountOnlyWhileLit(GameTestHelper helper) {
        BlockPos position = helper.absolutePos(HEAT_TEST_POSITION);
        helper.setBlock(HEAT_TEST_POSITION, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        helper.assertTrue(ImpactsLib.isHeated(helper.getLevel(), position), "A lit campfire heats");
        helper.setBlock(HEAT_TEST_POSITION, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        helper.assertFalse(ImpactsLib.isHeated(helper.getLevel(), position), "An unlit campfire doesn't");
        helper.setBlock(HEAT_TEST_POSITION, Blocks.MAGMA_BLOCK);
        helper.assertTrue(ImpactsLib.isHeated(helper.getLevel(), position), "Magma heats");
        helper.setBlock(HEAT_TEST_POSITION, Blocks.STONE);
        helper.assertFalse(ImpactsLib.isHeated(helper.getLevel(), position), "Stone doesn't");
        helper.setBlock(HEAT_TEST_POSITION, Blocks.AIR);
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void fuelBoilingAndWaterFilledReachTheirListeners(GameTestHelper helper) {
        FuelRegistry.register(Items.STRUCTURE_VOID, TEST_BURN_TICKS);
        helper.assertTrue(ForgeHooks.getBurnTime(new ItemStack(Items.STRUCTURE_VOID), null) == TEST_BURN_TICKS, "Furnaces see Lib's burn time");
        BlockPos boilingPosition = helper.absolutePos(HEAT_TEST_POSITION);
        helper.assertFalse(ImpactsLib.isBoiling(helper.getLevel(), boilingPosition), "Nothing boils without a provider saying so");
        ImpactsLib.registerBoilingProvider("impactslibtest", (level, position) -> position.equals(boilingPosition));
        helper.assertTrue(ImpactsLib.isBoiling(helper.getLevel(), boilingPosition), "A provider's answer is used");
        List<WaterFilled> received = new ArrayList<>();
        ImpactsEvents.onWaterFilled(received::add);
        ImpactsEvents.postWaterFilled(new WaterFilled(null, new ItemStack(Items.WATER_BUCKET), helper.getLevel(), boilingPosition, true));
        helper.assertTrue(received.size() == 1 && received.get(0).boiled(), "Listeners get the water-filled event");
        helper.succeed();
    }

    private static ToolCraftingRecipe cuttingRecipe(List<Byproduct> byproducts) {
        ShapelessRecipe shape = new ShapelessRecipe(ResourceIds.of(ImpactsLib.MOD_ID, "test_cutting"), "", CraftingBookCategory.MISC,
                new ItemStack(Items.COOKED_BEEF), NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.BEEF)));
        return new ToolCraftingRecipe(shape, List.of(Ingredient.of(Items.IRON_SWORD)), 1, byproducts, List.of(),
                ToolCraftingRecipe.NO_CRAFT_TICKS, Optional.empty());
    }

    // The food goes in the first slot and the tool in the second.
    private static CraftingContainer gridWith(ItemStack first, ItemStack second) {
        return CraftingGrids.of(first, second);
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void toolCraftingFitsGridsForJeisPlusButton(GameTestHelper helper) {
        Ingredient planks = Ingredient.of(Items.OAK_PLANKS);
        Ingredient saw = Ingredient.of(Items.SHEARS);
        ShapedRecipe twoAcross = new ShapedRecipe(ResourceIds.of(ImpactsLib.MOD_ID, "test_two_across"), "", CraftingBookCategory.MISC, 2, 1,
                NonNullList.of(Ingredient.EMPTY, planks, planks), new ItemStack(Items.STICK));
        helper.assertTrue(ToolCraftingGridLayout.gridIndexes(toolRecipe(twoAcross, saw), 3, 3).equals(Optional.of(List.of(0, 1, 2))),
                "A two-wide shape takes the first two slots and the tool the next");
        ShapedRecipe withGap = new ShapedRecipe(ResourceIds.of(ImpactsLib.MOD_ID, "test_with_gap"), "", CraftingBookCategory.MISC, 3, 2,
                NonNullList.of(Ingredient.EMPTY, planks, Ingredient.EMPTY, planks, planks, planks, planks), new ItemStack(Items.STICK));
        helper.assertTrue(ToolCraftingGridLayout.gridIndexes(toolRecipe(withGap, saw), 3, 3).equals(Optional.of(List.of(0, 1, 2, 3, 4, 5, 1))),
                "A tool can take a gap in the shape");
        helper.assertTrue(ToolCraftingGridLayout.gridIndexes(toolRecipe(withGap, saw), 2, 2).isEmpty(), "A three-wide shape doesn't fit the 2x2 grid");
        ShapelessRecipe threeLoose = new ShapelessRecipe(ResourceIds.of(ImpactsLib.MOD_ID, "test_three_loose"), "", CraftingBookCategory.MISC,
                new ItemStack(Items.STICK), NonNullList.of(Ingredient.EMPTY, planks, planks, planks));
        helper.assertTrue(ToolCraftingGridLayout.gridIndexes(toolRecipe(threeLoose, saw), 2, 2).equals(Optional.of(List.of(0, 1, 2, 3))),
                "Three loose ingredients and a tool fill the 2x2 grid");
        helper.assertTrue(ToolCraftingGridLayout.gridIndexes(new ToolCraftingRecipe(threeLoose, List.of(saw, saw), 1, List.of(), List.of(),
                ToolCraftingRecipe.NO_CRAFT_TICKS, Optional.empty()), 2, 2).isEmpty(), "but not with a second tool");
        helper.succeed();
    }

    private static ToolCraftingRecipe toolRecipe(CraftingRecipe shape, Ingredient tool) {
        return new ToolCraftingRecipe(shape, List.of(tool), 1, List.of(), List.of(), ToolCraftingRecipe.NO_CRAFT_TICKS, Optional.empty());
    }
}
