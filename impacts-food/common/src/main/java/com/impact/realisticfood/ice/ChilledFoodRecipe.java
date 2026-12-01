package com.impact.realisticfood.ice;

import com.impact.lib.temperature.Coolants;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.registry.FoodItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * {@code impactsfood:chilled_food}: one ice cube and up to eight of the same food (one per slot) chill that food to
 * {@code ice.chilledAboveCoolant}°F above the ice cube. The ice cube is used up. Bottles are Vitality's to chill.
 */
public final class ChilledFoodRecipe extends CustomRecipe {
    public ChilledFoodRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        return find(grid).isPresent();
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess registryAccess) {
        return find(grid).map(parts -> {
            ItemStack chilled = parts.food().copyWithCount(parts.foodSlots());
            double iceCube = Coolants.of(new ItemStack(FoodItems.iceCubes())).orElse(FoodServerConfig.get().ice.iceCubeFahrenheit.get());
            ItemTemperatures.set(chilled, iceCube + FoodServerConfig.get().ice.chilledAboveCoolant.get());
            return chilled;
        }).orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ChilledFoodRecipes.serializer();
    }

    // Exactly one ice cube, and one or more slots holding the same food (same item and tags).
    private static Optional<Parts> find(CraftingContainer grid) {
        ItemStack food = ItemStack.EMPTY;
        int foodSlots = 0;
        int iceCubes = 0;
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            ItemStack stack = grid.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(FoodItems.iceCubes())) {
                iceCubes++;
            } else if (stack.isEdible() && (food.isEmpty() || ItemStack.isSameItemSameTags(food, stack))) {
                food = stack;
                foodSlots++;
            } else {
                return Optional.empty();
            }
        }
        return iceCubes == 1 && foodSlots > 0 ? Optional.of(new Parts(food, foodSlots)) : Optional.empty();
    }

    private record Parts(ItemStack food, int foodSlots) {
    }
}
