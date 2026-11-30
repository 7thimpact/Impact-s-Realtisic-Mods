package com.impact.lib.command;

import com.impact.lib.lang.LibTranslations;
import com.impact.lib.weight.ItemWeight;
import com.impact.lib.weight.ItemWeights;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.Optional;

/** {@code /impacts weight}: what the held item weighs (one, and the stack) and where the weight came from. */
final class WeightCommand {
    private static final String LITERAL = "weight";

    private WeightCommand() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal(LITERAL).executes(WeightCommand::run);
    }

    private static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        Optional<ItemWeight> weight = held.isEmpty() ? Optional.empty() : ItemWeights.weightOf(held.getItem());
        if (weight.isEmpty()) {
            source.sendFailure(Component.translatable(LibTranslations.WEIGHT_NOTHING_HELD));
            return 0;
        }
        String each = String.format(Locale.ROOT, "%.4f", weight.get().weight());
        String stack = String.format(Locale.ROOT, "%.3f", ItemWeights.of(held));
        source.sendSuccess(() -> Component.translatable(LibTranslations.WEIGHT_HELD, held.getHoverName(), each, stack,
                weight.get().source().name().toLowerCase(Locale.ROOT)), false);
        return 1;
    }
}
