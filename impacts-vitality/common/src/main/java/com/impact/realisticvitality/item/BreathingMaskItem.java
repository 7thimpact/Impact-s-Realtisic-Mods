package com.impact.realisticvitality.item;

import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.air.MaskFilters;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.lang.VitalityTranslations;
import com.impact.realisticvitality.thirst.DrinkValues;
import com.impact.realisticvitality.thirst.WaterPurity;
import com.impact.realisticvitality.thirst.WaterSources;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Optional;

/**
 * A breathing mask worn on the head. A Cloth Mask gets damp ({@code impactsvitality:damp}, ticks left) when used on
 * water or with a water bottle in the off hand: Decent water or better (and it's clean again), anything worse and it's
 * a Dirty Mask ({@code impactsvitality:dirty}), which slows smoke less. Respirators show their filter's life;
 * Rebreathers scrub smoke with their own durability.
 */
public final class BreathingMaskItem extends ArmorItem {
    public static final String DAMP_KEY = VitalityMod.MOD_ID + ":damp";
    public static final String DIRTY_KEY = VitalityMod.MOD_ID + ":dirty";
    private static final int SECONDS = 20;

    public final BreathingMask mask;

    public BreathingMaskItem(BreathingMask mask, Item.Properties properties) {
        super(mask.material, ArmorItem.Type.HELMET, properties);
        this.mask = mask;
    }

    public static int dampTicks(ItemStack mask) {
        return mask.hasTag() ? mask.getTag().getInt(DAMP_KEY) : 0;
    }

    public static void setDampTicks(ItemStack mask, int ticks) {
        if (ticks <= 0) {
            mask.removeTagKey(DAMP_KEY);
            return;
        }
        mask.getOrCreateTag().putInt(DAMP_KEY, ticks);
    }

    public static boolean isDirty(ItemStack mask) {
        return mask.hasTag() && mask.getTag().getBoolean(DIRTY_KEY);
    }

    /** Dampens a Cloth Mask with water of this purity: Decent or better leaves it clean, anything worse makes it dirty. */
    public static void dampen(ItemStack mask, WaterPurity purity) {
        setDampTicks(mask, VitalityServerConfig.get().breathing.clothMaskDampTicks.get());
        boolean isCleanEnough = purity.ordinal() <= WaterPurity.DECENT.ordinal();
        if (isCleanEnough) {
            mask.removeTagKey(DIRTY_KEY);
        } else {
            mask.getOrCreateTag().putBoolean(DIRTY_KEY, true);
        }
    }

    /**
     * A Cloth Mask gets damp from a water bottle in the off hand (which becomes a glass bottle), or used on water; otherwise
     * a mask is put on, like any helmet.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (mask != BreathingMask.CLOTH_MASK) {
            return super.use(level, player, hand);
        }
        ItemStack offHand = player.getOffhandItem();
        Optional<WaterPurity> bottlePurity = hand == InteractionHand.MAIN_HAND ? DrinkValues.purityOf(offHand).filter(purity -> isWaterBottle(offHand))
                : Optional.empty();
        Optional<WaterPurity> sourcePurity = bottlePurity.isPresent() ? Optional.empty() : lookedAtWaterPurity(level, player);
        Optional<WaterPurity> purity = bottlePurity.or(() -> sourcePurity);
        if (purity.isEmpty()) {
            return super.use(level, player, hand);
        }
        level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.6F, 1.4F);
        if (!level.isClientSide) {
            dampen(held, purity.get());
            if (bottlePurity.isPresent() && !player.getAbilities().instabuild) {
                player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GLASS_BOTTLE));
            }
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    private static boolean isWaterBottle(ItemStack stack) {
        return stack.getItem() instanceof WaterBottleItem || DrinkValues.isVanillaWaterBottle(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        if (mask == BreathingMask.CLOTH_MASK) {
            int damp = dampTicks(stack);
            tooltip.add(damp > 0 ? Component.translatable(VitalityTranslations.MASK_DAMP, damp / SECONDS).withStyle(ChatFormatting.BLUE)
                    : Component.translatable(VitalityTranslations.MASK_DRY).withStyle(ChatFormatting.GRAY));
            if (isDirty(stack)) {
                tooltip.add(Component.translatable(VitalityTranslations.MASK_DIRTY).withStyle(ChatFormatting.GOLD));
            }
        }
        if (mask.takesFilter) {
            ItemStack filter = MaskFilters.filterIn(stack);
            tooltip.add(filter.isEmpty() ? Component.translatable(VitalityTranslations.MASK_NO_FILTER).withStyle(ChatFormatting.RED)
                    : Component.translatable(VitalityTranslations.MASK_FILTER, filter.getMaxDamage() - filter.getDamageValue()).withStyle(ChatFormatting.BLUE));
        }
        if (mask.isRebreather) {
            tooltip.add(Component.translatable(VitalityTranslations.MASK_SCRUBS).withStyle(ChatFormatting.BLUE));
        }
    }

    // The grade of the water source the player looks at, if any.
    private static Optional<WaterPurity> lookedAtWaterPurity(Level level, Player player) {
        BlockHitResult hit = WaterBottleItem.lookedAtWater(level, player, ClipContext.Fluid.SOURCE_ONLY);
        boolean isWater = hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER);
        return isWater ? Optional.of(WaterSources.purityAt(level, hit.getBlockPos())) : Optional.empty();
    }
}
