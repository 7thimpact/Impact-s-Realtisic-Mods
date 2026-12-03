package com.impact.realisticvitality.thirst;

import com.impact.realisticvitality.VitalityMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * What a drink container holds, saved on the stack: how many drinks, and the water's purity. Adding water mixes the
 * purity down to the worst.
 */
public record ContainerContents(int drinks, WaterPurity purity) {
    public static final String DRINKS_KEY = VitalityMod.MOD_ID + ":drinks";
    public static final String PURITY_KEY = VitalityMod.MOD_ID + ":purity";
    /**
     * Older builds saved a kind here ({@code water}, {@code cold_water} or {@code soup}). The Insulated Flask was the
     * only container that used it, and that item is retired, so a kind is no longer stored.
     */
    public static final String FORMER_CONTENTS_KEY = VitalityMod.MOD_ID + ":contents";
    /** Older builds saved a soup's item id here. */
    public static final String FORMER_SOUP_KEY = VitalityMod.MOD_ID + ":soup";
    public static final ContainerContents EMPTY = new ContainerContents(0, WaterPurity.PURIFIED);

    public static ContainerContents read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || tag.getInt(DRINKS_KEY) <= 0) {
            return EMPTY;
        }
        WaterPurity purity = WaterPurity.bySerializedName(tag.getString(PURITY_KEY)).orElse(WaterPurity.UNCLEAN);
        return new ContainerContents(tag.getInt(DRINKS_KEY), purity);
    }

    public static ContainerContents water(int drinks, WaterPurity purity) {
        return new ContainerContents(drinks, purity);
    }

    /** Writes the contents onto the stack, or clears Vitality's keys when it's empty. Other mods' keys are left alone. */
    public void writeTo(ItemStack stack) {
        if (isEmpty()) {
            clearKeys(stack);
            return;
        }
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(DRINKS_KEY, drinks);
        tag.putString(PURITY_KEY, purity.serializedName);
        tag.remove(FORMER_CONTENTS_KEY);
        tag.remove(FORMER_SOUP_KEY);
    }

    public boolean isEmpty() {
        return drinks <= 0;
    }

    /** These contents with more water added. An empty container takes the added purity as its own. */
    public ContainerContents withWater(int addedDrinks, WaterPurity addedPurity) {
        if (isEmpty()) {
            return new ContainerContents(addedDrinks, addedPurity);
        }
        return new ContainerContents(drinks + addedDrinks, purity.mixedWith(addedPurity));
    }

    public ContainerContents minusOneDrink() {
        return minusDrinks(1);
    }

    public ContainerContents minusDrinks(int takenDrinks) {
        return drinks <= takenDrinks ? EMPTY : new ContainerContents(drinks - takenDrinks, purity);
    }

    private static void clearKeys(ItemStack stack) {
        stack.removeTagKey(DRINKS_KEY);
        stack.removeTagKey(PURITY_KEY);
        stack.removeTagKey(FORMER_CONTENTS_KEY);
        stack.removeTagKey(FORMER_SOUP_KEY);
    }
}
