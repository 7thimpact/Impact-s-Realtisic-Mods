package com.impact.lib.client;

import com.impact.lib.lang.LibTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * How-to-use text that stays out of the way: one gray line asks to hold Shift, and holding Shift shows the whole text,
 * titled parts in aqua with their text in gray, wrapped to a readable width. Every Impact mod's item hints use it.
 * Client only: build it from an item's tooltip code.
 */
public final class ExpandableTooltip {
    private static final int WRAP_CHARACTERS = 42;
    private final List<Line> lines = new ArrayList<>();

    private ExpandableTooltip() {
    }

    private record Line(Component text, ChatFormatting style) {
    }

    public static ExpandableTooltip create() {
        return new ExpandableTooltip();
    }

    /** A short quote at the top, in italics. */
    public ExpandableTooltip quote(Component quote) {
        lines.add(new Line(Component.literal("“" + quote.getString() + "”"), ChatFormatting.ITALIC));
        return this;
    }

    /** A paragraph of plain text. */
    public ExpandableTooltip text(Component text) {
        lines.add(new Line(text, ChatFormatting.GRAY));
        return this;
    }

    /** A titled part: the title in aqua, then its text. */
    public ExpandableTooltip section(Component title, Component text) {
        lines.add(new Line(title, ChatFormatting.AQUA));
        lines.add(new Line(text, ChatFormatting.GRAY));
        return this;
    }

    /** Adds the Shift hint, or the whole text while Shift is held. */
    public void appendTo(List<Component> tooltip) {
        if (lines.isEmpty()) {
            return;
        }
        if (!Screen.hasShiftDown()) {
            tooltip.add(Component.translatable(LibTranslations.HOLD_SHIFT_HINT).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            return;
        }
        for (Line line : lines) {
            wrap(line.text().getString()).forEach(part -> tooltip.add(styled(part, line.style())));
        }
    }

    private static Component styled(String text, ChatFormatting style) {
        if (style == ChatFormatting.ITALIC) {
            return Component.literal(text).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
        }
        return Component.literal(text).withStyle(style);
    }

    // Word wrap at a fixed width, so long hints don't stretch across the screen.
    private static List<String> wrap(String text) {
        List<String> wrapped = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            boolean isFull = line.length() > 0 && line.length() + 1 + word.length() > WRAP_CHARACTERS;
            if (isFull) {
                wrapped.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) {
                line.append(' ');
            }
            line.append(word);
        }
        if (line.length() > 0) {
            wrapped.add(line.toString());
        }
        return wrapped;
    }
}
