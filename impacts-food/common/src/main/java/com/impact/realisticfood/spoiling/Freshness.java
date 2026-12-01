package com.impact.realisticfood.spoiling;

import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** How fresh food is, by the share of its shelf life left: Fresh, Stale, Spoiling or Spoiled. */
public enum Freshness {
    FRESH(ChatFormatting.GREEN),
    STALE(ChatFormatting.YELLOW),
    SPOILING(ChatFormatting.RED),
    /** Past its time but not yet turned (food in a pack turns once it's taken out). */
    SPOILED(ChatFormatting.DARK_RED);

    public final ChatFormatting color;

    Freshness(ChatFormatting color) {
        this.color = color;
    }

    public static Freshness of(double shareLeft) {
        FoodServerConfig.SpoilingSettings settings = FoodServerConfig.get().spoiling;
        if (shareLeft <= 0.0) {
            return SPOILED;
        }
        if (shareLeft < settings.spoilingBelow.get()) {
            return SPOILING;
        }
        if (shareLeft < settings.staleBelow.get()) {
            return STALE;
        }
        return FRESH;
    }

    public String translationKey() {
        return "tooltip." + FoodMod.MOD_ID + ".freshness." + name().toLowerCase(Locale.ROOT);
    }

    public Component text() {
        return Component.translatable(translationKey()).withStyle(color);
    }
}
