package com.impact.realisticcrafting.item;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.debug.CraftingLogCategories;
import com.impact.realisticcrafting.recipe.GuardedRecipeReads;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A loose (unhammered) tool used to mine or hit falls apart: it's gone, and the ingredients of the grid recipe that makes
 * it drop in front of the player, so nothing is lost. A tag ingredient gives back its first item. Without a recipe to
 * look up (a data pack removed it) the tool stays whole.
 */
public final class LooseToolBreaking {
    private static final ImpactsLog LOG = ImpactsLog.of(CraftingMod.MOD_ID);
    private static final float BREAK_VOLUME = 0.8F;
    private static final float BREAK_PITCH = 0.9F;

    private LooseToolBreaking() {
    }

    /** Breaks the loose tool apart into its recipe's ingredients. False (and the tool kept) when no recipe makes it. */
    public static boolean breakApart(ServerPlayer player, ItemStack looseTool) {
        Optional<List<ItemStack>> ingredients = ingredientsOf(player, looseTool);
        if (ingredients.isEmpty()) {
            return false;
        }
        String toolId = ResourceIds.itemId(looseTool.getItem()).toString();
        looseTool.shrink(1);
        ingredients.get().forEach(part -> player.drop(part, false, true));
        player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, BREAK_VOLUME, BREAK_PITCH);
        LOG.debug(CraftingLogCategories.HAMMER, "loose tool fell apart", "player", player.getScoreboardName(), "tool", toolId,
                "parts", ingredients.get().size());
        return true;
    }

    /** One item per filled slot of the first grid recipe (by ID, Crafting's own first) that makes the tool. */
    public static Optional<List<ItemStack>> ingredientsOf(ServerPlayer player, ItemStack looseTool) {
        RegistryAccess registryAccess = player.level().registryAccess();
        return player.level().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(recipe -> GuardedRecipeReads.resultOf(recipe, registryAccess).filter(result -> result.is(looseTool.getItem())).isPresent())
                .min(Comparator.comparing((CraftingRecipe recipe) -> !recipe.getId().getNamespace().equals(CraftingMod.MOD_ID))
                        .thenComparing(recipe -> recipe.getId().toString()))
                .map(LooseToolBreaking::firstItems)
                .filter(parts -> !parts.isEmpty());
    }

    private static List<ItemStack> firstItems(CraftingRecipe recipe) {
        List<ItemStack> parts = new ArrayList<>();
        for (Ingredient ingredient : GuardedRecipeReads.ingredientsOf(recipe).orElse(List.of())) {
            ItemStack[] choices = GuardedRecipeReads.itemsOf(ingredient);
            if (choices.length > 0) {
                parts.add(choices[0].copyWithCount(1));
            }
        }
        return parts;
    }
}
