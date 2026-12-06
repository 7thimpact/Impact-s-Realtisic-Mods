package com.impact.realisticfood.spoiling;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.registry.FoodTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The bowl, bottle or other container a food came in, so spoiling never deletes it. Vanilla's soups name no container
 * (their item hands the bowl back), so any {@link BowlFoodItem} or {@code #impactsfood:spoils_in_bowl} food counts as
 * coming in a bowl; other mods' meals and drinks name theirs as a crafting remainder. Rotten Food made from such a food
 * keeps one container per item under {@value #CONTAINER_KEY} and gives it back when eaten.
 */
public final class SpoiledContainer {
    public static final String CONTAINER_KEY = FoodMod.MOD_ID + ":container";

    private SpoiledContainer() {
    }

    /** The container one of these foods comes in, or nothing for food that isn't served in one. */
    public static ItemStack of(ItemStack food) {
        ItemStack remainder = LoaderPlatform.current().craftingRemainder(food.copyWithCount(1));
        if (!remainder.isEmpty()) {
            return remainder;
        }
        boolean isBowlFood = food.getItem() instanceof BowlFoodItem || food.is(FoodTags.SPOILS_IN_BOWL);
        return isBowlFood ? new ItemStack(Items.BOWL) : ItemStack.EMPTY;
    }

    public static boolean isBowl(ItemStack container) {
        return container.is(Items.BOWL) && container.getCount() == 1 && !container.hasTag();
    }

    /** Marks spoiled food with the container each of its items came in. */
    public static void remember(ItemStack spoiled, ItemStack container) {
        spoiled.getOrCreateTag().put(CONTAINER_KEY, container.save(new CompoundTag()));
    }

    /** The container one item of this spoiled food gives back when eaten, or nothing. */
    public static ItemStack keptIn(ItemStack spoiled) {
        CompoundTag tag = spoiled.getTag();
        if (tag == null || !tag.contains(CONTAINER_KEY)) {
            return ItemStack.EMPTY;
        }
        return ItemStack.of(tag.getCompound(CONTAINER_KEY));
    }
}
