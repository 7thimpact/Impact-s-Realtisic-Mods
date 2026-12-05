package com.impact.realisticinventory.pack;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A bag (see {@link PackKind}). Its contents live in its own NBT ({@code Items}, like a shulker box), so it keeps
 * everything when dropped, moved or placed; the Enderpack holds nothing and opens its wearer's Ender Chest. Every bag
 * stacks to 1 and shows how full it is in a bar under its icon. Wool bags dye like leather armor ({@link DyeablePackItem}).
 */
public class PackItem extends Item {
    /** As enchantable as leather armor. */
    private static final int ENCHANTMENT_VALUE = 15;
    private static final int MAXIMUM_STACK_SIZE = 1;
    // Like a bundle's: the bar's full width in pixels, and its color.
    private static final float FULL_BAR = 13.0F;
    private static final int BAR_COLOR = 0x6666FF;
    // Where vanilla's DyeableLeatherItem keeps the dye.
    protected static final String DISPLAY_KEY = "display";
    protected static final String COLOR_KEY = "color";

    private final PackKind kind;

    public PackItem(PackKind kind) {
        super(new Item.Properties().stacksTo(MAXIMUM_STACK_SIZE));
        this.kind = kind;
    }

    /** The right item for a bag kind: wool bags take dye. */
    public static PackItem create(PackKind kind) {
        return kind.isDyeable() ? new DyeablePackItem(kind) : new PackItem(kind);
    }

    public PackKind kind() {
        return kind;
    }

    /** The dye color (wool bags only), or this kind's own color while undyed. */
    public int displayColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement(DISPLAY_KEY);
        if (!kind.isDyeable()) {
            return kind.defaultColor();
        }
        return display != null && display.contains(COLOR_KEY, Tag.TAG_ANY_NUMERIC) ? display.getInt(COLOR_KEY) : kind.defaultColor();
    }

    /** Packs take the pack enchantments (at the enchanting table and the anvil); the Ender Pack weighs nothing to lighten. */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return !kind.opensEnderChest() && stack.getCount() == 1;
    }

    // Forge deprecates this in favor of a per-stack version; vanilla's is the one loader-independent code can override.
    @SuppressWarnings("deprecation")
    @Override
    public int getEnchantmentValue() {
        return ENCHANTMENT_VALUE;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return kind.slotCount() > 0 && !PackContents.stacksIn(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        float fullness = Math.min(1.0F, (float) PackContents.stacksIn(stack).size() / Math.max(1, kind.slotCount()));
        return Math.round(FULL_BAR * fullness);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        PackTooltip.append(stack, kind, lines);
    }

    /** Sneak-right-click on a block sets the pack down there (when placed packs are on). */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        return PlacedPacks.placeFromHand(context);
    }

    /** Right-click puts the pack on, swapping with whatever is worn. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return PackWearing.wearFromHand(level, player, hand);
    }
}
