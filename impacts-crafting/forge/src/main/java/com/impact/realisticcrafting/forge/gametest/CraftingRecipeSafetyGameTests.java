package com.impact.realisticcrafting.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.recipe.VanillaRecipeReplacements;
import com.impact.realisticcrafting.timing.CraftDepthTable;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Crafting with other mods' recipe handling: a replaced vanilla recipe that a recipe mod (KubeJS) loads anyway is taken
 * out again, and a recipe that throws doesn't stop the depth table. Each test changes the live recipe set and puts it
 * back within the same tick, so no other test sees the change.
 */
@GameTestHolder(CraftingMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CraftingRecipeSafetyGameTests {
    private static final String LIB_NAMESPACE = CraftingSkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = CraftingSkeletonGameTests.EMPTY_TEMPLATE;
    private static final ResourceLocation VANILLA_OAK_PLANKS = ResourceIds.of("minecraft", "oak_planks");
    private static final ResourceLocation CRAFTING_OAK_PLANKS = ResourceIds.of(CraftingMod.MOD_ID, "oak_planks");
    private static final ResourceLocation BROKEN_RECIPE = ResourceIds.of(CraftingMod.MOD_ID, "gametest_broken_recipe");
    private static final int VANILLA_PLANKS_PER_LOG = 4;

    private CraftingRecipeSafetyGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void replacedVanillaRecipesLoadedAnywayAreRemoved(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        List<Recipe<?>> original = List.copyOf(recipes.getRecipes());
        try {
            helper.assertTrue(recipes.byKey(VANILLA_OAK_PLANKS).isEmpty(), "Vanilla's oak planks recipe isn't loaded");
            recipes.replaceRecipes(withExtra(original, vanillaOakPlanks()));
            helper.assertTrue(recipes.byKey(VANILLA_OAK_PLANKS).isPresent(), "A recipe mod brought vanilla's oak planks back");
            int removed = VanillaRecipeReplacements.removeReplacedFrom(recipes);
            helper.assertTrue(removed == 1, "One recipe is taken out, not " + removed);
            helper.assertTrue(recipes.byKey(VANILLA_OAK_PLANKS).isEmpty(), "Vanilla's oak planks recipe is gone again");
            helper.assertTrue(recipes.byKey(CRAFTING_OAK_PLANKS).isPresent(), "Crafting's own oak planks recipe stays");
            helper.assertTrue(VanillaRecipeReplacements.removeReplacedFrom(recipes) == 0, "A clean recipe set is left alone");
        } finally {
            recipes.replaceRecipes(original);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aRecipeThatThrowsDoesNotStopTheDepthTable(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        RecipeManager recipes = server.getRecipeManager();
        List<Recipe<?>> original = List.copyOf(recipes.getRecipes());
        int chestDepth = CraftDepthTable.depthOf(Items.CHEST).orElse(-1);
        try {
            recipes.replaceRecipes(withExtra(original, new BrokenRecipe()));
            CraftDepthTable.rebuild(recipes, server.registryAccess());
            helper.assertTrue(CraftDepthTable.depthOf(Items.CHEST).orElse(-1) == chestDepth, "The rest of the table is built as before");
            helper.assertTrue(CraftDepthTable.recipeDepth(new BrokenRecipe()).isEmpty(), "The broken recipe falls back to the default time");
        } finally {
            recipes.replaceRecipes(original);
            CraftDepthTable.rebuild(recipes, server.registryAccess());
        }
        helper.succeed();
    }

    private static List<Recipe<?>> withExtra(List<Recipe<?>> recipes, Recipe<?> extra) {
        List<Recipe<?>> withExtra = new ArrayList<>(recipes);
        withExtra.add(extra);
        return withExtra;
    }

    private static ShapelessRecipe vanillaOakPlanks() {
        NonNullList<Ingredient> ingredients = NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.OAK_LOG));
        return new ShapelessRecipe(VANILLA_OAK_PLANKS, "planks", CraftingBookCategory.BUILDING, new ItemStack(Items.OAK_PLANKS, VANILLA_PLANKS_PER_LOG),
                ingredients);
    }

    /** Another mod's dynamic recipe that throws whenever it's asked for its result or its ingredients. */
    private static final class BrokenRecipe implements CraftingRecipe {
        @Override
        public boolean matches(CraftingContainer grid, Level level) {
            return false;
        }

        @Override
        public ItemStack assemble(CraftingContainer grid, RegistryAccess registryAccess) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return true;
        }

        @Override
        public ItemStack getResultItem(RegistryAccess registryAccess) {
            throw new IllegalStateException("gametest: a recipe that can't name its result");
        }

        @Override
        public NonNullList<Ingredient> getIngredients() {
            throw new IllegalStateException("gametest: a recipe that can't list its ingredients");
        }

        @Override
        public ResourceLocation getId() {
            return BROKEN_RECIPE;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return RecipeSerializer.SHAPELESS_RECIPE;
        }

        @Override
        public CraftingBookCategory category() {
            return CraftingBookCategory.MISC;
        }
    }
}
