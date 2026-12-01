package com.impact.realisticvitality.crafting;

import com.impact.lib.temperature.Coolants;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.realisticvitality.item.WaterBottleItem;
import com.impact.realisticvitality.registry.VitalityRecipeSerializers;
import com.impact.realisticvitality.thirst.BottledWater;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * {@code impactsvitality:chilled_bottle}: a water bottle and a coolant (ice, snow, ice cubes; Lib's
 * {@code temperature.coolants}) make the same bottle colder, {@value #DEGREES_ABOVE_COOLANT}°F above the coolant:
 * Cold with ice or snow, frozen solid with packed or blue ice. The coolant is used up; the bottle keeps its water.
 */
public final class ChilledBottleRecipe extends CustomRecipe {
    private static final int DEGREES_ABOVE_COOLANT = 10;

    public ChilledBottleRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        return find(grid).isPresent();
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess registryAccess) {
        return find(grid).map(parts -> {
            ItemStack chilled = parts.bottle().copyWithCount(1);
            ItemTemperatures.set(chilled, parts.coolantFahrenheit() + DEGREES_ABOVE_COOLANT);
            return chilled;
        }).orElse(ItemStack.EMPTY);
    }

    /** The bottle comes out as the result, so it leaves no glass bottle behind; the coolant is used up. */
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer grid) {
        return NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return VitalityRecipeSerializers.chilledBottle();
    }

    private static Optional<Parts> find(CraftingContainer grid) {
        ItemStack bottle = ItemStack.EMPTY;
        OptionalDouble coolant = OptionalDouble.empty();
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            ItemStack stack = grid.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            boolean isBottle = stack.getItem() instanceof WaterBottleItem bottleItem && bottleItem.water != BottledWater.COLD;
            OptionalDouble asCoolant = Coolants.of(stack);
            if (isBottle && bottle.isEmpty()) {
                bottle = stack;
            } else if (asCoolant.isPresent() && coolant.isEmpty()) {
                coolant = asCoolant;
            } else {
                return Optional.empty();
            }
        }
        return bottle.isEmpty() || coolant.isEmpty() ? Optional.empty() : Optional.of(new Parts(bottle, coolant.getAsDouble()));
    }

    private record Parts(ItemStack bottle, double coolantFahrenheit) {
    }
}
