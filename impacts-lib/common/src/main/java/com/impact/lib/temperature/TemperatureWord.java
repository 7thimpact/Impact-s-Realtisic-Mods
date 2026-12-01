package com.impact.lib.temperature;

import com.impact.lib.ImpactsLib;
import com.impact.lib.config.LibServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** How warm an item or container feels without a Thermometer: the word its tooltip or screen shows. */
public enum TemperatureWord {
    FREEZING(ChatFormatting.AQUA),
    COLD(ChatFormatting.DARK_AQUA),
    AVERAGE(ChatFormatting.GRAY),
    WARM(ChatFormatting.GOLD),
    HOT(ChatFormatting.RED);

    public final ChatFormatting color;

    TemperatureWord(ChatFormatting color) {
        this.color = color;
    }

    /** The word for a temperature, from the band edges in Lib's server config. */
    public static TemperatureWord of(double fahrenheit) {
        LibServerConfig.TemperatureSettings settings = LibServerConfig.get().temperature;
        if (fahrenheit < settings.freezingBelow.get()) {
            return FREEZING;
        }
        if (fahrenheit < settings.coldBelow.get()) {
            return COLD;
        }
        if (fahrenheit > settings.hotAbove.get()) {
            return HOT;
        }
        if (fahrenheit > settings.warmAbove.get()) {
            return WARM;
        }
        return AVERAGE;
    }

    public String translationKey() {
        return "temperature." + ImpactsLib.MOD_ID + "." + name().toLowerCase(Locale.ROOT);
    }

    public Component text() {
        return Component.translatable(translationKey()).withStyle(color);
    }
}
