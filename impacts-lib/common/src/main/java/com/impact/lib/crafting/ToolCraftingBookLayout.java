package com.impact.lib.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * How the vanilla recipe book shows and fills a tool-crafting recipe: a box of {@code width} × {@code height} cells,
 * read row by row, holding the shape's ingredients and the tools. A shaped recipe keeps its shape in the top-left
 * corner and its tools go into the gaps, or into a wider or taller box; a shapeless one fills the box in reading order,
 * tools last. The smallest box that fits is picked, so a recipe that fits the 2×2 grid shows there.
 */
public record ToolCraftingBookLayout(int width, int height, NonNullList<Ingredient> ingredients) {
    public static final int LARGEST_GRID_SIZE = 3;

    /** The layout for the recipe, or nothing when the shape and its tools don't fit a 3×3 grid together. */
    public static Optional<ToolCraftingBookLayout> of(CraftingRecipe shape, List<Ingredient> tools) {
        if (shape instanceof ShapedRecipe shaped) {
            return boxesFrom(shaped.getWidth(), shaped.getHeight()).stream()
                    .map(box -> shapedIn(box, shaped, tools))
                    .flatMap(Optional::stream)
                    .findFirst();
        }
        int cellsNeeded = shape.getIngredients().size() + tools.size();
        return boxesFrom(1, 1).stream()
                .filter(box -> box.cells() >= cellsNeeded)
                .findFirst()
                .map(box -> shapelessIn(box, shape.getIngredients(), tools));
    }

    /** Whether the box fits a crafting grid of this size. */
    public boolean fits(int gridWidth, int gridHeight) {
        return width <= gridWidth && height <= gridHeight;
    }

    private static Optional<ToolCraftingBookLayout> shapedIn(Box box, ShapedRecipe shaped, List<Ingredient> tools) {
        NonNullList<Ingredient> cells = NonNullList.withSize(box.cells(), Ingredient.EMPTY);
        List<Ingredient> shapeIngredients = shaped.getIngredients();
        for (int shapeIndex = 0; shapeIndex < shapeIngredients.size(); shapeIndex++) {
            int row = shapeIndex / shaped.getWidth();
            int column = shapeIndex % shaped.getWidth();
            cells.set(row * box.width() + column, shapeIngredients.get(shapeIndex));
        }
        int toolNumber = 0;
        for (int cell = 0; cell < cells.size() && toolNumber < tools.size(); cell++) {
            if (cells.get(cell).isEmpty()) {
                cells.set(cell, tools.get(toolNumber));
                toolNumber++;
            }
        }
        boolean hasRoomForEveryTool = toolNumber == tools.size();
        return hasRoomForEveryTool ? Optional.of(new ToolCraftingBookLayout(box.width(), box.height(), cells)) : Optional.empty();
    }

    private static ToolCraftingBookLayout shapelessIn(Box box, List<Ingredient> shapeIngredients, List<Ingredient> tools) {
        NonNullList<Ingredient> cells = NonNullList.withSize(box.cells(), Ingredient.EMPTY);
        int cell = 0;
        for (Ingredient ingredient : shapeIngredients) {
            cells.set(cell++, ingredient);
        }
        for (Ingredient tool : tools) {
            cells.set(cell++, tool);
        }
        return new ToolCraftingBookLayout(box.width(), box.height(), cells);
    }

    // Every box at least this big that fits a 3×3 grid, the ones that fit the 2×2 grid first, then the smallest.
    private static List<Box> boxesFrom(int minimumWidth, int minimumHeight) {
        List<Box> boxes = new ArrayList<>();
        for (int width = minimumWidth; width <= LARGEST_GRID_SIZE; width++) {
            for (int height = minimumHeight; height <= LARGEST_GRID_SIZE; height++) {
                boxes.add(new Box(width, height));
            }
        }
        boxes.sort(Comparator.comparingInt(Box::longestSide).thenComparingInt(Box::cells));
        return boxes;
    }

    private record Box(int width, int height) {
        int cells() {
            return width * height;
        }

        int longestSide() {
            return Math.max(width, height);
        }
    }
}
