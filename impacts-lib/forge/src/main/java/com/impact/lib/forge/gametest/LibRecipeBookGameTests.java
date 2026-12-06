package com.impact.lib.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.crafting.RecipeBookIngredients;
import com.impact.lib.crafting.ToolCrafting;
import com.impact.lib.crafting.ToolCraftingRecipe;
import com.impact.lib.merging.StackMergeRule;
import com.impact.lib.merging.StackMerging;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Tool-crafting recipes in the vanilla recipe book, and stacks merging by a mod's rule. */
@GameTestHolder(ImpactsLib.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LibRecipeBookGameTests {
    private static final String EMPTY_TEMPLATE = "empty";
    private static final String TEST_MERGE_KEY = "impactslib_gametest:merge_value";

    private LibRecipeBookGameTests() {
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void aSmallToolRecipeShowsInTheInventoryBookWithItsTool(GameTestHelper helper) {
        ToolCraftingRecipe recipe = shapelessRecipe("book_small", 2, Items.SHEARS);
        helper.assertFalse(recipe.isSpecial(), "A tool recipe shows in the recipe book");
        helper.assertTrue(recipe.canCraftInDimensions(2, 2), "Two items and a tool fit the 2x2 grid");
        helper.assertTrue(recipe instanceof IShapedRecipe<?> shaped && shaped.getRecipeWidth() == 2 && shaped.getRecipeHeight() == 2,
                "The book places it in a 2x2 box");
        NonNullList<Ingredient> book = RecipeBookIngredients.of(recipe);
        helper.assertTrue(book.stream().anyMatch(ingredient -> ingredient.test(new ItemStack(Items.SHEARS))), "The book shows the tool");
        helper.assertTrue(recipe.getIngredients().size() == 2, "while getIngredients stays the shape's");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void aToolNeedsItsOwnCell(GameTestHelper helper) {
        ToolCraftingRecipe fourAndTool = shapelessRecipe("book_four", 4, Items.SHEARS);
        helper.assertFalse(fourAndTool.canCraftInDimensions(2, 2), "Four items and a tool don't fit the 2x2 grid");
        helper.assertTrue(fourAndTool.canCraftInDimensions(3, 3), "but fit the 3x3");
        NonNullList<Ingredient> fullGrid = NonNullList.withSize(9, Ingredient.of(Items.STICK));
        ShapedRecipe full = new ShapedRecipe(ResourceIds.of(ImpactsLib.MOD_ID, "gametest/book_full"), "", CraftingBookCategory.MISC, 3, 3, fullGrid,
                new ItemStack(Items.STONE));
        ToolCraftingRecipe fullAndTool = ToolCrafting.newRecipe(full, List.of(Ingredient.of(Items.SHEARS)), 1, List.of(), List.of(),
                ToolCraftingRecipe.NO_CRAFT_TICKS, Optional.empty());
        helper.assertTrue(fullAndTool.isSpecial(), "A full 3x3 shape and a tool can't show in the book");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void theBookCountsAWornTool(GameTestHelper helper) {
        shapelessRecipe("book_worn", 1, Items.SHEARS);
        ItemStack worn = new ItemStack(Items.SHEARS);
        worn.setDamageValue(5);
        helper.assertTrue(ToolCrafting.isBookTool(worn), "Worn shears are a tool-crafting tool");
        StackedContents contents = new StackedContents();
        contents.accountSimpleStack(worn);
        helper.assertTrue(contents.contents.get(StackedContents.getStackingIndex(worn)) == 1, "The recipe book counts worn tools");
        ItemStack wornSword = new ItemStack(Items.WOODEN_SWORD);
        wornSword.setDamageValue(5);
        StackedContents swordContents = new StackedContents();
        swordContents.accountSimpleStack(wornSword);
        helper.assertTrue(swordContents.contents.get(StackedContents.getStackingIndex(wornSword)) == 0, "but still skips other worn items");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void mergedStacksKeepTheLowestValue(GameTestHelper helper) {
        StackMergeRule rule = StackMerging.keepingLowest(TEST_MERGE_KEY, (first, second, gameTime) -> true);
        StackMerging.register(rule);
        try {
            ItemStack older = breadWithValue(100L);
            ItemStack newer = breadWithValue(900L);
            helper.assertTrue(ItemStack.isSameItemSameTags(newer, older), "Stacks differing only in a rule's key merge");
            helper.assertTrue(valueOf(older) == 100L && valueOf(newer) == 900L, "Comparing them changes neither stack");
            newer.grow(1);
            helper.assertTrue(valueOf(newer) == 100L && valueOf(older) == 100L, "The stack that grows in the merge keeps the lowest value");

            helper.assertFalse(ItemStack.matches(breadWithValue(900L), breadWithValue(100L)), "Vanilla's change check still sees the difference");
            helper.assertTrue(ItemHandlerHelper.canItemStacksStack(breadWithValue(900L), breadWithValue(100L)), "Forge's stacking check agrees with the rule");

            SimpleContainer freshChest = new SimpleContainer(1);
            freshChest.setItem(0, breadWithValue(900L));
            freshChest.addItem(breadWithValue(100L));
            helper.assertTrue(freshChest.getItem(0).getCount() == 2 && valueOf(freshChest.getItem(0)) == 100L,
                    "Topping up fresh food with older food keeps the older time");
            SimpleContainer oldChest = new SimpleContainer(1);
            oldChest.setItem(0, breadWithValue(100L));
            oldChest.addItem(breadWithValue(900L));
            helper.assertTrue(oldChest.getItem(0).getCount() == 2 && valueOf(oldChest.getItem(0)) == 100L,
                    "and topping up old food with fresh food never makes it fresher");

            ItemStack named = breadWithValue(50L);
            named.getOrCreateTag().putString("other", "different");
            helper.assertFalse(ItemStack.isSameItemSameTags(named, older), "Any other difference still keeps them apart");
        } finally {
            StackMerging.unregister(rule);
        }
        helper.succeed();
    }

    private static ItemStack breadWithValue(long value) {
        ItemStack bread = new ItemStack(Items.BREAD);
        bread.getOrCreateTag().putLong(TEST_MERGE_KEY, value);
        return bread;
    }

    private static long valueOf(ItemStack stack) {
        return stack.getOrCreateTag().getLong(TEST_MERGE_KEY);
    }

    private static ToolCraftingRecipe shapelessRecipe(String name, int ingredientCount, net.minecraft.world.item.Item tool) {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.addAll(Collections.nCopies(ingredientCount, Ingredient.of(Items.STICK)));
        ShapelessRecipe shape = new ShapelessRecipe(ResourceIds.of(ImpactsLib.MOD_ID, "gametest/" + name), "", CraftingBookCategory.MISC,
                new ItemStack(Items.STONE), ingredients);
        return ToolCrafting.newRecipe(shape, List.of(Ingredient.of(tool)), 1, List.of(), List.of(), ToolCraftingRecipe.NO_CRAFT_TICKS, Optional.empty());
    }
}
