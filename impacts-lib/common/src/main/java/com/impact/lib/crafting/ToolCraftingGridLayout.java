package com.impact.lib.crafting;

import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Where a tool-crafting recipe's ingredients go in a crafting grid, in the order JEI's Tool Crafting page lists them
 * (so its + button can fill a grid): the shape's ingredients first (a shaped recipe's in their places from the top
 * left, a shapeless one's in reading order), then each tool in the next slot no ingredient takes. Grid indexes count
 * in reading order from 0.
 */
public final class ToolCraftingGridLayout {
    private ToolCraftingGridLayout() {
    }

    /** The grid index for each of the recipe's ingredients, then each tool; empty when the recipe doesn't fit the grid. */
    public static Optional<List<Integer>> gridIndexes(ToolCraftingRecipe recipe, int gridWidth, int gridHeight) {
        Optional<List<Integer>> shapeIndexes = shapeIndexes(recipe.shape(), gridWidth, gridHeight);
        if (shapeIndexes.isEmpty()) {
            return Optional.empty();
        }
        List<Integer> indexes = new ArrayList<>(shapeIndexes.get());
        Set<Integer> takenIndexes = takenIndexes(recipe.shape(), indexes);
        int nextFreeIndex = 0;
        for (int toolNumber = 0; toolNumber < recipe.tools().size(); toolNumber++) {
            while (takenIndexes.contains(nextFreeIndex)) {
                nextFreeIndex++;
            }
            indexes.add(nextFreeIndex);
            takenIndexes.add(nextFreeIndex);
        }
        boolean fits = indexes.stream().allMatch(gridIndex -> gridIndex < gridWidth * gridHeight);
        return fits ? Optional.of(indexes) : Optional.empty();
    }

    private static Optional<List<Integer>> shapeIndexes(CraftingRecipe shape, int gridWidth, int gridHeight) {
        List<Integer> indexes = new ArrayList<>();
        int ingredientCount = shape.getIngredients().size();
        if (!(shape instanceof ShapedRecipe shaped)) {
            for (int ingredientNumber = 0; ingredientNumber < ingredientCount; ingredientNumber++) {
                indexes.add(ingredientNumber);
            }
            return Optional.of(indexes);
        }
        if (shaped.getWidth() > gridWidth || shaped.getHeight() > gridHeight) {
            return Optional.empty();
        }
        for (int ingredientNumber = 0; ingredientNumber < ingredientCount; ingredientNumber++) {
            int row = ingredientNumber / shaped.getWidth();
            int column = ingredientNumber % shaped.getWidth();
            indexes.add(row * gridWidth + column);
        }
        return Optional.of(indexes);
    }

    // The slots the shape's real ingredients need; its gaps stay free for tools.
    private static Set<Integer> takenIndexes(CraftingRecipe shape, List<Integer> shapeIndexes) {
        Set<Integer> taken = new HashSet<>();
        List<Ingredient> ingredients = shape.getIngredients();
        for (int ingredientNumber = 0; ingredientNumber < ingredients.size(); ingredientNumber++) {
            if (!ingredients.get(ingredientNumber).isEmpty()) {
                taken.add(shapeIndexes.get(ingredientNumber));
            }
        }
        return taken;
    }
}
