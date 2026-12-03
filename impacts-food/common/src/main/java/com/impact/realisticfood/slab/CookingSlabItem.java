package com.impact.realisticfood.slab;

import com.impact.realisticfood.lang.FoodTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A Cooking Slab as an item: it keeps its wear when picked up, and shows the durability left in its tooltip and bar. */
public final class CookingSlabItem extends BlockItem {
    // Like a tool's: the bar's full width in pixels.
    private static final float FULL_BAR = 13.0F;
    private static final float GREEN_HUE = 1.0F / 3.0F;

    private final CookingSlabKind kind;

    public CookingSlabItem(CookingSlabBlock block) {
        super(block, new Item.Properties());
        this.kind = block.kind();
    }

    public static int wearOf(ItemStack stack) {
        CompoundTag blockEntityTag = BlockItem.getBlockEntityData(stack);
        return blockEntityTag == null ? 0 : blockEntityTag.getInt(CookingSlabBlockEntity.WEAR_KEY);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return wearOf(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(FULL_BAR * fractionLeft(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(GREEN_HUE * fractionLeft(stack), 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        int maximum = kind.maximumDurability();
        int left = Math.max(0, maximum - wearOf(stack));
        lines.add(Component.translatable(FoodTranslations.COOKING_SLAB_TOOLTIP).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(FoodTranslations.COOKING_SLAB_DURABILITY, left, maximum).withStyle(ChatFormatting.DARK_GRAY));
    }

    private float fractionLeft(ItemStack stack) {
        int maximum = Math.max(1, kind.maximumDurability());
        return Math.max(0.0F, (float) (maximum - wearOf(stack)) / maximum);
    }
}
