package com.impact.realisticvitality.client;

import com.impact.lib.ImpactsLib;
import com.impact.lib.client.ExpandableTooltip;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityClientConfig;
import com.impact.realisticvitality.config.VitalityNeed;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.lang.VitalityTranslations;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.temperature.ArmorLining;
import com.impact.realisticvitality.temperature.BodyTemperature;
import com.impact.realisticvitality.temperature.Insulation;
import com.impact.realisticvitality.temperature.Insulations;
import com.impact.realisticvitality.thirst.BottledWater;
import com.impact.realisticvitality.thirst.DrinkValue;
import com.impact.realisticvitality.thirst.DrinkValues;
import com.impact.realisticvitality.thirst.WoodenBuckets;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Vitality's tooltip lines: what any food or drink does to thirst and body temperature, any armor piece's warmth and
 * cooling, the lining on lined armor, the simpler items' notes, and the drinks in Crafting's Wooden Bucket. The numbers
 * come from the server's config (synced), and each need's lines show only while that need is on.
 */
public final class VitalityTooltips {
    private static final String PLUS = "+";

    private VitalityTooltips() {
    }

    public static void addLines(ItemStack stack, List<Component> lines) {
        if (ClientVitality.isNeedOn(VitalityNeed.THIRST) && VitalityClientConfig.get().display.isThirstTooltipShown.get()) {
            DrinkValues.of(stack).ifPresent(value -> lines.add(thirstLine(value)));
        }
        if (ClientVitality.isNeedOn(VitalityNeed.TEMPERATURE)) {
            addTemperatureLines(stack, lines);
        }
        ArmorLining.of(stack).ifPresent(lining ->
                lines.add(Component.translatable(VitalityTranslations.liningTooltip(lining)).withStyle(ChatFormatting.BLUE)));
        VitalityItems.bottledWater(stack).ifPresent(water -> lines.add(gray(VitalityTranslations.waterTooltip(water))));
        if (stack.is(VitalityItems.charcoalFilter())) {
            lines.add(gray(VitalityTranslations.CHARCOAL_FILTER_TOOLTIP));
        }
        if (stack.is(VitalityItems.strawHat())) {
            lines.add(gray(VitalityTranslations.STRAW_HAT_TOOLTIP));
        }
        if (stack.is(VitalityItems.thermometer())) {
            lines.add(gray(VitalityTranslations.THERMOMETER_TOOLTIP));
        }
        if (stack.is(VitalityItems.thermometer()) && ImpactsLib.isLoaded(VitalityMod.CURIOS_MOD_ID)) {
            lines.add(gray(VitalityTranslations.THERMOMETER_CHARM_TOOLTIP));
        }
        if (stack.is(VitalityItems.bottledAir())) {
            lines.add(gray(VitalityTranslations.BOTTLED_AIR_TOOLTIP));
        }
        addWaterBlockHowTo(stack, lines);
        if (WoodenBuckets.isWaterBucket(stack)) {
            Component water = Component.translatable(VitalityTranslations.itemName(BottledWater.filledWith(WoodenBuckets.purity(stack))));
            lines.add(Component.translatable(VitalityTranslations.CONTAINER_DRINKS, WoodenBuckets.drinksLeft(stack),
                    VitalityServerConfig.get().thirst.woodenBucketDrinks.get(), water).withStyle(ChatFormatting.GRAY));
        }
    }

    // How the water blocks and the Sewing Table work, behind "[Hold SHIFT]".
    private static void addWaterBlockHowTo(ItemStack stack, List<Component> lines) {
        if (stack.is(VitalityBlocks.waterFilter().asItem())) {
            ExpandableTooltip.create()
                    .section(Component.translatable(VitalityTranslations.HOW_TO_FILL_TITLE), Component.translatable(VitalityTranslations.WATER_FILTER_FILL))
                    .section(Component.translatable(VitalityTranslations.HOW_TO_WORK_TITLE), Component.translatable(VitalityTranslations.WATER_FILTER_WORK))
                    .section(Component.translatable(VitalityTranslations.HOW_TO_TAKE_TITLE), Component.translatable(VitalityTranslations.WATER_FILTER_TAKE))
                    .appendTo(lines);
        } else if (stack.is(VitalityBlocks.copperStill().asItem())) {
            ExpandableTooltip.create()
                    .section(Component.translatable(VitalityTranslations.HOW_TO_FILL_TITLE), Component.translatable(VitalityTranslations.COPPER_STILL_FILL))
                    .section(Component.translatable(VitalityTranslations.HOW_TO_WORK_TITLE), Component.translatable(VitalityTranslations.COPPER_STILL_WORK))
                    .section(Component.translatable(VitalityTranslations.HOW_TO_TAKE_TITLE), Component.translatable(VitalityTranslations.COPPER_STILL_TAKE))
                    .appendTo(lines);
        } else if (stack.is(VitalityBlocks.rainBarrel().asItem())) {
            ExpandableTooltip.create()
                    .section(Component.translatable(VitalityTranslations.HOW_TO_WORK_TITLE), Component.translatable(VitalityTranslations.RAIN_BARREL_WORK))
                    .section(Component.translatable(VitalityTranslations.HOW_TO_TAKE_TITLE), Component.translatable(VitalityTranslations.RAIN_BARREL_TAKE))
                    .appendTo(lines);
        } else if (stack.is(VitalityBlocks.sewingTable().asItem())) {
            ExpandableTooltip.create()
                    .section(Component.translatable(VitalityTranslations.SEWING_IN_TITLE), Component.translatable(VitalityTranslations.SEWING_IN_HOW_TO))
                    .section(Component.translatable(VitalityTranslations.SEWING_OUT_TITLE), Component.translatable(VitalityTranslations.SEWING_OUT_HOW_TO))
                    .appendTo(lines);
        }
    }

    // "+3 Thirst, +1.5 Hydration" in blue, or "-1 Thirst" in red for dry and salty food.
    private static Component thirstLine(DrinkValue value) {
        ChatFormatting color = value.thirst() < 0 ? ChatFormatting.RED : ChatFormatting.BLUE;
        if (value.hydration() == 0.0F) {
            return Component.translatable(VitalityTranslations.THIRST_VALUE_TOOLTIP, signed(value.thirst())).withStyle(color);
        }
        return Component.translatable(VitalityTranslations.THIRST_AND_HYDRATION_TOOLTIP, signed(value.thirst()), signed(value.hydration()))
                .withStyle(color);
    }

    // A warming or cooling food or drink, then an armor piece's warmth and cooling (linings included).
    private static void addTemperatureLines(ItemStack stack, List<Component> lines) {
        BodyTemperature.foodTemperatureChange(DrinkValues.asDrink(stack)).ifPresent(change -> {
            boolean isWarming = change > 0.0;
            String key = isWarming ? VitalityTranslations.WARMS_TOOLTIP : VitalityTranslations.COOLS_TOOLTIP;
            lines.add(Component.translatable(key, signed(change)).withStyle(isWarming ? ChatFormatting.GOLD : ChatFormatting.AQUA));
        });
        if (Mob.getEquipmentSlotForItem(stack).getType() != EquipmentSlot.Type.ARMOR) {
            return;
        }
        Insulation insulation = Insulations.ofArmorPiece(stack);
        addInsulationLine(lines, VitalityTranslations.WARMTH_TOOLTIP, insulation.warmth());
        addInsulationLine(lines, VitalityTranslations.COOLING_TOOLTIP, insulation.cooling());
    }

    private static void addInsulationLine(List<Component> lines, String key, double points) {
        if (points == 0.0) {
            return;
        }
        lines.add(Component.translatable(key, signed(points)).withStyle(points > 0.0 ? ChatFormatting.BLUE : ChatFormatting.RED));
    }

    // Like vanilla's attribute lines: "+2", "-1", "+1.5".
    private static String signed(double amount) {
        String number = ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(amount);
        return amount > 0.0 ? PLUS + number : number;
    }

    private static Component gray(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }
}
