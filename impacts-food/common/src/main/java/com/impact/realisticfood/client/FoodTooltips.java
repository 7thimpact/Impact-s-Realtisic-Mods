package com.impact.realisticfood.client;

import com.impact.lib.temperature.ContainerTemperatureHooks;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.food.FoodPiece;
import com.impact.realisticfood.ice.IceBowl;
import com.impact.realisticfood.item.KnifeItem;
import com.impact.realisticfood.lang.FoodTranslations;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.spit.Spits;
import com.impact.realisticfood.spoiling.Freshness;
import com.impact.realisticfood.spoiling.ShelfLives;
import com.impact.realisticfood.spoiling.Spoiling;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Food's tooltip lines: how to use its tools, and how fresh food is. Styled and raw foods have none of their own (their names say it). */
public final class FoodTooltips {
    private FoodTooltips() {
    }

    /** Adds the item's lines under its name: how to use Food's tools, and how fresh food is (with the time left to a Thermometer holder). */
    public static void addLines(ItemStack stack, List<Component> lines, Optional<Player> viewer) {
        viewer.ifPresent(player -> addFreshness(stack, lines, player));
        if (stack.getItem() instanceof KnifeItem) {
            lines.add(gray(FoodTranslations.KNIFE_TOOLTIP));
        }
        if (stack.is(Spits.spitItem())) {
            lines.add(gray(FoodTranslations.SPIT_TOOLTIP));
        }
        if (isRawPiece(stack)) {
            lines.add(gray(FoodTranslations.PIECE_TOOLTIP));
        }
        addIceLines(stack, lines);
        PreparationHints.appendTo(stack, lines);
    }

    private static void addFreshness(ItemStack stack, List<Component> lines, Player viewer) {
        long gameTime = viewer.level().getGameTime();
        Optional<Double> shareLeft = Spoiling.shareLeft(stack, gameTime);
        if (shareLeft.isEmpty() || !Spoiling.spoils(stack)) {
            return;
        }
        lines.add(Freshness.of(shareLeft.get()).text());
        boolean holdsThermometer = viewer.getOffhandItem().is(ContainerTemperatureHooks.THERMOMETERS)
                || viewer.getMainHandItem().is(ContainerTemperatureHooks.THERMOMETERS);
        if (holdsThermometer) {
            long ticksLeft = Math.max(0L, Spoiling.expiresAt(stack).orElse(gameTime) - gameTime);
            long hoursLeft = ticksLeft / Spoiling.TICKS_PER_HOUR;
            long hoursPerDay = ShelfLives.TICKS_PER_DAY / Spoiling.TICKS_PER_HOUR;
            lines.add(Component.translatable(FoodTranslations.SPOILS_IN_TOOLTIP, hoursLeft / hoursPerDay, hoursLeft % hoursPerDay)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static void addIceLines(ItemStack stack, List<Component> lines) {
        if (!FoodFeature.ICE_CUBES.isOn()) {
            return;
        }
        if (stack.is(FoodItems.iceCubes())) {
            lines.add(gray(FoodTranslations.ICE_CUBES_TOOLTIP));
        }
        for (IceBowl bowl : IceBowl.values()) {
            if (stack.is(bowl.waterBowl())) {
                lines.add(gray(FoodTranslations.WATER_BOWL_TOOLTIP));
            } else if (stack.is(bowl.iceBowl())) {
                lines.add(gray(FoodTranslations.ICE_BOWL_TOOLTIP));
            }
        }
        if (stack.is(FoodItems.glassBowl())) {
            lines.add(gray(FoodTranslations.EMPTY_BOWL_TOOLTIP));
        }
    }

    // A raw piece is one that cooks into another piece.
    private static boolean isRawPiece(ItemStack stack) {
        return Arrays.stream(FoodPiece.values()).filter(FoodPiece::cooks).anyMatch(piece -> stack.is(FoodItems.piece(piece)));
    }

    private static Component gray(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }
}
