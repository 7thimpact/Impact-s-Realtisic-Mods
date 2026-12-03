package com.impact.realisticfood.slab;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.impact.lib.ResourceIds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * An {@code impactsfood:searing} recipe: one item cooking on a heated Cooking Slab. It reads like a campfire recipe
 * ({@code ingredient}, {@code result}, {@code cookingtime}), and Food's server config sets its time.
 */
public final class SearingRecipe extends AbstractCookingRecipe {
    public SearingRecipe(ResourceLocation id, String group, CookingBookCategory category, Ingredient ingredient, ItemStack result, float experience,
                         int cookingTicks) {
        super(SearingRecipes.recipeType(), id, group, category, ingredient, result, experience, cookingTicks);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SearingRecipes.serializer();
    }

    /**
     * Reads and writes searing recipes in the shape vanilla's cooking recipes use. Vanilla's own cooking serializer can't
     * be built from loader-independent code (its recipe factory isn't public there).
     */
    public static final class Serializer implements RecipeSerializer<SearingRecipe> {
        private static final int DEFAULT_COOKING_TICKS = 200;
        private static final String GROUP_KEY = "group";
        private static final String CATEGORY_KEY = "category";
        private static final String INGREDIENT_KEY = "ingredient";
        private static final String RESULT_KEY = "result";
        private static final String EXPERIENCE_KEY = "experience";
        private static final String COOKING_TIME_KEY = "cookingtime";

        @Override
        public SearingRecipe fromJson(ResourceLocation id, JsonObject json) {
            String group = GsonHelper.getAsString(json, GROUP_KEY, "");
            CookingBookCategory category = CookingBookCategory.CODEC.byName(GsonHelper.getAsString(json, CATEGORY_KEY, null), CookingBookCategory.MISC);
            JsonElement ingredientJson = GsonHelper.isArrayNode(json, INGREDIENT_KEY) ? GsonHelper.getAsJsonArray(json, INGREDIENT_KEY)
                    : GsonHelper.getAsJsonObject(json, INGREDIENT_KEY);
            Ingredient ingredient = Ingredient.fromJson(ingredientJson);
            ItemStack result = resultFrom(json);
            float experience = GsonHelper.getAsFloat(json, EXPERIENCE_KEY, 0.0F);
            int cookingTicks = GsonHelper.getAsInt(json, COOKING_TIME_KEY, DEFAULT_COOKING_TICKS);
            return new SearingRecipe(id, group, category, ingredient, result, experience, cookingTicks);
        }

        @Override
        public SearingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            CookingBookCategory category = buffer.readEnum(CookingBookCategory.class);
            Ingredient ingredient = Ingredient.fromNetwork(buffer);
            ItemStack result = buffer.readItem();
            float experience = buffer.readFloat();
            int cookingTicks = buffer.readVarInt();
            return new SearingRecipe(id, group, category, ingredient, result, experience, cookingTicks);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, SearingRecipe recipe) {
            buffer.writeUtf(recipe.getGroup());
            buffer.writeEnum(recipe.category());
            recipe.getIngredients().get(0).toNetwork(buffer);
            buffer.writeItem(recipe.result);
            buffer.writeFloat(recipe.getExperience());
            buffer.writeVarInt(recipe.cookingTime);
        }

        // Vanilla writes the result as an item ID; an object with a count works too.
        private static ItemStack resultFrom(JsonObject json) {
            if (json.get(RESULT_KEY).isJsonObject()) {
                return ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, RESULT_KEY));
            }
            String itemId = GsonHelper.getAsString(json, RESULT_KEY);
            Item item = ResourceIds.tryParse(itemId).flatMap(ResourceIds::item)
                    .orElseThrow(() -> new IllegalStateException("Item " + itemId + " does not exist"));
            return new ItemStack(item);
        }
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(CookingSlabs.item(CookingSlabKind.STONE));
    }
}
